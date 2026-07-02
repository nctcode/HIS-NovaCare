package com.hospital.pharmacyservice.service;

import com.hospital.pharmacyservice.client.IdentityServiceClient;
import com.hospital.pharmacyservice.client.PrescriptionServiceClient;
import com.hospital.pharmacyservice.domain.DispenseRecord;
import com.hospital.pharmacyservice.domain.InventoryBatch;
import com.hospital.pharmacyservice.domain.Medicine;
import com.hospital.pharmacyservice.dto.*;
import com.hospital.pharmacyservice.exception.InsufficientStockException;
import com.hospital.pharmacyservice.exception.InvalidDispenseStatusException;
import com.hospital.pharmacyservice.repository.DispenseRecordRepository;
import com.hospital.pharmacyservice.repository.InventoryBatchRepository;
import com.hospital.pharmacyservice.repository.InventoryTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DispenseServiceTest {

    @Mock
    private DispenseRecordRepository dispenseRecordRepository;
    @Mock
    private InventoryBatchRepository batchRepository;
    @Mock
    private InventoryTransactionRepository transactionRepository;
    @Mock
    private PrescriptionServiceClient prescriptionClient;
    @Mock
    private IdentityServiceClient identityClient;
    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private DispenseService service;

    private DispenseRequest request;
    private PrescriptionResponse prescriptionResponse;
    private StaffSummaryDto pharmacistDto;
    private InventoryBatch batch;

    @BeforeEach
    void setUp() {
        DispenseItemRequest itemReq = DispenseItemRequest.builder()
                .prescriptionItemId(5L)
                .batchId(10L)
                .quantityDispensed(10)
                .build();

        request = DispenseRequest.builder()
                .prescriptionId(100L)
                .pharmacistId(2L)
                .notes("Dispensed notes")
                .items(Collections.singletonList(itemReq))
                .build();

        prescriptionResponse = PrescriptionResponse.builder()
                .id(100L)
                .prescriptionNo("RX-2026-00001")
                .patientId(50L)
                .patientName("Patient A")
                .doctorId(1L)
                .doctorName("Doctor B")
                .status("PENDING")
                .build();

        pharmacistDto = StaffSummaryDto.builder()
                .id(2L)
                .fullName("Pharmacist C")
                .username("pharmacy")
                .build();

        Medicine medicine = Medicine.builder()
                .id(1L)
                .medicineCode("MED-01")
                .medicineName("Paracetamol")
                .unit("Viên")
                .unitPrice(BigDecimal.valueOf(1500.00))
                .active(true)
                .build();

        batch = InventoryBatch.builder()
                .id(10L)
                .medicine(medicine)
                .batchNo("BATCH-001")
                .quantity(100)
                .remainingQuantity(100)
                .expiryDate(LocalDate.now().plusYears(1))
                .active(true)
                .build();
    }

    @Test
    void dispensePrescription_Success() {
        when(prescriptionClient.getById(100L)).thenReturn(prescriptionResponse);
        when(identityClient.getStaffSummary(2L)).thenReturn(pharmacistDto);
        when(batchRepository.findById(10L)).thenReturn(Optional.of(batch));

        DispenseRecord savedRecord = DispenseRecord.builder()
                .id(500L)
                .prescriptionId(100L)
                .pharmacistId(2L)
                .build();

        when(dispenseRecordRepository.save(any(DispenseRecord.class))).thenReturn(savedRecord);

        DispenseResponse response = service.dispensePrescription(request);

        assertNotNull(response);
        assertEquals("RX-2026-00001", response.getPrescriptionNo());
        assertEquals("Patient A", response.getPatientName());
        assertEquals("Pharmacist C", response.getPharmacistName());
        assertEquals(90, batch.getRemainingQuantity()); // Stock deducted

        verify(prescriptionClient, times(1)).updateStatus(100L, "DISPENSED");
        verify(rabbitTemplate, times(1)).convertAndSend(anyString(), anyString(), any(Object.class));
    }

    @Test
    void dispensePrescription_NotPending_ThrowsException() {
        prescriptionResponse.setStatus("DISPENSED");
        when(prescriptionClient.getById(100L)).thenReturn(prescriptionResponse);

        assertThrows(InvalidDispenseStatusException.class, () -> service.dispensePrescription(request));
    }

    @Test
    void dispensePrescription_InsufficientStock_ThrowsException() {
        batch.setRemainingQuantity(5); // Less than 10 requested
        when(prescriptionClient.getById(100L)).thenReturn(prescriptionResponse);
        when(identityClient.getStaffSummary(2L)).thenReturn(pharmacistDto);
        when(batchRepository.findById(10L)).thenReturn(Optional.of(batch));

        assertThrows(InsufficientStockException.class, () -> service.dispensePrescription(request));
    }
}
