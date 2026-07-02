package com.hospital.queueservice.service;

import com.hospital.queueservice.client.AppointmentServiceClient;
import com.hospital.queueservice.client.IdentityServiceClient;
import com.hospital.queueservice.client.PatientServiceClient;
import com.hospital.queueservice.domain.QueueStatus;
import com.hospital.queueservice.domain.QueueTicket;
import com.hospital.queueservice.dto.*;
import com.hospital.queueservice.exception.*;
import com.hospital.queueservice.repository.QueueTicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class QueueServiceImpl implements QueueService {

    private final QueueTicketRepository queueTicketRepository;
    private final PatientServiceClient patientServiceClient;
    private final AppointmentServiceClient appointmentServiceClient;
    private final IdentityServiceClient identityServiceClient;
    private final SimpMessagingTemplate messagingTemplate;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final int AVG_EXAM_TIME_MINUTES = 15;

    // =====================================================================
    // CREATE TICKET (Check-in)
    // =====================================================================

    @Override
    @Transactional
    public QueueTicketResponse createTicket(Long appointmentId) {
        // 1. Check duplicate
        if (queueTicketRepository.existsByAppointmentId(appointmentId)) {
            throw new DuplicateTicketException(appointmentId);
        }

        // 2. Fetch appointment info via Feign
        AppointmentResponse appointment = appointmentServiceClient.getAppointmentById(appointmentId);
        if (appointment == null) {
            throw new InvalidAppointmentStatusException("Appointment not found with ID: " + appointmentId);
        }

        // Only allow check-in if appointment status is CHECKED_IN or CONFIRMED
        if (!"CHECKED_IN".equals(appointment.getStatus()) && !"CONFIRMED".equals(appointment.getStatus())) {
            throw new InvalidAppointmentStatusException(
                    "Cannot create ticket. Appointment must be CONFIRMED or CHECKED_IN. Current status: " + appointment.getStatus());
        }

        // 3. Fetch patient info via Feign
        PatientSummaryDto patient = patientServiceClient.getPatientById(appointment.getPatientId());
        if (patient == null) {
            throw new PatientNotFoundException(appointment.getPatientId());
        }

        // Fetch doctor info via Feign for name mapping
        StaffSummaryDto doctor = identityServiceClient.getStaffById(appointment.getDoctorId());

        // 4. Calculate priority
        int priority = calculatePriority(patient, appointment.getReason());

        // 5. Generate ticket number
        String ticketNumber = generateTicketNumber();

        // 6. Save
        QueueTicket ticket = QueueTicket.builder()
                .ticketNumber(ticketNumber)
                .appointmentId(appointmentId)
                .patientId(appointment.getPatientId())
                .doctorId(appointment.getDoctorId())
                .priority(priority)
                .queueStatus(QueueStatus.WAITING)
                .build();

        ticket = queueTicketRepository.save(ticket);
        log.info("[Queue] Ticket created: id={}, number={}, doctorId={}, priority={}",
                ticket.getId(), ticketNumber, appointment.getDoctorId(), priority);

        QueueTicketResponse response = buildResponse(ticket, patient, doctor);

        // 7. Broadcast WebSocket update to doctor's queue
        broadcastQueueUpdate(appointment.getDoctorId(), ticketNumber, patient.getFullName(),
                "WAITING", "Bệnh nhân mới vào hàng đợi.");

        return response;
    }

    // =====================================================================
    // CALL NEXT
    // =====================================================================

    @Override
    @Transactional
    public QueueTicketResponse callNext(Long doctorId) {
        List<QueueTicket> waitingList = queueTicketRepository
                .findByDoctorIdAndQueueStatusInOrderByPriorityAscCreatedAtAsc(
                        doctorId, List.of(QueueStatus.WAITING));

        if (waitingList.isEmpty()) {
            throw new NoWaitingTicketException(doctorId);
        }

        QueueTicket nextTicket = waitingList.get(0);
        nextTicket.setQueueStatus(QueueStatus.CALLED);
        nextTicket.setCalledTime(LocalDateTime.now());
        nextTicket = queueTicketRepository.save(nextTicket);

        log.info("[Queue] Doctor {} called ticket: {}", doctorId, nextTicket.getTicketNumber());

        QueueTicketResponse response = buildResponseWithFeign(nextTicket);

        // Broadcast real-time update
        broadcastQueueUpdate(doctorId, nextTicket.getTicketNumber(), response.getPatientName(),
                "CALLED", "Mời bệnh nhân vào phòng khám.");

        return response;
    }

    // =====================================================================
    // START EXAM
    // =====================================================================

    @Override
    @Transactional
    public QueueTicketResponse startExam(Long doctorId, Long ticketId) {
        QueueTicket ticket = findAndVerifyOwner(ticketId, doctorId);

        if (ticket.getQueueStatus() != QueueStatus.CALLED) {
            throw new InvalidAppointmentStatusException("Ticket must be in CALLED state to start exam");
        }

        ticket.setQueueStatus(QueueStatus.IN_PROGRESS);
        ticket = queueTicketRepository.save(ticket);

        log.info("[Queue] Exam started: ticketId={}, doctorId={}", ticketId, doctorId);

        QueueTicketResponse response = buildResponseWithFeign(ticket);

        // Broadcast real-time update
        broadcastQueueUpdate(doctorId, ticket.getTicketNumber(), response.getPatientName(),
                "IN_PROGRESS", "Bệnh nhân đang thực hiện khám.");

        return response;
    }

    // =====================================================================
    // COMPLETE
    // =====================================================================

    @Override
    @Transactional
    public QueueTicketResponse completeTicket(Long doctorId, Long ticketId) {
        QueueTicket ticket = findAndVerifyOwner(ticketId, doctorId);

        if (ticket.getQueueStatus() != QueueStatus.IN_PROGRESS) {
            throw new InvalidAppointmentStatusException("Ticket must be in IN_PROGRESS state to complete");
        }

        ticket.setQueueStatus(QueueStatus.COMPLETED);
        ticket.setCompletedTime(LocalDateTime.now());
        ticket = queueTicketRepository.save(ticket);

        log.info("[Queue] Ticket completed: ticketId={}, doctorId={}", ticketId, doctorId);

        QueueTicketResponse response = buildResponseWithFeign(ticket);

        // Broadcast real-time update
        broadcastQueueUpdate(doctorId, ticket.getTicketNumber(), response.getPatientName(),
                "COMPLETED", "Buổi khám hoàn thành.");

        return response;
    }

    // =====================================================================
    // SKIP
    // =====================================================================

    @Override
    @Transactional
    public QueueTicketResponse skipTicket(Long doctorId, Long ticketId) {
        QueueTicket ticket = findAndVerifyOwner(ticketId, doctorId);

        if (ticket.getQueueStatus() != QueueStatus.WAITING && ticket.getQueueStatus() != QueueStatus.CALLED) {
            throw new InvalidAppointmentStatusException("Only WAITING or CALLED tickets can be skipped");
        }

        ticket.setQueueStatus(QueueStatus.SKIPPED);
        ticket = queueTicketRepository.save(ticket);

        log.info("[Queue] Ticket skipped: ticketId={}, doctorId={}", ticketId, doctorId);

        QueueTicketResponse response = buildResponseWithFeign(ticket);

        // Broadcast real-time update
        broadcastQueueUpdate(doctorId, ticket.getTicketNumber(), response.getPatientName(),
                "SKIPPED", "Bệnh nhân bị bỏ qua lượt khám.");

        return response;
    }

    // =====================================================================
    // QUERY METHODS
    // =====================================================================

    @Override
    @Transactional(readOnly = true)
    public List<QueueTicketResponse> getQueueByDoctor(Long doctorId) {
        return queueTicketRepository
                .findByDoctorIdAndQueueStatusInOrderByPriorityAscCreatedAtAsc(
                        doctorId, List.of(QueueStatus.WAITING, QueueStatus.CALLED, QueueStatus.IN_PROGRESS))
                .stream()
                .map(this::buildResponseWithFeign)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public QueueTicketResponse getCurrentServing(Long doctorId) {
        List<QueueTicket> active = queueTicketRepository
                .findByDoctorIdAndQueueStatusInOrderByPriorityAscCreatedAtAsc(
                        doctorId, List.of(QueueStatus.IN_PROGRESS, QueueStatus.CALLED));

        if (active.isEmpty()) {
            return null;
        }

        // Prefer IN_PROGRESS, fallback to CALLED
        QueueTicket current = active.stream()
                .filter(t -> t.getQueueStatus() == QueueStatus.IN_PROGRESS)
                .findFirst()
                .orElse(active.get(0));

        return buildResponseWithFeign(current);
    }

    @Override
    @Transactional(readOnly = true)
    public long getWaitingCount(Long doctorId) {
        return queueTicketRepository.countByDoctorIdAndQueueStatus(doctorId, QueueStatus.WAITING);
    }

    @Override
    @Transactional(readOnly = true)
    public int getEstimatedWaitTime(Long doctorId, Long ticketId) {
        QueueTicket targetTicket = queueTicketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        if (targetTicket.getQueueStatus() != QueueStatus.WAITING) {
            return 0;
        }

        List<QueueTicket> waitingList = queueTicketRepository
                .findByDoctorIdAndQueueStatusInOrderByPriorityAscCreatedAtAsc(
                        doctorId, List.of(QueueStatus.WAITING));

        int position = 0;
        for (int i = 0; i < waitingList.size(); i++) {
            if (waitingList.get(i).getId().equals(ticketId)) {
                position = i + 1;
                break;
            }
        }

        return position * AVG_EXAM_TIME_MINUTES;
    }

    // =====================================================================
    // SCHEDULER: Auto-skip tickets CALLED for > 10 minutes
    // =====================================================================

    @Override
    @Scheduled(cron = "0 */5 * * * *") // Every 5 minutes
    @Transactional
    public void autoSkipExpiredCalledTickets() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(10);
        List<QueueTicket> expired = queueTicketRepository
                .findByQueueStatusAndCalledTimeBefore(QueueStatus.CALLED, threshold);

        expired.forEach(ticket -> {
            ticket.setQueueStatus(QueueStatus.SKIPPED);
            queueTicketRepository.save(ticket);
            log.info("[Scheduler] Ticket auto skipped due to timeout (AUTO_SKIP): ticketId={}, number={}",
                    ticket.getId(), ticket.getTicketNumber());

            // Fetch patient name for websocket broadcast
            String patientName = "Bệnh nhân";
            try {
                PatientSummaryDto pat = patientServiceClient.getPatientById(ticket.getPatientId());
                if (pat != null) patientName = pat.getFullName();
            } catch (Exception e) {
                log.warn("Failed to fetch patient name for auto skip log", e);
            }

            broadcastQueueUpdate(ticket.getDoctorId(), ticket.getTicketNumber(), patientName,
                    "SKIPPED", "Hệ thống tự động bỏ qua lượt khám (quá 10 phút chờ).");
        });
    }

    // =====================================================================
    // PRIVATE HELPERS
    // =====================================================================

    private QueueTicket findAndVerifyOwner(Long ticketId, Long doctorId) {
        QueueTicket ticket = queueTicketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        if (!ticket.getDoctorId().equals(doctorId)) {
            throw new UnauthorizedOperationException("This queue ticket does not belong to this doctor's office");
        }
        return ticket;
    }

    private int calculatePriority(PatientSummaryDto patient, String reason) {
        // 1. Emergency
        if (Boolean.TRUE.equals(patient.getEmergency()) || isEmergencyReason(reason)) {
            return 1;
        }

        // 2. Age-based
        int age = calculateAge(patient.getDateOfBirth());
        if (age < 6 || age > 80) {
            return 2;
        }

        // 3. Appointment (All checked in tickets generated from appointments fall under priority 3)
        return 3;
    }

    private boolean isEmergencyReason(String reason) {
        if (reason == null) return false;
        String lowercase = reason.toLowerCase();
        return lowercase.contains("cấp cứu") ||
               lowercase.contains("nguy kịch") ||
               lowercase.contains("tai nạn") ||
               lowercase.contains("nguy hiểm");
    }

    private int calculateAge(String dobString) {
        if (dobString == null) return 30; // Default middle-aged
        try {
            LocalDate dob = LocalDate.parse(dobString);
            return Period.between(dob, LocalDate.now()).getYears();
        } catch (Exception e) {
            log.warn("Failed to parse dateOfBirth string: {}. Defaulting age to 30.", dobString);
            return 30;
        }
    }

    private synchronized String generateTicketNumber() {
        String todayStr = LocalDate.now().format(DATE_FORMAT);
        String prefix = "Q-" + todayStr + "-";

        Optional<String> lastTicket = queueTicketRepository.findTopTicketByPrefix(prefix);
        int sequence = 1;

        if (lastTicket.isPresent()) {
            String ticketCode = lastTicket.get();
            try {
                String seqStr = ticketCode.substring(ticketCode.lastIndexOf("-") + 1);
                sequence = Integer.parseInt(seqStr) + 1;
            } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
                log.warn("Could not parse sequence from ticket number: {}. Defaulting sequence to 1.", ticketCode);
            }
        }

        return prefix + String.format("%05d", sequence);
    }

    private QueueTicketResponse buildResponseWithFeign(QueueTicket ticket) {
        PatientSummaryDto patient = null;
        StaffSummaryDto doctor = null;
        try {
            patient = patientServiceClient.getPatientById(ticket.getPatientId());
        } catch (Exception e) {
            log.warn("Failed to retrieve patient metadata via Feign", e);
        }
        try {
            doctor = identityServiceClient.getStaffById(ticket.getDoctorId());
        } catch (Exception e) {
            log.warn("Failed to retrieve doctor metadata via Feign", e);
        }
        return buildResponse(ticket, patient, doctor);
    }

    private QueueTicketResponse buildResponse(QueueTicket ticket,
                                               PatientSummaryDto patient,
                                               StaffSummaryDto doctor) {
        String label = "Bình thường";
        switch (ticket.getPriority()) {
            case 1: label = "Cấp cứu (Khẩn cấp)"; break;
            case 2: label = "Ưu tiên (Trẻ em/Người già)"; break;
            case 3: label = "Lịch hẹn trước"; break;
            case 4: default: label = "Bình thường"; break;
        }

        return QueueTicketResponse.builder()
                .id(ticket.getId())
                .ticketNumber(ticket.getTicketNumber())
                .appointmentId(ticket.getAppointmentId())
                .patientId(ticket.getPatientId())
                .patientName(patient != null ? patient.getFullName() : "N/A")
                .doctorId(ticket.getDoctorId())
                .doctorName(doctor != null ? doctor.getFullName() : "N/A")
                .priority(ticket.getPriority())
                .priorityLabel(label)
                .queueStatus(ticket.getQueueStatus())
                .queueStatusDisplay(ticket.getQueueStatus().getDisplayName())
                .calledTime(ticket.getCalledTime())
                .completedTime(ticket.getCompletedTime())
                .createdAt(ticket.getCreatedAt())
                .build();
    }

    private void broadcastQueueUpdate(Long doctorId, String ticketNumber, String patientName,
                                      String status, String message) {
        try {
            QueueUpdateMessage payload = QueueUpdateMessage.builder()
                    .doctorId(doctorId)
                    .ticketNumber(ticketNumber)
                    .patientName(patientName)
                    .status(status)
                    .message(message)
                    .build();

            messagingTemplate.convertAndSend("/topic/queue/" + doctorId, payload);
            log.info("[WebSocket] Broadcasted update to /topic/queue/{}: status={}", doctorId, status);
        } catch (Exception e) {
            log.error("[WebSocket] Failed to broadcast queue update: {}", e.getMessage());
        }
    }
}
