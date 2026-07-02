package com.hospital.emrservice.service;

import com.hospital.emrservice.client.AppointmentServiceClient;
import com.hospital.emrservice.client.IdentityServiceClient;
import com.hospital.emrservice.client.PatientServiceClient;
import com.hospital.emrservice.config.RabbitMQConfig;
import com.hospital.emrservice.domain.Encounter;
import com.hospital.emrservice.domain.EncounterStatus;
import com.hospital.emrservice.dto.*;
import com.hospital.emrservice.event.EncounterCompletedEvent;
import com.hospital.emrservice.event.EncounterStartedEvent;
import com.hospital.emrservice.exception.AppointmentNotFoundException;
import com.hospital.emrservice.exception.DuplicateEncounterException;
import com.hospital.emrservice.exception.EncounterNotFoundException;
import com.hospital.emrservice.exception.InvalidStatusTransitionException;
import com.hospital.emrservice.exception.PatientNotFoundException;
import com.hospital.emrservice.repository.EncounterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EncounterService {

    private final EncounterRepository encounterRepository;
    private final PatientServiceClient patientServiceClient;
    private final IdentityServiceClient identityServiceClient;
    private final AppointmentServiceClient appointmentServiceClient;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public EncounterResponse createEncounter(EncounterRequest request) {
        log.info("[EMR] Creating encounter: patientId={}, doctorId={}", request.getPatientId(), request.getDoctorId());

        // 1. Verify patient exists
        PatientSummaryDto patient = patientServiceClient.getPatientById(request.getPatientId());
        if (patient == null) {
            throw new PatientNotFoundException(request.getPatientId());
        }

        // 2. Check for existing IN_PROGRESS encounter for this patient & doctor
        boolean exists = encounterRepository.existsByPatientIdAndDoctorIdAndStatus(
                request.getPatientId(), request.getDoctorId(), EncounterStatus.IN_PROGRESS);
        if (exists) {
            throw new DuplicateEncounterException("An encounter is already IN_PROGRESS for this patient and doctor.");
        }

        // 3. Verify appointment if provided
        if (request.getAppointmentId() != null) {
            AppointmentSummaryDto appointment = appointmentServiceClient.getAppointmentById(request.getAppointmentId());
            if (appointment == null) {
                throw new AppointmentNotFoundException(request.getAppointmentId());
            }
            if (!"CONFIRMED".equalsIgnoreCase(appointment.getStatus()) && !"CHECKED_IN".equalsIgnoreCase(appointment.getStatus())) {
                throw new InvalidStatusTransitionException("Cannot start encounter for appointment that is not CONFIRMED or CHECKED_IN.");
            }
        }

        // 4. Generate encounter number
        String encounterNumber = generateEncounterNumber();

        // 5. Build and save
        Encounter encounter = Encounter.builder()
                .encounterNumber(encounterNumber)
                .patientId(request.getPatientId())
                .doctorId(request.getDoctorId())
                .appointmentId(request.getAppointmentId())
                .encounterDate(LocalDateTime.now())
                .chiefComplaint(request.getChiefComplaint())
                .historyOfPresentIllness(request.getHistoryOfPresentIllness())
                .pastMedicalHistory(request.getPastMedicalHistory())
                .diagnosisSummary(request.getDiagnosisSummary())
                .status(EncounterStatus.IN_PROGRESS)
                .build();

        Encounter saved = encounterRepository.save(encounter);

        // 6. Publish started event
        EncounterStartedEvent startedEvent = new EncounterStartedEvent(
                saved.getId(),
                saved.getEncounterNumber(),
                saved.getPatientId(),
                saved.getDoctorId(),
                saved.getAppointmentId(),
                saved.getEncounterDate()
        );
        rabbitTemplate.convertAndSend(RabbitMQConfig.EMR_EXCHANGE, RabbitMQConfig.ENCOUNTER_STARTED_KEY, startedEvent);

        return mapToResponse(saved, patient, null);
    }

    @Transactional
    public EncounterResponse completeEncounter(Long id) {
        Encounter encounter = encounterRepository.findById(id)
                .orElseThrow(() -> new EncounterNotFoundException(id));

        if (encounter.getStatus() != EncounterStatus.IN_PROGRESS) {
            throw new InvalidStatusTransitionException("Only IN_PROGRESS encounters can be completed.");
        }

        encounter.setStatus(EncounterStatus.COMPLETED);
        Encounter saved = encounterRepository.save(encounter);

        // Publish completed event
        EncounterCompletedEvent completedEvent = new EncounterCompletedEvent(
                saved.getId(),
                saved.getEncounterNumber(),
                saved.getPatientId(),
                saved.getDoctorId(),
                saved.getAppointmentId(),
                LocalDateTime.now()
        );
        rabbitTemplate.convertAndSend(RabbitMQConfig.EMR_EXCHANGE, RabbitMQConfig.ENCOUNTER_COMPLETED_KEY, completedEvent);

        return getById(saved.getId());
    }

    @Transactional(readOnly = true)
    public List<EncounterResponse> getByPatient(Long patientId) {
        PatientSummaryDto patient = patientServiceClient.getPatientById(patientId);
        return encounterRepository.findByPatientIdOrderByEncounterDateDesc(patientId)
                .stream()
                .map(e -> mapToResponse(e, patient, null))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EncounterResponse> getByDoctor(Long doctorId, LocalDate from, LocalDate to) {
        if (from != null && to != null) {
            LocalDateTime start = from.atStartOfDay();
            LocalDateTime end = to.plusDays(1).atStartOfDay();
            return encounterRepository.findByDoctorIdAndEncounterDateBetweenOrderByEncounterDateDesc(doctorId, start, end)
                    .stream()
                    .map(e -> mapToResponse(e, null, null))
                    .collect(Collectors.toList());
        }
        return encounterRepository.findByDoctorIdOrderByEncounterDateDesc(doctorId)
                .stream()
                .map(e -> mapToResponse(e, null, null))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EncounterResponse getById(Long id) {
        Encounter encounter = encounterRepository.findById(id)
                .orElseThrow(() -> new EncounterNotFoundException(id));

        PatientSummaryDto patient = null;
        try {
            patient = patientServiceClient.getPatientById(encounter.getPatientId());
        } catch (Exception e) {
            log.error("Failed to fetch patient data via Feign: {}", e.getMessage());
        }

        StaffSummaryDto doctor = null;
        try {
            doctor = identityServiceClient.getStaffById(encounter.getDoctorId());
        } catch (Exception e) {
            log.error("Failed to fetch doctor data via Feign: {}", e.getMessage());
        }

        return mapToResponse(encounter, patient, doctor);
    }

    @Scheduled(cron = "0 0 * * * *") // Run hourly
    @Transactional
    public void autoCancelUnfinishedEncounters() {
        log.info("[EMR Scheduler] Scanning for hanging encounters IN_PROGRESS > 24 hours...");
        LocalDateTime threshold = LocalDateTime.now().minusHours(24);
        List<Encounter> hanging = encounterRepository.findByStatusAndEncounterDateBefore(
                EncounterStatus.IN_PROGRESS, threshold);

        hanging.forEach(e -> {
            e.setStatus(EncounterStatus.CANCELLED);
            encounterRepository.save(e);
            log.info("[EMR Scheduler] Auto-cancelled hanging encounter: {}", e.getEncounterNumber());
        });
    }

    private synchronized String generateEncounterNumber() {
        int currentYear = LocalDate.now().getYear();
        String prefix = "ENC-" + currentYear + "-";
        Integer maxSeq = encounterRepository.findMaxSequenceForPrefix(prefix);
        int nextSeq = (maxSeq == null ? 0 : maxSeq) + 1;
        return String.format("%s%05d", prefix, nextSeq);
    }

    private EncounterResponse mapToResponse(Encounter encounter, PatientSummaryDto patient, StaffSummaryDto doctor) {
        List<VitalSignsResponse> vitalSigns = encounter.getVitalSigns().stream()
                .map(v -> VitalSignsResponse.builder()
                        .id(v.getId())
                        .encounterId(encounter.getId())
                        .heightCm(v.getHeightCm())
                        .weightKg(v.getWeightKg())
                        .bmi(v.getBmi())
                        .temperature(v.getTemperature())
                        .pulse(v.getPulse())
                        .respiratoryRate(v.getRespiratoryRate())
                        .systolicBp(v.getSystolicBp())
                        .diastolicBp(v.getDiastolicBp())
                        .takenAt(v.getTakenAt())
                        .createdBy(v.getCreatedBy())
                        .build())
                .collect(Collectors.toList());

        List<DiagnosisResponse> diagnoses = encounter.getDiagnoses().stream()
                .map(d -> DiagnosisResponse.builder()
                        .id(d.getId())
                        .encounterId(encounter.getId())
                        .icd10Code(d.getIcd10Code())
                        .diagnosisName(d.getDiagnosisName())
                        .isPrimary(d.getIsPrimary())
                        .notes(d.getNotes())
                        .createdAt(d.getCreatedAt())
                        .createdBy(d.getCreatedBy())
                        .build())
                .collect(Collectors.toList());

        List<ClinicalNoteResponse> clinicalNotes = encounter.getClinicalNotes().stream()
                .map(n -> ClinicalNoteResponse.builder()
                        .id(n.getId())
                        .encounterId(encounter.getId())
                        .noteType(n.getNoteType())
                        .content(n.getContent())
                        .createdAt(n.getCreatedAt())
                        .createdBy(n.getCreatedBy())
                        .build())
                .collect(Collectors.toList());

        Integer age = null;
        if (patient != null && patient.getDateOfBirth() != null) {
            try {
                LocalDate dob = LocalDate.parse(patient.getDateOfBirth());
                age = LocalDate.now().getYear() - dob.getYear();
            } catch (Exception ex) {
                // ignore dob parsing error
            }
        }

        return EncounterResponse.builder()
                .id(encounter.getId())
                .encounterNumber(encounter.getEncounterNumber())
                .patientId(encounter.getPatientId())
                .patientName(patient != null ? patient.getFullName() : null)
                .patientPhone(patient != null ? patient.getPhone() : null)
                .patientAge(age)
                .patientGender(patient != null ? patient.getGender() : null)
                .doctorId(encounter.getDoctorId())
                .doctorName(doctor != null ? doctor.getFullName() : null)
                .appointmentId(encounter.getAppointmentId())
                .encounterDate(encounter.getEncounterDate())
                .chiefComplaint(encounter.getChiefComplaint())
                .historyOfPresentIllness(encounter.getHistoryOfPresentIllness())
                .pastMedicalHistory(encounter.getPastMedicalHistory())
                .diagnosisSummary(encounter.getDiagnosisSummary())
                .status(encounter.getStatus())
                .vitalSigns(vitalSigns)
                .diagnoses(diagnoses)
                .clinicalNotes(clinicalNotes)
                .createdAt(encounter.getCreatedAt())
                .createdBy(encounter.getCreatedBy())
                .build();
    }
}
