package com.hospital.billingservice.service;

import com.hospital.billingservice.client.EncounterServiceClient;
import com.hospital.billingservice.client.MasterDataClient;
import com.hospital.billingservice.client.PatientServiceClient;
import com.hospital.billingservice.domain.Invoice;
import com.hospital.billingservice.domain.InvoiceStatus;
import com.hospital.billingservice.domain.Payment;
import com.hospital.billingservice.domain.PaymentMethod;
import com.hospital.billingservice.dto.*;
import com.hospital.billingservice.repository.InvoiceItemRepository;
import com.hospital.billingservice.repository.InvoiceRepository;
import com.hospital.billingservice.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InvoiceServiceTest {

    @Mock
    private InvoiceRepository invoiceRepository;
    @Mock
    private InvoiceItemRepository invoiceItemRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private PatientServiceClient patientServiceClient;
    @Mock
    private MasterDataClient masterDataClient;
    @Mock
    private EncounterServiceClient encounterServiceClient;
    @Mock
    private InsuranceIntegrationService insuranceService;
    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private InvoiceService invoiceService;

    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(invoiceService, "invoicePrefix", "INV");
        ReflectionTestUtils.setField(invoiceService, "overdueDays", 30);
    }

    @Test
    public void testCreateInvoiceForEncounter() {
        // Arrange
        EncounterResponseDto encounterDto = EncounterResponseDto.builder()
                .id(1L)
                .encounterNumber("EMR-2026-00001")
                .patientId(1L)
                .doctorId(2L)
                .encounterDate(LocalDateTime.now())
                .status("COMPLETED")
                .build();

        PatientDto patientDto = PatientDto.builder()
                .id(1L)
                .fullName("Nguyen Van A")
                .phone("0987654321")
                .build();

        ServiceCatalogDto serviceCatalogDto = ServiceCatalogDto.builder()
                .serviceCode("DV-001")
                .serviceName("Khám lâm sàng")
                .price(BigDecimal.valueOf(150000.00))
                .active(true)
                .build();

        InsuranceCalculationResponse insuranceResponse = InsuranceCalculationResponse.builder()
                .totalAmount(BigDecimal.valueOf(150000.00))
                .insuranceCoverage(BigDecimal.ZERO)
                .patientPayable(BigDecimal.valueOf(150000.00))
                .copayPercent(0)
                .build();

        when(invoiceRepository.findByEncounterId(1L)).thenReturn(Optional.empty());
        when(encounterServiceClient.getEncounterById(1L)).thenReturn(encounterDto);
        when(masterDataClient.getServiceByCode("DV-001")).thenReturn(serviceCatalogDto);
        when(patientServiceClient.getPatientById(1L)).thenReturn(patientDto);
        when(insuranceService.calculateInsurance(any(), anyLong(), any())).thenReturn(insuranceResponse);
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        InvoiceResponse response = invoiceService.createInvoiceForEncounter(1L);

        // Assert
        assertNotNull(response);
        assertEquals(InvoiceStatus.PENDING.name(), response.getStatus());
        assertEquals(BigDecimal.valueOf(150000.00), response.getTotalAmount());
        assertEquals(BigDecimal.valueOf(150000.00), response.getPatientPayable());
        verify(invoiceRepository, times(2)).save(any(Invoice.class));
    }

    @Test
    public void testProcessPaymentFull() {
        // Arrange
        Invoice invoice = Invoice.builder()
                .id(1L)
                .invoiceNo("INV-2026-00001")
                .patientId(1L)
                .totalAmount(BigDecimal.valueOf(150000.00))
                .patientPayable(BigDecimal.valueOf(150000.00))
                .paidAmount(BigDecimal.ZERO)
                .status(InvoiceStatus.PENDING)
                .items(new ArrayList<>())
                .payments(new ArrayList<>())
                .build();

        PaymentRequest paymentRequest = PaymentRequest.builder()
                .invoiceId(1L)
                .paymentMethod(PaymentMethod.CASH)
                .amount(BigDecimal.valueOf(150000.00))
                .notes("Payment test")
                .build();

        when(invoiceRepository.findById(1L)).thenReturn(Optional.of(invoice));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment p = invocation.getArgument(0);
            p.setId(1L);
            return p;
        });
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PaymentResponse response = invoiceService.processPayment(paymentRequest);

        // Assert
        assertNotNull(response);
        assertEquals(BigDecimal.valueOf(150000.00), response.getAmount());
        assertEquals(InvoiceStatus.PAID, invoice.getStatus());
        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(invoiceRepository, times(1)).save(any(Invoice.class));
    }

    @Test
    public void testProcessPaymentPartial() {
        // Arrange
        Invoice invoice = Invoice.builder()
                .id(1L)
                .invoiceNo("INV-2026-00001")
                .patientId(1L)
                .totalAmount(BigDecimal.valueOf(150000.00))
                .patientPayable(BigDecimal.valueOf(150000.00))
                .paidAmount(BigDecimal.ZERO)
                .status(InvoiceStatus.PENDING)
                .items(new ArrayList<>())
                .payments(new ArrayList<>())
                .build();

        PaymentRequest paymentRequest = PaymentRequest.builder()
                .invoiceId(1L)
                .paymentMethod(PaymentMethod.CASH)
                .amount(BigDecimal.valueOf(100000.00))
                .notes("Partial payment test")
                .build();

        when(invoiceRepository.findById(1L)).thenReturn(Optional.of(invoice));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment p = invocation.getArgument(0);
            p.setId(1L);
            return p;
        });
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PaymentResponse response = invoiceService.processPayment(paymentRequest);

        // Assert
        assertNotNull(response);
        assertEquals(BigDecimal.valueOf(100000.00), response.getAmount());
        assertEquals(InvoiceStatus.PARTIAL, invoice.getStatus());
    }
}
