package com.hospital.appointmentservice.service;

import com.hospital.appointmentservice.client.IdentityServiceClient;
import com.hospital.appointmentservice.client.PatientServiceClient;
import com.hospital.appointmentservice.client.ScheduleServiceClient;
import com.hospital.appointmentservice.config.RabbitMQConfig;
import com.hospital.appointmentservice.domain.Appointment;
import com.hospital.appointmentservice.domain.AppointmentStatus;
import com.hospital.appointmentservice.dto.*;
import com.hospital.appointmentservice.exception.*;
import com.hospital.appointmentservice.repository.AppointmentRepository;
import com.hospital.appointmentservice.util.AppointmentCodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final AppointmentCodeGenerator codeGenerator;
    private final PatientServiceClient patientServiceClient;
    private final IdentityServiceClient identityServiceClient;
    private final ScheduleServiceClient scheduleServiceClient;
    private final RabbitTemplate rabbitTemplate;

    /** Valid status transitions table */
    private static final Map<AppointmentStatus, List<AppointmentStatus>> VALID_TRANSITIONS =
            new EnumMap<>(AppointmentStatus.class);

    static {
        VALID_TRANSITIONS.put(AppointmentStatus.PENDING,
                List.of(AppointmentStatus.CONFIRMED, AppointmentStatus.CANCELLED));
        VALID_TRANSITIONS.put(AppointmentStatus.CONFIRMED,
                List.of(AppointmentStatus.CHECKED_IN, AppointmentStatus.CANCELLED, AppointmentStatus.NO_SHOW));
        VALID_TRANSITIONS.put(AppointmentStatus.CHECKED_IN,
                List.of(AppointmentStatus.COMPLETED, AppointmentStatus.CANCELLED));
        VALID_TRANSITIONS.put(AppointmentStatus.COMPLETED, List.of());
        VALID_TRANSITIONS.put(AppointmentStatus.CANCELLED, List.of());
        VALID_TRANSITIONS.put(AppointmentStatus.NO_SHOW, List.of());
    }

    // =====================================================================
    // CREATE
    // =====================================================================

    @Override
    @Transactional
    public AppointmentResponse createAppointment(AppointmentRequest request,
                                                  String currentUsername,
                                                  Long currentProfileId) {
        // 1. Validate date range
        LocalDate today = LocalDate.now();
        if (request.getAppointmentDate().isBefore(today)) {
            throw new InvalidDateException("Appointment date cannot be in the past");
        }
        if (request.getAppointmentDate().isAfter(today.plusDays(30))) {
            throw new InvalidDateException("Appointment date cannot be more than 30 days in the future");
        }

        // 2. Verify patient exists
        PatientSummaryDto patient = patientServiceClient.getPatientById(request.getPatientId());
        if (patient == null) {
            throw new PatientNotFoundException(request.getPatientId());
        }

        // 3. Verify doctor and get info
        StaffSummaryDto doctor = identityServiceClient.getStaffById(request.getDoctorId());

        // 4. Validate slot availability via Schedule Service
        List<TimeSlotDto> slots = scheduleServiceClient.getAvailableSlots(
                request.getDoctorId(), request.getAppointmentDate());

        if (slots == null || slots.isEmpty()) {
            throw new SlotNotAvailableException("No schedule found for doctor on the selected date");
        }

        TimeSlotDto matchedSlot = slots.stream()
                .filter(s -> s.getStartTime().equals(request.getSlotTime()))
                .findFirst()
                .orElseThrow(() -> new SlotNotAvailableException(
                        "The requested time slot " + request.getSlotTime() + " does not exist for this doctor"));

        if (!matchedSlot.isAvailable() || matchedSlot.getRemaining() <= 0) {
            throw new SlotFullException(request.getDoctorId(),
                    request.getAppointmentDate().toString(),
                    request.getSlotTime().toString());
        }

        // 5. Check conflict: doctor already has PENDING/CONFIRMED/CHECKED_IN at same slot
        boolean conflict = appointmentRepository.existsByDoctorIdAndAppointmentDateAndSlotTimeAndStatusIn(
                request.getDoctorId(),
                request.getAppointmentDate(),
                request.getSlotTime(),
                List.of(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED, AppointmentStatus.CHECKED_IN));

        if (conflict) {
            throw new SlotConflictException(request.getDoctorId(),
                    request.getAppointmentDate().toString(),
                    request.getSlotTime().toString());
        }

        // 6. Generate appointment code
        String code = codeGenerator.generate();

        // 7. Persist
        Appointment appointment = Appointment.builder()
                .appointmentCode(code)
                .patientId(request.getPatientId())
                .doctorId(request.getDoctorId())
                .scheduleId(matchedSlot.getScheduleId())
                .appointmentDate(request.getAppointmentDate())
                .slotTime(request.getSlotTime())
                .reason(request.getReason())
                .status(AppointmentStatus.PENDING)
                .build();

        appointment = appointmentRepository.save(appointment);
        log.info("[Appointment] Created: code={}, patient={}, doctor={}, date={}, slot={}",
                code, request.getPatientId(), request.getDoctorId(),
                request.getAppointmentDate(), request.getSlotTime());

        // 8. Publish RabbitMQ event
        publishCreatedEvent(appointment, patient, doctor);

        return buildResponse(appointment, patient, doctor);
    }

    // =====================================================================
    // READ
    // =====================================================================

    @Override
    @Transactional(readOnly = true)
    public AppointmentResponse getById(Long id) {
        Appointment appointment = findOrThrow(id);
        return buildResponseWithFeign(appointment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getByPatientId(Long patientId) {
        return appointmentRepository
                .findByPatientIdOrderByAppointmentDateDescSlotTimeDesc(patientId)
                .stream()
                .map(this::buildResponseWithFeign)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getByDoctorAndDate(Long doctorId, LocalDate date) {
        return appointmentRepository
                .findByDoctorIdAndAppointmentDateOrderBySlotTime(doctorId, date)
                .stream()
                .map(this::buildResponseWithFeign)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getByDate(LocalDate date) {
        return appointmentRepository
                .findByAppointmentDateOrderByDoctorIdAscSlotTime(date)
                .stream()
                .map(this::buildResponseWithFeign)
                .collect(Collectors.toList());
    }

    // =====================================================================
    // STATUS UPDATE
    // =====================================================================

    @Override
    @Transactional
    public AppointmentResponse updateStatus(Long id, AppointmentStatus newStatus,
                                             String currentUsername, Long currentProfileId) {
        Appointment appointment = findOrThrow(id);
        validateTransition(appointment.getStatus(), newStatus);

        appointment.setStatus(newStatus);
        appointment = appointmentRepository.save(appointment);
        log.info("[Appointment] Status updated: id={}, {} -> {}", id,
                appointment.getStatus(), newStatus);

        return buildResponseWithFeign(appointment);
    }

    // =====================================================================
    // CANCEL (DELETE)
    // =====================================================================

    @Override
    @Transactional
    public void cancelAppointment(Long id, String currentUsername,
                                   Long currentProfileId, List<String> roles) {
        Appointment appointment = findOrThrow(id);

        // Patient can only cancel their own appointment
        boolean isStaff = roles.stream().anyMatch(r ->
                r.contains("RECEPTIONIST") || r.contains("ADMIN") || r.contains("DOCTOR"));

        if (!isStaff && !appointment.getPatientId().equals(currentProfileId)) {
            throw new UnauthorizedException("You can only cancel your own appointments");
        }

        // Cannot cancel if already terminal state
        if (appointment.getStatus() == AppointmentStatus.COMPLETED ||
            appointment.getStatus() == AppointmentStatus.CANCELLED ||
            appointment.getStatus() == AppointmentStatus.NO_SHOW) {
            throw new InvalidStatusTransitionException(appointment.getStatus(), AppointmentStatus.CANCELLED);
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
        log.info("[Appointment] Cancelled: id={} by user={}", id, currentUsername);
    }

    // =====================================================================
    // SCHEDULED: Auto NO_SHOW at 02:00 AM daily
    // =====================================================================

    @Override
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void autoMarkNoShow() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        List<Appointment> missed = appointmentRepository
                .findByStatusAndAppointmentDateBefore(AppointmentStatus.CONFIRMED, LocalDate.now());

        missed.stream()
                .filter(a -> a.getAppointmentDate().isBefore(LocalDate.now()))
                .forEach(a -> {
                    a.setStatus(AppointmentStatus.NO_SHOW);
                    appointmentRepository.save(a);
                    log.info("[Scheduler] Auto NO_SHOW: appointmentId={}, date={}", a.getId(), a.getAppointmentDate());
                });

        log.info("[Scheduler] autoMarkNoShow complete: {} appointments marked NO_SHOW", missed.size());
    }

    // =====================================================================
    // PRIVATE HELPERS
    // =====================================================================

    private Appointment findOrThrow(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException(id));
    }

    private void validateTransition(AppointmentStatus from, AppointmentStatus to) {
        List<AppointmentStatus> allowed = VALID_TRANSITIONS.getOrDefault(from, List.of());
        if (!allowed.contains(to)) {
            throw new InvalidStatusTransitionException(from, to);
        }
    }

    private AppointmentResponse buildResponseWithFeign(Appointment appointment) {
        PatientSummaryDto patient = null;
        StaffSummaryDto doctor = null;
        try {
            patient = patientServiceClient.getPatientById(appointment.getPatientId());
        } catch (Exception e) {
            log.warn("Could not fetch patient info for id={}", appointment.getPatientId());
        }
        try {
            doctor = identityServiceClient.getStaffById(appointment.getDoctorId());
        } catch (Exception e) {
            log.warn("Could not fetch doctor info for id={}", appointment.getDoctorId());
        }
        return buildResponse(appointment, patient, doctor);
    }

    private AppointmentResponse buildResponse(Appointment appointment,
                                               PatientSummaryDto patient,
                                               StaffSummaryDto doctor) {
        return AppointmentResponse.builder()
                .id(appointment.getId())
                .appointmentCode(appointment.getAppointmentCode())
                .patientId(appointment.getPatientId())
                .patientName(patient != null ? patient.getFullName() : "N/A")
                .patientPhone(patient != null ? patient.getPhone() : null)
                .patientEmail(patient != null ? patient.getEmail() : null)
                .doctorId(appointment.getDoctorId())
                .doctorName(doctor != null ? doctor.getFullName() : "N/A")
                .doctorEmail(doctor != null ? doctor.getEmail() : null)
                .specialty(doctor != null ? doctor.getSpecialty() : null)
                .scheduleId(appointment.getScheduleId())
                .appointmentDate(appointment.getAppointmentDate())
                .slotTime(appointment.getSlotTime())
                .reason(appointment.getReason())
                .status(appointment.getStatus())
                .statusDisplay(appointment.getStatus().getDisplayName())
                .createdAt(appointment.getCreatedAt())
                .updatedAt(appointment.getUpdatedAt())
                .createdBy(appointment.getCreatedBy())
                .build();
    }

    private void publishCreatedEvent(Appointment appointment,
                                      PatientSummaryDto patient,
                                      StaffSummaryDto doctor) {
        try {
            AppointmentCreatedEvent event = AppointmentCreatedEvent.builder()
                    .appointmentId(appointment.getId())
                    .appointmentCode(appointment.getAppointmentCode())
                    .patientId(appointment.getPatientId())
                    .patientName(patient != null ? patient.getFullName() : null)
                    .patientEmail(patient != null ? patient.getEmail() : null)
                    .patientPhone(patient != null ? patient.getPhone() : null)
                    .doctorId(appointment.getDoctorId())
                    .doctorName(doctor != null ? doctor.getFullName() : null)
                    .doctorEmail(doctor != null ? doctor.getEmail() : null)
                    .appointmentDate(appointment.getAppointmentDate())
                    .slotTime(appointment.getSlotTime())
                    .reason(appointment.getReason())
                    .build();

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.APPOINTMENT_EXCHANGE,
                    RabbitMQConfig.APPOINTMENT_CREATED_ROUTING_KEY,
                    event);
            log.info("[RabbitMQ] Published AppointmentCreatedEvent: code={}", appointment.getAppointmentCode());
        } catch (Exception e) {
            log.error("[RabbitMQ] Failed to publish event for code={}: {}", appointment.getAppointmentCode(), e.getMessage());
            // Do not rethrow - appointment was saved successfully, event publish failure is non-critical
        }
    }
}
