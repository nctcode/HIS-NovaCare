package com.hospital.pharmacyservice.service;

import com.hospital.pharmacyservice.client.MasterDataClient;
import com.hospital.pharmacyservice.domain.InventoryBatch;
import com.hospital.pharmacyservice.domain.Medicine;
import com.hospital.pharmacyservice.dto.BatchReceivingRequest;
import com.hospital.pharmacyservice.dto.InventoryBatchResponse;
import com.hospital.pharmacyservice.dto.MedicineDto;
import com.hospital.pharmacyservice.dto.MedicineInventoryResponse;
import com.hospital.pharmacyservice.exception.BatchExpiredException;
import com.hospital.pharmacyservice.repository.InventoryBatchRepository;
import com.hospital.pharmacyservice.repository.InventoryTransactionRepository;
import com.hospital.pharmacyservice.repository.MedicineRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryBatchServiceTest {

    @Mock
    private InventoryBatchRepository batchRepository;
    @Mock
    private MedicineRepository medicineRepository;
    @Mock
    private InventoryTransactionRepository transactionRepository;
    @Mock
    private MasterDataClient masterDataClient;

    @InjectMocks
    private InventoryBatchService service;

    private Medicine medicine;
    private InventoryBatch batch;
    private BatchReceivingRequest request;

    @BeforeEach
    void setUp() {
        medicine = Medicine.builder()
                .id(1L)
                .medicineCode("MED-00001")
                .medicineName("Paracetamol 500mg")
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
                .unitCost(BigDecimal.valueOf(800.00))
                .expiryDate(LocalDate.now().plusYears(1))
                .receivedDate(LocalDate.now())
                .active(true)
                .build();

        request = BatchReceivingRequest.builder()
                .medicineId(1L)
                .batchNo("BATCH-001")
                .quantity(100)
                .unitCost(BigDecimal.valueOf(800.00))
                .expiryDate(LocalDate.now().plusYears(1))
                .receivedDate(LocalDate.now())
                .build();
    }

    @Test
    void receiveBatch_Success_LocalMedicine() {
        when(medicineRepository.findById(1L)).thenReturn(Optional.of(medicine));
        when(batchRepository.save(any(InventoryBatch.class))).thenReturn(batch);

        InventoryBatchResponse response = service.receiveBatch(request);

        assertNotNull(response);
        assertEquals("BATCH-001", response.getBatchNo());
        assertEquals(100, response.getRemainingQuantity());
        verify(transactionRepository, times(1)).save(any());
    }

    @Test
    void receiveBatch_Success_SyncFromMasterData() {
        when(medicineRepository.findById(1L)).thenReturn(Optional.empty());
        
        MedicineDto dto = MedicineDto.builder()
                .id(1L)
                .code("MED-00001")
                .name("Paracetamol 500mg")
                .unit("Viên")
                .price(BigDecimal.valueOf(1500.00))
                .active(true)
                .build();

        when(masterDataClient.getMedicineById(1L)).thenReturn(dto);
        when(medicineRepository.save(any(Medicine.class))).thenReturn(medicine);
        when(batchRepository.save(any(InventoryBatch.class))).thenReturn(batch);

        InventoryBatchResponse response = service.receiveBatch(request);

        assertNotNull(response);
        assertEquals("BATCH-001", response.getBatchNo());
        verify(medicineRepository, times(1)).save(any());
        verify(transactionRepository, times(1)).save(any());
    }

    @Test
    void receiveBatch_ExpiredBatch_ThrowsException() {
        request.setExpiryDate(LocalDate.now().minusDays(1));
        assertThrows(BatchExpiredException.class, () -> service.receiveBatch(request));
    }

    @Test
    void getBatchesByMedicine_Success() {
        when(batchRepository.findByMedicineIdAndActiveTrueAndRemainingQuantityGreaterThanAndExpiryDateGreaterThanEqualOrderByExpiryDateAsc(
                eq(1L), eq(0), any(LocalDate.class)))
                .thenReturn(Collections.singletonList(batch));

        List<InventoryBatchResponse> list = service.getBatchesByMedicine(1L);

        assertEquals(1, list.size());
        assertEquals("BATCH-001", list.get(0).getBatchNo());
    }

    @Test
    void getLowStockMedicines_Success() {
        when(medicineRepository.findAll()).thenReturn(Collections.singletonList(medicine));
        when(batchRepository.getMedicineStocks(any(LocalDate.class)))
                .thenReturn(Collections.singletonList(new Object[]{1L, 10L}));

        List<MedicineInventoryResponse> list = service.getLowStockMedicines(50);

        assertEquals(1, list.size());
        assertEquals("Paracetamol 500mg", list.get(0).getName());
        assertEquals(10, list.get(0).getTotalRemainingQuantity());
    }
}
