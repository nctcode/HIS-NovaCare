package com.hospital.risservice.service;

import com.hospital.risservice.domain.*;
import com.hospital.risservice.dto.ImagingReportRequest;
import com.hospital.risservice.repository.ImagingModalityRepository;
import com.hospital.risservice.repository.ImagingOrderRepository;
import com.hospital.risservice.repository.ImagingReportRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ImagingReportServiceTest {

    @Mock
    private ImagingReportRepository reportRepository;

    @Mock
    private ImagingOrderRepository orderRepository;

    @Mock
    private ImagingModalityRepository modalityRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private ImagingReportService reportService;

    @Test
    public void testCreateReportDraftSuccess() {
        // Arrange
        ImagingOrder order = ImagingOrder.builder()
                .id(100L)
                .status(ImagingOrderStatus.COMPLETED)
                .build();

        ImagingReportRequest request = new ImagingReportRequest();
        request.setFindings("Không phát hiện tổn thương sọ não");
        request.setImpression("Bình thường");

        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));
        when(reportRepository.findByImagingOrderId(100L)).thenReturn(Optional.empty());
        when(reportRepository.save(any(ImagingReport.class))).thenAnswer(inv -> {
            ImagingReport r = inv.getArgument(0);
            r.setId(200L);
            return r;
        });

        // Act
        var res = reportService.createOrUpdateReport(100L, request, 30L);

        // Assert
        assertNotNull(res);
        assertEquals(200L, res.getId());
        assertEquals("DRAFT", res.getReportStatus());
        verify(reportRepository).save(any(ImagingReport.class));
    }

    @Test
    public void testValidateReportSuccess() {
        // Arrange
        ImagingReport report = ImagingReport.builder()
                .id(200L)
                .imagingOrderId(100L)
                .reportStatus(ReportStatus.PENDING)
                .findings("Tổn thương xương cánh tay")
                .impression("Gãy xương")
                .build();

        ImagingOrder order = ImagingOrder.builder()
                .id(100L)
                .orderCode("RIS-2026-00001")
                .encounterId(1L)
                .patientId(10L)
                .doctorId(5L)
                .modalityCode("XRAY")
                .build();

        ImagingModality modality = ImagingModality.builder()
                .modalityCode("XRAY")
                .modalityName("Digital X-Ray")
                .price(BigDecimal.valueOf(150000.00))
                .contrastPrice(BigDecimal.ZERO)
                .requiresContrast(false)
                .build();

        when(reportRepository.findById(200L)).thenReturn(Optional.of(report));
        when(reportRepository.save(any(ImagingReport.class))).thenReturn(report);
        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));
        when(modalityRepository.findByModalityCode("XRAY")).thenReturn(Optional.of(modality));

        // Act
        var res = reportService.validateReport(200L);

        // Assert
        assertNotNull(res);
        assertEquals("COMPLETED", res.getReportStatus());
        verify(rabbitTemplate).convertAndSend(anyString(), anyString(), any(Object.class));
    }
}
