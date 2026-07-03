package com.hospital.risservice.service;

import com.hospital.risservice.client.*;
import com.hospital.risservice.domain.*;
import com.hospital.risservice.dto.*;
import com.hospital.risservice.repository.ImagingModalityRepository;
import com.hospital.risservice.repository.ImagingOrderRepository;
import com.hospital.risservice.repository.ImagingStudyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ImagingOrderServiceTest {

    @Mock
    private ImagingOrderRepository orderRepository;

    @Mock
    private ImagingModalityRepository modalityRepository;

    @Mock
    private ImagingStudyRepository studyRepository;

    @Mock
    private EncounterServiceClient encounterServiceClient;

    @Mock
    private PatientServiceClient patientServiceClient;

    @Mock
    private IdentityServiceClient identityServiceClient;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private ImagingOrderService orderService;

    @Test
    public void testCreateImagingOrderSuccess() {
        // Arrange
        ImagingOrderRequest request = new ImagingOrderRequest();
        request.setEncounterId(1L);
        request.setPatientId(10L);
        request.setModalityCode("MRI");
        request.setPriority("ROUTINE");

        EncounterDto encounter = EncounterDto.builder()
                .id(1L)
                .patientId(10L)
                .doctorId(5L)
                .status("IN_PROGRESS")
                .build();

        ImagingModality modality = ImagingModality.builder()
                .modalityCode("MRI")
                .modalityName("MRI Scan")
                .price(BigDecimal.valueOf(1500000.00))
                .active(true)
                .build();

        when(encounterServiceClient.getEncounterById(1L)).thenReturn(encounter);
        when(modalityRepository.findByModalityCode("MRI")).thenReturn(Optional.of(modality));
        when(orderRepository.save(any(ImagingOrder.class))).thenAnswer(inv -> {
            ImagingOrder o = inv.getArgument(0);
            o.setId(100L);
            return o;
        });

        // Act
        var res = orderService.createImagingOrder(request, 5L);

        // Assert
        assertNotNull(res);
        assertEquals(100L, res.getId());
        assertEquals("ORDERED", res.getStatus());
        verify(orderRepository).save(any(ImagingOrder.class));
        verify(rabbitTemplate).convertAndSend(anyString(), anyString(), any(Object.class));
    }

    @Test
    public void testScheduleOrderSuccess() {
        // Arrange
        ImagingOrder order = ImagingOrder.builder()
                .id(100L)
                .orderCode("RIS-2026-00001")
                .modalityCode("MRI")
                .status(ImagingOrderStatus.ORDERED)
                .build();

        ImagingScheduleRequest request = new ImagingScheduleRequest();
        request.setScheduledAt(LocalDateTime.now().plusDays(1));
        request.setRoomId("Phòng MRI 1");

        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(ImagingOrder.class))).thenReturn(order);

        // Act
        var res = orderService.scheduleOrder(100L, request);

        // Assert
        assertNotNull(res);
        assertEquals("SCHEDULED", res.getStatus());
        verify(orderRepository).save(any(ImagingOrder.class));
    }
}
