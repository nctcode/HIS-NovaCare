package com.hospital.labservice.service;

import com.hospital.labservice.client.EncounterServiceClient;
import com.hospital.labservice.client.IdentityServiceClient;
import com.hospital.labservice.client.PatientServiceClient;
import com.hospital.labservice.config.RabbitMQConfig;
import com.hospital.labservice.domain.*;
import com.hospital.labservice.dto.*;
import com.hospital.labservice.event.LabOrderCreatedEvent;
import com.hospital.labservice.event.LabResultReadyEvent;
import com.hospital.labservice.exception.*;
import com.hospital.labservice.repository.*;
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
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LabOrderService {

    private final LabOrderRepository orderRepository;
    private final LabResultRepository resultRepository;
    private final LabSampleRepository sampleRepository;
    private final LabTestCatalogRepository catalogRepository;

    private final EncounterServiceClient encounterServiceClient;
    private final PatientServiceClient patientServiceClient;
    private final IdentityServiceClient identityServiceClient;

    private final LabResultValidationService validationService;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public LabOrderResponse createLabOrder(LabOrderRequest request, Long doctorProfileId) {
        log.info("Creating lab order for encounter: {}, test: {}", request.getEncounterId(), request.getTestCode());
        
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
            throw new InvalidLabOrderStatusException("Đợt khám bệnh không hoạt động (Trạng thái hiện tại: " + encounter.getStatus() + ")");
        }

        // 2. Resolve test details from catalog
        LabTestCatalog test = catalogRepository.findByTestCodeAndActiveTrue(request.getTestCode())
                .orElseThrow(() -> new LabTestNotFoundException("Không tìm thấy xét nghiệm: " + request.getTestCode()));

        // 3. Generate unique order code
        String orderCode = generateOrderCode();

        // 4. Create and save order
        LabOrder order = LabOrder.builder()
                .orderCode(orderCode)
                .encounterId(request.getEncounterId())
                .patientId(encounter.getPatientId())
                .doctorId(doctorProfileId != null ? doctorProfileId : encounter.getDoctorId())
                .testCode(test.getTestCode())
                .testName(test.getTestName())
                .sampleType(test.getSampleType())
                .priority(request.getPriority())
                .status(LabOrderStatus.ORDERED)
                .notes(request.getNotes())
                .build();

        order = orderRepository.save(order);

        // 5. Dispatch RabbitMQ order created notification
        try {
            LabOrderCreatedEvent event = LabOrderCreatedEvent.builder()
                    .labOrderId(order.getId())
                    .orderCode(order.getOrderCode())
                    .encounterId(order.getEncounterId())
                    .patientId(order.getPatientId())
                    .doctorId(order.getDoctorId())
                    .testCode(order.getTestCode())
                    .testName(order.getTestName())
                    .priority(order.getPriority().name())
                    .orderedAt(order.getOrderedAt())
                    .build();

            rabbitTemplate.convertAndSend(RabbitMQConfig.LAB_EXCHANGE, RabbitMQConfig.LAB_ORDER_CREATED_KEY, event);
            log.info("Published LabOrderCreatedEvent: {}", order.getOrderCode());
        } catch (Exception e) {
            log.error("Failed to publish LabOrderCreatedEvent: {}", e.getMessage());
        }

        return mapToResponse(order);
    }

    @Transactional
    public LabOrderResponse collectSample(Long orderId, LabSampleRequest request, Long techProfileId) {
        LabOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new LabOrderNotFoundException("Không tìm thấy yêu cầu xét nghiệm ID: " + orderId));

        if (order.getStatus() != LabOrderStatus.ORDERED) {
            throw new InvalidLabOrderStatusException("Lấy mẫu chỉ áp dụng khi trạng thái là ORDERED");
        }

        Optional<LabSample> existing = sampleRepository.findByLabOrderId(orderId);
        if (existing.isPresent()) {
            throw new SampleAlreadyCollectedException("Mẫu đã được lấy trước đó");
        }

        // Generate sample ID barcode
        String sampleId = "SMP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        LabSample sample = LabSample.builder()
                .labOrderId(orderId)
                .sampleId(sampleId)
                .sampleType(request.getSampleType() != null ? request.getSampleType() : order.getSampleType())
                .collectionDate(LocalDateTime.now())
                .collectedBy(techProfileId)
                .containerType(request.getContainerType())
                .quantity(request.getQuantity())
                .storageLocation(request.getStorageLocation())
                .notes(request.getNotes())
                .build();

        sampleRepository.save(sample);

        order.setStatus(LabOrderStatus.COLLECTED);
        order.setCollectedAt(LocalDateTime.now());
        order = orderRepository.save(order);

        return mapToResponse(order);
    }

    @Transactional
    public LabOrderResponse startProcessing(Long orderId) {
        LabOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new LabOrderNotFoundException("Không tìm thấy yêu cầu xét nghiệm ID: " + orderId));

        if (order.getStatus() != LabOrderStatus.COLLECTED) {
            throw new InvalidLabOrderStatusException("Bắt đầu xét nghiệm chỉ áp dụng sau khi đã lấy mẫu (COLLECTED)");
        }

        order.setStatus(LabOrderStatus.IN_PROGRESS);
        order.setReceivedAt(LocalDateTime.now());
        order = orderRepository.save(order);

        return mapToResponse(order);
    }

    @Transactional
    public LabOrderResponse submitResult(Long orderId, LabResultRequest request, Long techProfileId) {
        LabOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new LabOrderNotFoundException("Không tìm thấy yêu cầu xét nghiệm ID: " + orderId));

        if (order.getStatus() != LabOrderStatus.IN_PROGRESS) {
            throw new InvalidLabOrderStatusException("Nhập kết quả chỉ áp dụng khi đang xét nghiệm (IN_PROGRESS)");
        }

        final String lookupCode = order.getTestCode();
        LabTestCatalog test = catalogRepository.findByTestCode(lookupCode)
                .orElseThrow(() -> new LabTestNotFoundException("Không tìm thấy catalog cho xét nghiệm: " + lookupCode));

        // Run automated validation
        LabResultValidationService.ValidationResult valRes = validationService.validateResult(
                order.getTestCode(),
                request.getResultValue(),
                test.getReferenceRange()
        );

        // Map to result details
        LabResult result = LabResult.builder()
                .labOrderId(orderId)
                .testCode(order.getTestCode())
                .testName(order.getTestName())
                .resultValue(request.getResultValue())
                .unit(test.getUnit())
                .referenceRange(test.getReferenceRange())
                .isAbnormal(request.getIsAbnormal() != null ? request.getIsAbnormal() : valRes.isAbnormal)
                .abnormalFlag(request.getAbnormalFlag() != null ? request.getAbnormalFlag() : valRes.flag)
                .interpretedText(request.getInterpretedText())
                .validatedBy(techProfileId)
                .validatedAt(LocalDateTime.now())
                .build();

        resultRepository.save(result);

        order.setStatus(LabOrderStatus.COMPLETED);
        order.setCompletedAt(LocalDateTime.now());
        order = orderRepository.save(order);

        // Dispatch LabResultReadyEvent
        try {
            LabResultReadyEvent event = LabResultReadyEvent.builder()
                    .labOrderId(order.getId())
                    .orderCode(order.getOrderCode())
                    .encounterId(order.getEncounterId())
                    .patientId(order.getPatientId())
                    .testCode(order.getTestCode())
                    .testName(order.getTestName())
                    .resultValue(result.getResultValue())
                    .unit(result.getUnit())
                    .referenceRange(result.getReferenceRange())
                    .isAbnormal(result.getIsAbnormal())
                    .abnormalFlag(result.getAbnormalFlag())
                    .price(test.getPrice())
                    .completedAt(order.getCompletedAt())
                    .build();

            rabbitTemplate.convertAndSend(RabbitMQConfig.LAB_EXCHANGE, RabbitMQConfig.LAB_RESULT_READY_KEY, event);
            log.info("Published LabResultReadyEvent: {}", order.getOrderCode());
        } catch (Exception e) {
            log.error("Failed to publish LabResultReadyEvent: {}", e.getMessage());
        }

        return mapToResponse(order);
    }

    @Transactional(readOnly = true)
    public List<LabOrderResponse> getResultsByEncounter(Long encounterId) {
        return orderRepository.findByEncounterId(encounterId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LabOrderResponse> getPatientOrders(Long patientId) {
        return orderRepository.findByPatientIdOrderByOrderedAtDesc(patientId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LabOrderResponse> getOrdersByStatus(String statusStr) {
        LabOrderStatus status = LabOrderStatus.valueOf(statusStr.toUpperCase());
        return orderRepository.findByStatusOrderByOrderedAtDesc(status).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LabOrderResponse> filterOrders(Long patientId, String statusStr, LocalDateTime fromDate, LocalDateTime toDate) {
        LabOrderStatus status = null;
        if (statusStr != null && !statusStr.trim().isEmpty() && !"ALL".equalsIgnoreCase(statusStr)) {
            status = LabOrderStatus.valueOf(statusStr.toUpperCase());
        }
        return orderRepository.filterOrders(patientId, status, fromDate, toDate).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LabOrderResponse getOrderById(Long id) {
        LabOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new LabOrderNotFoundException("Không tìm thấy yêu cầu xét nghiệm ID: " + id));
        return mapToResponse(order);
    }

    @Transactional
    public void cancelOrder(Long orderId, Long doctorProfileId) {
        LabOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new LabOrderNotFoundException("Không tìm thấy yêu cầu xét nghiệm ID: " + orderId));

        if (order.getStatus() != LabOrderStatus.ORDERED && order.getStatus() != LabOrderStatus.COLLECTED) {
            throw new InvalidLabOrderStatusException("Hủy yêu cầu chỉ cho phép khi trạng thái là ORDERED hoặc COLLECTED");
        }

        order.setStatus(LabOrderStatus.CANCELLED);
        orderRepository.save(order);
    }

    // Cron job: run daily to auto-reject orders not collected for over 7 days
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void autoRejectExpiredOrders() {
        log.info("[Scheduler] Checking for lab orders pending collection for more than 7 days");
        LocalDateTime limit = LocalDateTime.now().minusDays(7);
        List<LabOrder> expired = orderRepository.findByStatusAndOrderedAtBefore(LabOrderStatus.ORDERED, limit);
        for (LabOrder order : expired) {
            log.info("[Scheduler] Rejecting expired lab order: {}", order.getOrderCode());
            order.setStatus(LabOrderStatus.REJECTED);
            orderRepository.save(order);
        }
    }

    private synchronized String generateOrderCode() {
        String year = String.valueOf(LocalDate.now().getYear());
        String prefix = "LAB-" + year + "-";
        String maxId = orderRepository.findMaxOrderCode(prefix + "%");
        long seq = 1;
        if (maxId != null && maxId.length() > prefix.length()) {
            try {
                seq = Long.parseLong(maxId.substring(prefix.length())) + 1;
            } catch (Exception ignored) {}
        }
        return prefix + String.format("%05d", seq);
    }

    private LabOrderResponse mapToResponse(LabOrder order) {
        LabOrderResponse.LabOrderResponseBuilder builder = LabOrderResponse.builder()
                .id(order.getId())
                .orderCode(order.getOrderCode())
                .encounterId(order.getEncounterId())
                .patientId(order.getPatientId())
                .doctorId(order.getDoctorId())
                .testCode(order.getTestCode())
                .testName(order.getTestName())
                .sampleType(order.getSampleType())
                .priority(order.getPriority().name())
                .status(order.getStatus().name())
                .orderedAt(order.getOrderedAt())
                .collectedAt(order.getCollectedAt())
                .receivedAt(order.getReceivedAt())
                .completedAt(order.getCompletedAt())
                .notes(order.getNotes());

        // Attach sample details if collected
        Optional<LabSample> sample = sampleRepository.findByLabOrderId(order.getId());
        sample.ifPresent(labSample -> {
            builder.sampleId(labSample.getSampleId());
            builder.containerType(labSample.getContainerType());
        });

        // Attach result details if completed
        List<LabResult> results = resultRepository.findAllByLabOrderId(order.getId());
        if (!results.isEmpty()) {
            LabResult res = results.get(0); // Standard single result details
            builder.result(LabResultResponse.builder()
                    .id(res.getId())
                    .labOrderId(res.getLabOrderId())
                    .testCode(res.getTestCode())
                    .testName(res.getTestName())
                    .resultValue(res.getResultValue())
                    .unit(res.getUnit())
                    .referenceRange(res.getReferenceRange())
                    .isAbnormal(res.getIsAbnormal())
                    .abnormalFlag(res.getAbnormalFlag())
                    .interpretedText(res.getInterpretedText())
                    .validatedBy(res.getValidatedBy())
                    .validatedAt(res.getValidatedAt())
                    .build());
        }

        // Try to fetch patient/doctor details dynamically
        try {
            PatientDto patient = patientServiceClient.getPatientById(order.getPatientId());
            if (patient != null) {
                builder.patientName(patient.getFullName());
                builder.patientPhone(patient.getPhone());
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
