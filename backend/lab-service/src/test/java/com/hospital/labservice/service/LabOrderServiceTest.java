package com.hospital.labservice.service;

import com.hospital.labservice.client.EncounterServiceClient;
import com.hospital.labservice.client.IdentityServiceClient;
import com.hospital.labservice.client.PatientServiceClient;
import com.hospital.labservice.domain.*;
import com.hospital.labservice.dto.EncounterDto;
import com.hospital.labservice.dto.LabOrderRequest;
import com.hospital.labservice.dto.LabResultRequest;
import com.hospital.labservice.dto.LabSampleRequest;
import com.hospital.labservice.repository.LabOrderRepository;
import com.hospital.labservice.repository.LabResultRepository;
import com.hospital.labservice.repository.LabSampleRepository;
import com.hospital.labservice.repository.LabTestCatalogRepository;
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
public class LabOrderServiceTest {

    @Mock
    private LabOrderRepository orderRepository;

    @Mock
    private LabResultRepository resultRepository;

    @Mock
    private LabSampleRepository sampleRepository;

    @Mock
    private LabTestCatalogRepository catalogRepository;

    @Mock
    private EncounterServiceClient encounterServiceClient;

    @Mock
    private PatientServiceClient patientServiceClient;

    @Mock
    private IdentityServiceClient identityServiceClient;

    @Mock
    private LabResultValidationService validationService;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private LabOrderService orderService;

    @Test
    public void testCreateLabOrderSuccess() {
        // Arrange
        LabOrderRequest request = LabOrderRequest.builder()
                .encounterId(1L)
                .testCode("GLUCOSE")
                .priority(LabPriority.ROUTINE)
                .build();

        EncounterDto encounter = EncounterDto.builder()
                .id(1L)
                .patientId(10L)
                .doctorId(5L)
                .status("IN_PROGRESS")
                .build();

        LabTestCatalog test = LabTestCatalog.builder()
                .testCode("GLUCOSE")
                .testName("Glucose Test")
                .price(BigDecimal.valueOf(60000.00))
                .active(true)
                .build();

        when(encounterServiceClient.getEncounterById(1L)).thenReturn(encounter);
        when(catalogRepository.findByTestCodeAndActiveTrue("GLUCOSE")).thenReturn(Optional.of(test));
        when(orderRepository.save(any(LabOrder.class))).thenAnswer(inv -> {
            LabOrder o = inv.getArgument(0);
            o.setId(100L);
            return o;
        });

        // Act
        var res = orderService.createLabOrder(request, 5L);

        // Assert
        assertNotNull(res);
        assertEquals(100L, res.getId());
        assertEquals("ORDERED", res.getStatus());
        verify(orderRepository).save(any(LabOrder.class));
        verify(rabbitTemplate).convertAndSend(anyString(), anyString(), any(Object.class));
    }

    @Test
    public void testCollectSampleSuccess() {
        // Arrange
        LabOrder order = LabOrder.builder()
                .id(100L)
                .orderCode("LAB-2026-00001")
                .encounterId(1L)
                .patientId(10L)
                .doctorId(5L)
                .testCode("GLUCOSE")
                .status(LabOrderStatus.ORDERED)
                .build();

        LabSampleRequest request = LabSampleRequest.builder()
                .sampleType("Huyết thanh")
                .containerType("Ống vàng")
                .quantity("2 ml")
                .build();

        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));
        when(sampleRepository.findByLabOrderId(100L)).thenReturn(Optional.empty());
        when(orderRepository.save(any(LabOrder.class))).thenReturn(order);

        // Act
        var res = orderService.collectSample(100L, request, 20L);

        // Assert
        assertNotNull(res);
        assertEquals("COLLECTED", res.getStatus());
        verify(sampleRepository).save(any(LabSample.class));
    }

    @Test
    public void testSubmitResultCompleted() {
        // Arrange
        LabOrder order = LabOrder.builder()
                .id(100L)
                .orderCode("LAB-2026-00001")
                .encounterId(1L)
                .patientId(10L)
                .doctorId(5L)
                .testCode("GLUCOSE")
                .status(LabOrderStatus.IN_PROGRESS)
                .build();

        LabTestCatalog test = LabTestCatalog.builder()
                .testCode("GLUCOSE")
                .testName("Glucose Test")
                .unit("mg/dL")
                .referenceRange("70-100")
                .price(BigDecimal.valueOf(60000.00))
                .build();

        LabResultRequest request = LabResultRequest.builder()
                .resultValue("120")
                .interpretedText("Đường huyết cao nhẹ")
                .build();

        LabResultValidationService.ValidationResult validationResult = new LabResultValidationService.ValidationResult();
        validationResult.isAbnormal = true;
        validationResult.flag = "HIGH";

        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));
        when(catalogRepository.findByTestCode("GLUCOSE")).thenReturn(Optional.of(test));
        when(validationService.validateResult(anyString(), anyString(), anyString())).thenReturn(validationResult);
        when(orderRepository.save(any(LabOrder.class))).thenReturn(order);

        // Act
        var res = orderService.submitResult(100L, request, 20L);

        // Assert
        assertNotNull(res);
        assertEquals("COMPLETED", res.getStatus());
        verify(resultRepository).save(any(LabResult.class));
        verify(rabbitTemplate).convertAndSend(anyString(), anyString(), any(Object.class));
    }
}
