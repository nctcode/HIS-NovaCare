package com.hospital.risservice.service;

import com.hospital.risservice.config.RabbitMQConfig;
import com.hospital.risservice.domain.*;
import com.hospital.risservice.dto.ImagingReportRequest;
import com.hospital.risservice.dto.ImagingReportResponse;
import com.hospital.risservice.event.ImagingResultReadyEvent;
import com.hospital.risservice.exception.InvalidStatusException;
import com.hospital.risservice.exception.ResourceNotFoundException;
import com.hospital.risservice.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImagingReportService {

    private final ImagingReportRepository reportRepository;
    private final ImagingOrderRepository orderRepository;
    private final ImagingModalityRepository modalityRepository;

    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public ImagingReportResponse createOrUpdateReport(Long orderId, ImagingReportRequest request, Long radiologistId) {
        log.info("Creating or updating draft report for order ID {} by radiologist {}", orderId, radiologistId);

        ImagingOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu chụp ID: " + orderId));

        if (order.getStatus() != ImagingOrderStatus.COMPLETED) {
            throw new InvalidStatusException("Báo cáo chỉ có thể viết sau khi đã hoàn thành việc chụp (COMPLETED)");
        }

        Optional<ImagingReport> existing = reportRepository.findByImagingOrderId(orderId);
        ImagingReport report = existing.orElseGet(ImagingReport::new);

        if (report.getReportStatus() == ReportStatus.COMPLETED) {
            throw new InvalidStatusException("Không thể chỉnh sửa báo cáo đã được duyệt hoàn thành");
        }

        report.setImagingOrderId(orderId);
        report.setRadiologistId(radiologistId);
        report.setFindings(request.getFindings());
        report.setImpression(request.getImpression());
        report.setRecommendations(request.getRecommendations());
        report.setReportContent(request.getReportContent());
        if (request.getIsUrgent() != null) {
            report.setIsUrgent(request.getIsUrgent());
        }
        report.setReportStatus(ReportStatus.DRAFT);

        report = reportRepository.save(report);
        return mapToResponse(report);
    }

    @Transactional
    public ImagingReportResponse submitReport(Long reportId) {
        ImagingReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy báo cáo ID: " + reportId));

        if (report.getReportStatus() != ReportStatus.DRAFT) {
            throw new InvalidStatusException("Gửi duyệt chỉ áp dụng khi báo cáo ở trạng thái DRAFT");
        }

        report.setReportStatus(ReportStatus.PENDING);
        report = reportRepository.save(report);
        return mapToResponse(report);
    }

    @Transactional
    public ImagingReportResponse validateReport(Long reportId) {
        ImagingReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy báo cáo ID: " + reportId));

        if (report.getReportStatus() != ReportStatus.PENDING && report.getReportStatus() != ReportStatus.DRAFT) {
            throw new InvalidStatusException("Duyệt báo cáo chỉ áp dụng khi ở trạng thái DRAFT hoặc PENDING");
        }

        report.setReportStatus(ReportStatus.COMPLETED);
        report.setValidatedAt(LocalDateTime.now());
        report = reportRepository.save(report);

        // Fetch Order and Modality details for billing/notification integration
        ImagingOrder order = orderRepository.findById(report.getImagingOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu chụp liên kết"));

        ImagingModality modality = modalityRepository.findByModalityCode(order.getModalityCode())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục phương thức chụp"));

        BigDecimal finalPrice = modality.getPrice();
        BigDecimal contrastPrice = modality.getContrastPrice();
        boolean requiresContrast = modality.getRequiresContrast() != null && modality.getRequiresContrast();

        // Dispatch ImagingResultReadyEvent
        try {
            ImagingResultReadyEvent event = ImagingResultReadyEvent.builder()
                    .imagingOrderId(order.getId())
                    .orderCode(order.getOrderCode())
                    .encounterId(order.getEncounterId())
                    .patientId(order.getPatientId())
                    .doctorId(order.getDoctorId())
                    .modalityCode(order.getModalityCode())
                    .modalityName(modality.getModalityName())
                    .findings(report.getFindings())
                    .impression(report.getImpression())
                    .recommendations(report.getRecommendations())
                    .isUrgent(report.getIsUrgent())
                    .price(finalPrice)
                    .contrastPrice(contrastPrice)
                    .requiresContrast(requiresContrast)
                    .completedAt(LocalDateTime.now())
                    .build();

            rabbitTemplate.convertAndSend(RabbitMQConfig.RIS_EXCHANGE, RabbitMQConfig.RIS_RESULT_READY_KEY, event);
            log.info("Published ImagingResultReadyEvent for order: {}", order.getOrderCode());
        } catch (Exception e) {
            log.error("Failed to publish ImagingResultReadyEvent: {}", e.getMessage());
        }

        return mapToResponse(report);
    }

    private ImagingReportResponse mapToResponse(ImagingReport entity) {
        return ImagingReportResponse.builder()
                .id(entity.getId())
                .imagingOrderId(entity.getImagingOrderId())
                .radiologistId(entity.getRadiologistId())
                .findings(entity.getFindings())
                .impression(entity.getImpression())
                .recommendations(entity.getRecommendations())
                .isUrgent(entity.getIsUrgent())
                .reportStatus(entity.getReportStatus().name())
                .validatedAt(entity.getValidatedAt())
                .reportContent(entity.getReportContent())
                .build();
    }
}
