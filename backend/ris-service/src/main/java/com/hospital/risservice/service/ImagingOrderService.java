package com.hospital.risservice.service;

import com.hospital.risservice.client.*;
import com.hospital.risservice.config.RabbitMQConfig;
import com.hospital.risservice.domain.*;
import com.hospital.risservice.dto.*;
import com.hospital.risservice.event.ImagingOrderCreatedEvent;
import com.hospital.risservice.exception.InvalidStatusException;
import com.hospital.risservice.exception.ResourceNotFoundException;
import com.hospital.risservice.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImagingOrderService {

    private final ImagingOrderRepository orderRepository;
    private final ImagingModalityRepository modalityRepository;
    private final ImagingStudyRepository studyRepository;
    private final ImagingReportRepository reportRepository;

    private final EncounterServiceClient encounterServiceClient;
    private final PatientServiceClient patientServiceClient;
    private final IdentityServiceClient identityServiceClient;

    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public ImagingOrderResponse createImagingOrder(ImagingOrderRequest request, Long doctorProfileId) {
        log.info("Creating imaging order for encounter: {}, modality: {}", request.getEncounterId(), request.getModalityCode());

        // 1. Verify encounter is active
        EncounterDto encounter = null;
        try {
            encounter = encounterServiceClient.getEncounterById(request.getEncounterId());
        } catch (Exception e) {
            log.error("Feign check failed for encounter ID: {}", request.getEncounterId(), e);
        }

        if (encounter == null) {
            throw new IllegalArgumentException("Không thể xác minh đợt khám bệnh (Encounter ID không hợp lệ)");
        }
        if (!"IN_PROGRESS".equalsIgnoreCase(encounter.getStatus())) {
            throw new InvalidStatusException("Đợt khám bệnh không hoạt động (Trạng thái hiện tại: " + encounter.getStatus() + ")");
        }

        // 2. Resolve modality catalog details
        ImagingModality modality = modalityRepository.findByModalityCode(request.getModalityCode())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phương thức chụp: " + request.getModalityCode()));

        // 3. Generate unique order code
        String orderCode = generateOrderCode();

        // 4. Create and save order
        ImagingPriority priority = request.getPriority() != null 
                ? ImagingPriority.valueOf(request.getPriority().toUpperCase()) 
                : ImagingPriority.ROUTINE;

        ImagingOrder order = ImagingOrder.builder()
                .orderCode(orderCode)
                .encounterId(request.getEncounterId())
                .patientId(encounter.getPatientId())
                .doctorId(doctorProfileId != null ? doctorProfileId : encounter.getDoctorId())
                .modalityCode(modality.getModalityCode())
                .bodyPart(request.getBodyPart())
                .clinicalIndication(request.getClinicalIndication())
                .priority(priority)
                .status(ImagingOrderStatus.ORDERED)
                .notes(request.getNotes())
                .orderedAt(LocalDateTime.now())
                .build();

        order = orderRepository.save(order);

        // 5. Dispatch RabbitMQ order created event
        try {
            ImagingOrderCreatedEvent event = ImagingOrderCreatedEvent.builder()
                    .imagingOrderId(order.getId())
                    .orderCode(order.getOrderCode())
                    .encounterId(order.getEncounterId())
                    .patientId(order.getPatientId())
                    .doctorId(order.getDoctorId())
                    .modalityCode(order.getModalityCode())
                    .priority(order.getPriority().name())
                    .orderedAt(order.getOrderedAt())
                    .build();

            rabbitTemplate.convertAndSend(RabbitMQConfig.RIS_EXCHANGE, RabbitMQConfig.RIS_ORDER_CREATED_KEY, event);
            log.info("Published ImagingOrderCreatedEvent: {}", order.getOrderCode());
        } catch (Exception e) {
            log.error("Failed to publish ImagingOrderCreatedEvent: {}", e.getMessage());
        }

        return mapToResponse(order);
    }

    @Transactional
    public ImagingOrderResponse scheduleOrder(Long orderId, ImagingScheduleRequest request) {
        ImagingOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu chụp ID: " + orderId));

        if (order.getStatus() != ImagingOrderStatus.ORDERED) {
            throw new InvalidStatusException("Lên lịch chỉ áp dụng khi trạng thái là ORDERED");
        }

        order.setStatus(ImagingOrderStatus.SCHEDULED);
        order.setScheduledAt(request.getScheduledAt());
        order.setNotes(order.getNotes() != null ? order.getNotes() + " | Phòng chụp: " + request.getRoomId() : "Phòng chụp: " + request.getRoomId());
        order = orderRepository.save(order);

        log.info("Scheduled imaging order {} for {}", order.getOrderCode(), request.getScheduledAt());
        return mapToResponse(order);
    }

    @Transactional
    public ImagingOrderResponse startAcquisition(Long orderId) {
        ImagingOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu chụp ID: " + orderId));

        if (order.getStatus() != ImagingOrderStatus.SCHEDULED) {
            throw new InvalidStatusException("Bắt đầu chụp chỉ áp dụng khi trạng thái là SCHEDULED");
        }

        order.setStatus(ImagingOrderStatus.IN_PROGRESS);
        order = orderRepository.save(order);

        log.info("Started acquisition for imaging order {}", order.getOrderCode());
        return mapToResponse(order);
    }

    @Transactional
    public ImagingOrderResponse completeOrder(Long orderId) {
        ImagingOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu chụp ID: " + orderId));

        if (order.getStatus() != ImagingOrderStatus.IN_PROGRESS) {
            throw new InvalidStatusException("Hoàn thành chụp chỉ áp dụng khi đang chụp (IN_PROGRESS)");
        }

        // Verify that study information exists
        boolean studyExists = studyRepository.findByImagingOrderId(orderId).isPresent();
        if (!studyExists) {
            throw new InvalidStatusException("Vui lòng tải hình ảnh/study trước khi hoàn thành yêu cầu");
        }

        order.setStatus(ImagingOrderStatus.COMPLETED);
        order.setPerformedAt(LocalDateTime.now());
        order = orderRepository.save(order);

        log.info("Completed acquisition for imaging order {}", order.getOrderCode());
        return mapToResponse(order);
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        ImagingOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu chụp ID: " + orderId));

        if (order.getStatus() != ImagingOrderStatus.ORDERED && order.getStatus() != ImagingOrderStatus.SCHEDULED) {
            throw new InvalidStatusException("Hủy yêu cầu chỉ cho phép khi chưa thực hiện chụp (ORDERED hoặc SCHEDULED)");
        }

        order.setStatus(ImagingOrderStatus.CANCELLED);
        orderRepository.save(order);
        log.info("Cancelled imaging order: {}", order.getOrderCode());
    }

    @Transactional(readOnly = true)
    public List<ImagingOrderResponse> getOrdersByEncounter(Long encounterId) {
        return orderRepository.findByEncounterId(encounterId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ImagingOrderResponse> getPatientOrders(Long patientId) {
        return orderRepository.findByPatientIdOrderByOrderedAtDesc(patientId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ImagingOrderResponse> getOrdersByStatus(String statusStr) {
        ImagingOrderStatus status = ImagingOrderStatus.valueOf(statusStr.toUpperCase());
        return orderRepository.findByStatusOrderByOrderedAtDesc(status).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ImagingOrderResponse> filterOrders(Long patientId, String statusStr, LocalDateTime fromDate, LocalDateTime toDate) {
        ImagingOrderStatus status = null;
        if (statusStr != null && !statusStr.trim().isEmpty() && !"ALL".equalsIgnoreCase(statusStr)) {
            status = ImagingOrderStatus.valueOf(statusStr.toUpperCase());
        }
        return orderRepository.filterOrders(patientId, status, fromDate, toDate).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ImagingOrderResponse getOrderById(Long id) {
        ImagingOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu chụp ID: " + id));
        return mapToResponse(order);
    }

    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void autoRejectExpiredOrders() {
        log.info("[Scheduler] Checking for imaging orders pending scheduling for more than 7 days");
        LocalDateTime limit = LocalDateTime.now().minusDays(7);
        List<ImagingOrder> expired = orderRepository.findByStatusAndOrderedAtBefore(ImagingOrderStatus.ORDERED, limit);
        for (ImagingOrder order : expired) {
            log.info("[Scheduler] Rejecting expired imaging order: {}", order.getOrderCode());
            order.setStatus(ImagingOrderStatus.REJECTED);
            orderRepository.save(order);
        }
    }

    private synchronized String generateOrderCode() {
        String year = String.valueOf(LocalDate.now().getYear());
        String prefix = "RIS-" + year + "-";
        String maxId = orderRepository.findMaxOrderCode(prefix + "%");
        long seq = 1;
        if (maxId != null && maxId.length() > prefix.length()) {
            try {
                seq = Long.parseLong(maxId.substring(prefix.length())) + 1;
            } catch (Exception ignored) {}
        }
        return prefix + String.format("%05d", seq);
    }

    public ImagingOrderResponse mapToResponse(ImagingOrder order) {
        ImagingModality modality = modalityRepository.findByModalityCode(order.getModalityCode()).orElse(null);
        String modalityName = modality != null ? modality.getModalityName() : order.getModalityCode();

        ImagingOrderResponse.ImagingOrderResponseBuilder builder = ImagingOrderResponse.builder()
                .id(order.getId())
                .orderCode(order.getOrderCode())
                .encounterId(order.getEncounterId())
                .patientId(order.getPatientId())
                .doctorId(order.getDoctorId())
                .modalityCode(order.getModalityCode())
                .modalityName(modalityName)
                .bodyPart(order.getBodyPart())
                .clinicalIndication(order.getClinicalIndication())
                .priority(order.getPriority().name())
                .status(order.getStatus().name())
                .orderedAt(order.getOrderedAt())
                .scheduledAt(order.getScheduledAt())
                .performedAt(order.getPerformedAt())
                .completedAt(order.getCompletedAt())
                .notes(order.getNotes());

        // Attach Study details if present
        Optional<ImagingStudy> study = studyRepository.findByImagingOrderId(order.getId());
        study.ifPresent(imagingStudy -> builder.study(ImagingOrderResponse.ImagingStudyResponse.builder()
                .id(imagingStudy.getId())
                .studyUid(imagingStudy.getStudyUid())
                .studyDate(imagingStudy.getStudyDate())
                .studyDescription(imagingStudy.getStudyDescription())
                .seriesCount(imagingStudy.getSeriesCount())
                .imageCount(imagingStudy.getImageCount())
                .dicomPath(imagingStudy.getDicomPath())
                .pacsUid(imagingStudy.getPacsUid())
                .storageSize(imagingStudy.getStorageSize())
                .build()));

        // Attach Report details if present
        Optional<ImagingReport> report = reportRepository.findByImagingOrderId(order.getId());
        report.ifPresent(imagingReport -> {
            String radiologistName = "BS CĐHA";
            try {
                StaffDto radiologist = identityServiceClient.getStaffById(imagingReport.getRadiologistId());
                if (radiologist != null) {
                    radiologistName = radiologist.getFullName();
                }
            } catch (Exception ignored) {}

            builder.report(ImagingReportResponse.builder()
                    .id(imagingReport.getId())
                    .imagingOrderId(imagingReport.getImagingOrderId())
                    .radiologistId(imagingReport.getRadiologistId())
                    .radiologistName(radiologistName)
                    .findings(imagingReport.getFindings())
                    .impression(imagingReport.getImpression())
                    .recommendations(imagingReport.getRecommendations())
                    .isUrgent(imagingReport.getIsUrgent())
                    .reportStatus(imagingReport.getReportStatus().name())
                    .validatedAt(imagingReport.getValidatedAt())
                    .reportContent(imagingReport.getReportContent())
                    .build());
        });

        // Resolve names dynamically
        try {
            PatientDto patient = patientServiceClient.getPatientById(order.getPatientId());
            if (patient != null) {
                builder.patientName(patient.getFullName());
            }
        } catch (Exception ignored) {}

        try {
            StaffDto doctor = identityServiceClient.getStaffById(order.getDoctorId());
            if (doctor != null) {
                builder.doctorName(doctor.getFullName());
            }
        } catch (Exception ignored) {}

        return builder.build();
    }
}
