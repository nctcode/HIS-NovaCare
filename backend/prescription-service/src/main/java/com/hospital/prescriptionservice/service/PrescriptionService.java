package com.hospital.prescriptionservice.service;

import com.hospital.prescriptionservice.client.EncounterServiceClient;
import com.hospital.prescriptionservice.client.IdentityServiceClient;
import com.hospital.prescriptionservice.client.MasterDataClient;
import com.hospital.prescriptionservice.client.PatientServiceClient;
import com.hospital.prescriptionservice.config.RabbitMQConfig;
import com.hospital.prescriptionservice.domain.Prescription;
import com.hospital.prescriptionservice.domain.PrescriptionItem;
import com.hospital.prescriptionservice.domain.PrescriptionStatus;
import com.hospital.prescriptionservice.dto.*;
import com.hospital.prescriptionservice.event.PrescriptionCreatedEvent;
import com.hospital.prescriptionservice.event.PrescriptionItemEvent;
import com.hospital.prescriptionservice.event.PrescriptionStatusUpdatedEvent;
import com.hospital.prescriptionservice.exception.*;
import com.hospital.prescriptionservice.repository.PrescriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PrescriptionService {

    private final PrescriptionRepository repository;
    private final EncounterServiceClient encounterClient;
    private final PatientServiceClient patientClient;
    private final IdentityServiceClient identityClient;
    private final MasterDataClient masterDataClient;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public PrescriptionResponse createPrescription(PrescriptionRequest request) {
        log.info("Creating new prescription for encounter ID: {}", request.getEncounterId());

        // 1. Verify Encounter status
        EncounterResponseDto encounter;
        try {
            encounter = encounterClient.getEncounterById(request.getEncounterId());
        } catch (Exception e) {
            throw new EncounterNotInProgressException("Không tìm thấy lượt khám hoặc lỗi kết nối: " + e.getMessage());
        }

        if (encounter == null || (!"IN_PROGRESS".equalsIgnoreCase(encounter.getStatus()))) {
            throw new EncounterNotInProgressException("Chỉ có thể kê đơn cho lượt khám đang khám (IN_PROGRESS)");
        }

        // 2. Verify Patient and Doctor existence
        PatientSummaryDto patient;
        try {
            patient = patientClient.getPatientSummary(request.getPatientId());
        } catch (Exception e) {
            throw new PrescriptionNotFoundException("Không tìm thấy thông tin bệnh nhân: " + e.getMessage());
        }

        StaffSummaryDto doctor;
        try {
            doctor = identityClient.getStaffSummary(request.getDoctorId());
        } catch (Exception e) {
            throw new PrescriptionNotFoundException("Không tìm thấy thông tin bác sĩ: " + e.getMessage());
        }

        // 3. Create Prescription instance
        LocalDateTime issuedAt = LocalDateTime.now();
        String prescriptionNo = generatePrescriptionNo(issuedAt);

        Prescription prescription = Prescription.builder()
                .prescriptionNo(prescriptionNo)
                .encounterId(request.getEncounterId())
                .patientId(request.getPatientId())
                .doctorId(request.getDoctorId())
                .status(PrescriptionStatus.PENDING)
                .issuedAt(issuedAt)
                .notes(request.getNotes())
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<PrescriptionItemEvent> eventItems = new ArrayList<>();

        // 4. Verify and map each item
        for (PrescriptionItemRequest itemReq : request.getItems()) {
            MedicineDto medicine;
            try {
                medicine = masterDataClient.getMedicineById(itemReq.getMedicineId());
            } catch (Exception e) {
                throw new MedicineNotFoundException("Không tìm thấy thông tin thuốc với ID: " + itemReq.getMedicineId());
            }

            if (medicine == null || !medicine.isActive()) {
                throw new MedicineNotFoundException("Thuốc với ID " + itemReq.getMedicineId() + " hiện không hoạt động hoặc không tồn tại");
            }

            PrescriptionItem item = PrescriptionItem.builder()
                    .medicineId(itemReq.getMedicineId())
                    .dosage(itemReq.getDosage())
                    .frequency(itemReq.getFrequency())
                    .durationDays(itemReq.getDurationDays())
                    .quantity(itemReq.getQuantity())
                    .instructions(itemReq.getInstructions())
                    .isSubstituteAllowed(itemReq.getIsSubstituteAllowed())
                    .build();

            prescription.addItem(item);

            BigDecimal itemAmount = medicine.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmount = totalAmount.add(itemAmount);

            eventItems.add(PrescriptionItemEvent.builder()
                    .medicineId(itemReq.getMedicineId())
                    .dosage(itemReq.getDosage())
                    .frequency(itemReq.getFrequency())
                    .durationDays(itemReq.getDurationDays())
                    .quantity(itemReq.getQuantity())
                    .instructions(itemReq.getInstructions())
                    .isSubstituteAllowed(itemReq.getIsSubstituteAllowed())
                    .build());
        }

        Prescription saved = repository.save(prescription);

        // 5. Publish PrescriptionCreatedEvent to RabbitMQ
        PrescriptionCreatedEvent createdEvent = PrescriptionCreatedEvent.builder()
                .prescriptionId(saved.getId())
                .prescriptionNo(saved.getPrescriptionNo())
                .patientId(saved.getPatientId())
                .doctorId(saved.getDoctorId())
                .encounterId(saved.getEncounterId())
                .items(eventItems)
                .totalAmount(totalAmount)
                .notes(saved.getNotes())
                .build();

        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE,
                    RabbitMQConfig.CREATED_ROUTING_KEY,
                    createdEvent
            );
            log.info("Published PrescriptionCreatedEvent to RabbitMQ for: {}", saved.getPrescriptionNo());
        } catch (Exception e) {
            log.error("Failed to publish PrescriptionCreatedEvent to RabbitMQ: {}", e.getMessage());
        }

        return mapToResponse(saved, patient.getFullName(), doctor.getFullName());
    }

    @Transactional
    public PrescriptionResponse updateStatus(Long id, PrescriptionStatus newStatus) {
        log.info("Updating status of prescription ID {} to {}", id, newStatus);
        Prescription prescription = repository.findById(id)
                .orElseThrow(() -> new PrescriptionNotFoundException("Không tìm thấy đơn thuốc với ID: " + id));

        PrescriptionStatus oldStatus = prescription.getStatus();
        if (oldStatus == newStatus) {
            return getById(id);
        }

        // Allowed transitions: PENDING -> DISPENSED, PARTIALLY_DISPENSED, CANCELLED
        if (oldStatus != PrescriptionStatus.PENDING) {
            throw new InvalidStatusTransitionException("Không thể chuyển trạng thái đơn thuốc từ " + oldStatus + " sang " + newStatus);
        }

        prescription.setStatus(newStatus);
        Prescription saved = repository.save(prescription);

        // Publish status updated event
        PrescriptionStatusUpdatedEvent statusEvent = PrescriptionStatusUpdatedEvent.builder()
                .prescriptionId(saved.getId())
                .prescriptionNo(saved.getPrescriptionNo())
                .patientId(saved.getPatientId())
                .status(saved.getStatus().name())
                .build();

        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE,
                    RabbitMQConfig.STATUS_ROUTING_KEY,
                    statusEvent
            );
            log.info("Published PrescriptionStatusUpdatedEvent for: {}", saved.getPrescriptionNo());
        } catch (Exception e) {
            log.error("Failed to publish PrescriptionStatusUpdatedEvent: {}", e.getMessage());
        }

        return getById(saved.getId());
    }

    @Transactional(readOnly = true)
    public PrescriptionResponse getById(Long id) {
        Prescription prescription = repository.findById(id)
                .orElseThrow(() -> new PrescriptionNotFoundException("Không tìm thấy đơn thuốc với ID: " + id));

        String patientName = "N/A";
        try {
            PatientSummaryDto patient = patientClient.getPatientSummary(prescription.getPatientId());
            if (patient != null) patientName = patient.getFullName();
        } catch (Exception e) {
            log.warn("Failed to fetch patient name via Feign: {}", e.getMessage());
        }

        String doctorName = "N/A";
        try {
            StaffSummaryDto doctor = identityClient.getStaffSummary(prescription.getDoctorId());
            if (doctor != null) doctorName = doctor.getFullName();
        } catch (Exception e) {
            log.warn("Failed to fetch doctor name via Feign: {}", e.getMessage());
        }

        return mapToResponse(prescription, patientName, doctorName);
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getByEncounter(Long encounterId) {
        List<Prescription> list = repository.findByEncounterId(encounterId);
        if (list.isEmpty()) return new ArrayList<>();

        String patientName = "N/A";
        String doctorName = "N/A";
        
        Prescription first = list.get(0);
        try {
            PatientSummaryDto p = patientClient.getPatientSummary(first.getPatientId());
            if (p != null) patientName = p.getFullName();
        } catch (Exception e) {
            log.warn("Failed to fetch patient name: {}", e.getMessage());
        }
        try {
            StaffSummaryDto d = identityClient.getStaffSummary(first.getDoctorId());
            if (d != null) doctorName = d.getFullName();
        } catch (Exception e) {
            log.warn("Failed to fetch doctor name: {}", e.getMessage());
        }

        final String finalPatientName = patientName;
        final String finalDoctorName = doctorName;

        return list.stream()
                .map(p -> mapToResponse(p, finalPatientName, finalDoctorName))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getByPatient(Long patientId) {
        List<Prescription> list = repository.findByPatientId(patientId);
        if (list.isEmpty()) return new ArrayList<>();

        String patientName = "N/A";
        try {
            PatientSummaryDto p = patientClient.getPatientSummary(patientId);
            if (p != null) patientName = p.getFullName();
        } catch (Exception e) {
            log.warn("Failed to fetch patient name: {}", e.getMessage());
        }

        final String finalPatientName = patientName;

        return list.stream()
                .map(p -> {
                    String docName = "N/A";
                    try {
                        StaffSummaryDto d = identityClient.getStaffSummary(p.getDoctorId());
                        if (d != null) docName = d.getFullName();
                    } catch (Exception e) {
                        log.warn("Failed to fetch doctor name: {}", e.getMessage());
                    }
                    return mapToResponse(p, finalPatientName, docName);
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getByStatus(PrescriptionStatus status) {
        log.info("Fetching prescriptions with status: {}", status);
        List<Prescription> list = repository.findByStatus(status);
        if (list.isEmpty()) return new ArrayList<>();

        return list.stream()
                .map(p -> {
                    String patientName = "N/A";
                    try {
                        PatientSummaryDto patient = patientClient.getPatientSummary(p.getPatientId());
                        if (patient != null) patientName = patient.getFullName();
                    } catch (Exception e) {
                        log.warn("Failed to fetch patient name: {}", e.getMessage());
                    }
                    String doctorName = "N/A";
                    try {
                        StaffSummaryDto doctor = identityClient.getStaffSummary(p.getDoctorId());
                        if (doctor != null) doctorName = doctor.getFullName();
                    } catch (Exception e) {
                        log.warn("Failed to fetch doctor name: {}", e.getMessage());
                    }
                    return mapToResponse(p, patientName, doctorName);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public void cancelPrescription(Long id) {
        updateStatus(id, PrescriptionStatus.CANCELLED);
    }

    private synchronized String generatePrescriptionNo(LocalDateTime issuedAt) {
        int year = issuedAt.getYear();
        LocalDateTime startOfYear = LocalDateTime.of(year, 1, 1, 0, 0, 0);
        LocalDateTime endOfYear = LocalDateTime.of(year, 12, 31, 23, 59, 59);

        long count = repository.countByIssuedAtBetween(startOfYear, endOfYear);
        long sequence = count + 1;

        return String.format("RX-%d-%05d", year, sequence);
    }

    private PrescriptionResponse mapToResponse(Prescription p, String patientName, String doctorName) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<PrescriptionItemResponse> itemResponses = new ArrayList<>();

        for (PrescriptionItem item : p.getItems()) {
            String medCode = "N/A";
            String medName = "N/A";
            String unit = "N/A";
            BigDecimal unitPrice = BigDecimal.ZERO;

            try {
                MedicineDto med = masterDataClient.getMedicineById(item.getMedicineId());
                if (med != null) {
                    medCode = med.getCode();
                    medName = med.getName();
                    unit = med.getUnit();
                    unitPrice = med.getPrice();
                }
            } catch (Exception e) {
                log.warn("Failed to fetch medicine metadata via Feign: {}", e.getMessage());
            }

            BigDecimal amount = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(amount);

            itemResponses.add(PrescriptionItemResponse.builder()
                    .id(item.getId())
                    .medicineId(item.getMedicineId())
                    .medicineCode(medCode)
                    .medicineName(medName)
                    .unit(unit)
                    .unitPrice(unitPrice)
                    .dosage(item.getDosage())
                    .frequency(item.getFrequency())
                    .durationDays(item.getDurationDays())
                    .quantity(item.getQuantity())
                    .instructions(item.getInstructions())
                    .isSubstituteAllowed(item.getIsSubstituteAllowed())
                    .amount(amount)
                    .build());
        }

        return PrescriptionResponse.builder()
                .id(p.getId())
                .prescriptionNo(p.getPrescriptionNo())
                .encounterId(p.getEncounterId())
                .patientId(p.getPatientId())
                .patientName(patientName)
                .doctorId(p.getDoctorId())
                .doctorName(doctorName)
                .status(p.getStatus().name())
                .issuedAt(p.getIssuedAt())
                .notes(p.getNotes())
                .items(itemResponses)
                .totalAmount(totalAmount)
                .createdAt(p.getCreatedAt())
                .createdBy(p.getCreatedBy())
                .build();
    }
}
