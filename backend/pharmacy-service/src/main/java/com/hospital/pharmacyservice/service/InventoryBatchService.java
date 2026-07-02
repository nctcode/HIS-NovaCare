package com.hospital.pharmacyservice.service;

import com.hospital.pharmacyservice.client.MasterDataClient;
import com.hospital.pharmacyservice.domain.*;
import com.hospital.pharmacyservice.dto.BatchReceivingRequest;
import com.hospital.pharmacyservice.dto.InventoryBatchResponse;
import com.hospital.pharmacyservice.dto.MedicineDto;
import com.hospital.pharmacyservice.dto.MedicineInventoryResponse;
import com.hospital.pharmacyservice.exception.BatchExpiredException;
import com.hospital.pharmacyservice.exception.PrescriptionNotFoundException;
import com.hospital.pharmacyservice.repository.InventoryBatchRepository;
import com.hospital.pharmacyservice.repository.InventoryTransactionRepository;
import com.hospital.pharmacyservice.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryBatchService {

    private final InventoryBatchRepository batchRepository;
    private final MedicineRepository medicineRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final MasterDataClient masterDataClient;

    @Transactional
    public InventoryBatchResponse receiveBatch(BatchReceivingRequest request) {
        log.info("Receiving batch No: {} for medicine ID: {}", request.getBatchNo(), request.getMedicineId());

        if (request.getExpiryDate().isBefore(LocalDate.now())) {
            throw new BatchExpiredException("Không thể nhập lô hàng đã hết hạn sử dụng");
        }

        // Get or Sync Medicine locally
        Medicine medicine = medicineRepository.findById(request.getMedicineId())
                .orElseGet(() -> {
                    log.info("Syncing medicine ID {} from master-data-service", request.getMedicineId());
                    MedicineDto dto;
                    try {
                        dto = masterDataClient.getMedicineById(request.getMedicineId());
                    } catch (Exception e) {
                        throw new PrescriptionNotFoundException("Không tìm thấy thông tin thuốc trên Master Data: " + e.getMessage());
                    }
                    if (dto == null) {
                        throw new PrescriptionNotFoundException("Thuốc không tồn tại trong hệ thống danh mục chung.");
                    }
                    Medicine entity = Medicine.builder()
                            .id(dto.getId())
                            .medicineCode(dto.getCode())
                            .medicineName(dto.getName())
                            .unit(dto.getUnit())
                            .unitPrice(dto.getPrice())
                            .active(dto.isActive())
                            .build();
                    return medicineRepository.save(entity);
                });

        InventoryBatch batch = InventoryBatch.builder()
                .medicine(medicine)
                .batchNo(request.getBatchNo())
                .quantity(request.getQuantity())
                .remainingQuantity(request.getQuantity())
                .unitCost(request.getUnitCost())
                .manufactureDate(request.getManufactureDate())
                .expiryDate(request.getExpiryDate())
                .receivedDate(request.getReceivedDate())
                .supplier(request.getSupplier())
                .invoiceNo(request.getInvoiceNo())
                .active(true)
                .build();

        InventoryBatch savedBatch = batchRepository.save(batch);

        // Record receiving transaction
        String currentUser = SecurityContextHolder.getContext().getAuthentication() != null ?
                SecurityContextHolder.getContext().getAuthentication().getName() : "system";

        InventoryTransaction transaction = InventoryTransaction.builder()
                .medicine(medicine)
                .batch(savedBatch)
                .transactionType(TransactionType.RECEIVED)
                .quantityChange(request.getQuantity())
                .referenceId(savedBatch.getId())
                .referenceType("BATCH")
                .performedBy(currentUser)
                .notes("Nhập kho lô hàng mới: " + request.getBatchNo())
                .build();

        transactionRepository.save(transaction);

        return mapToResponse(savedBatch);
    }

    @Transactional(readOnly = true)
    public List<InventoryBatchResponse> getBatchesByMedicine(Long medicineId) {
        LocalDate today = LocalDate.now();
        List<InventoryBatch> list = batchRepository
                .findByMedicineIdAndActiveTrueAndRemainingQuantityGreaterThanAndExpiryDateGreaterThanEqualOrderByExpiryDateAsc(
                        medicineId, 0, today);
        return list.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<InventoryBatchResponse> getExpiringBatches(int days) {
        LocalDate today = LocalDate.now();
        LocalDate limitDate = today.plusDays(days);
        List<InventoryBatch> list = batchRepository
                .findByExpiryDateBetweenAndRemainingQuantityGreaterThanAndActiveTrue(today, limitDate, 0);
        return list.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MedicineInventoryResponse> getLowStockMedicines(int threshold) {
        LocalDate today = LocalDate.now();
        List<Medicine> allMedicines = medicineRepository.findAll();
        List<Object[]> stocks = batchRepository.getMedicineStocks(today);

        Map<Long, Integer> stockMap = new HashMap<>();
        for (Object[] row : stocks) {
            stockMap.put((Long) row[0], ((Long) row[1]).intValue());
        }

        List<MedicineInventoryResponse> result = new ArrayList<>();
        for (Medicine m : allMedicines) {
            int qty = stockMap.getOrDefault(m.getId(), 0);
            if (qty < threshold) {
                result.add(MedicineInventoryResponse.builder()
                        .medicineId(m.getId())
                        .code(m.getMedicineCode())
                        .name(m.getMedicineName())
                        .unit(m.getUnit())
                        .price(m.getUnitPrice())
                        .costPrice(m.getCostPrice())
                        .totalRemainingQuantity(qty)
                        .active(m.isActive())
                        .build());
            }
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<MedicineInventoryResponse> getAllInventory() {
        LocalDate today = LocalDate.now();
        List<Medicine> allMedicines = medicineRepository.findAll();
        List<Object[]> stocks = batchRepository.getMedicineStocks(today);

        Map<Long, Integer> stockMap = new HashMap<>();
        for (Object[] row : stocks) {
            stockMap.put((Long) row[0], ((Long) row[1]).intValue());
        }

        return allMedicines.stream()
                .map(m -> MedicineInventoryResponse.builder()
                        .medicineId(m.getId())
                        .code(m.getMedicineCode())
                        .name(m.getMedicineName())
                        .unit(m.getUnit())
                        .price(m.getUnitPrice())
                        .costPrice(m.getCostPrice())
                        .totalRemainingQuantity(stockMap.getOrDefault(m.getId(), 0))
                        .active(m.isActive())
                        .build())
                .collect(Collectors.toList());
    }

    public InventoryBatchResponse mapToResponse(InventoryBatch batch) {
        return InventoryBatchResponse.builder()
                .id(batch.getId())
                .medicineId(batch.getMedicine().getId())
                .medicineName(batch.getMedicine().getMedicineName())
                .batchNo(batch.getBatchNo())
                .quantity(batch.getQuantity())
                .remainingQuantity(batch.getRemainingQuantity())
                .unitCost(batch.getUnitCost())
                .manufactureDate(batch.getManufactureDate())
                .expiryDate(batch.getExpiryDate())
                .receivedDate(batch.getReceivedDate())
                .supplier(batch.getSupplier())
                .invoiceNo(batch.getInvoiceNo())
                .active(batch.isActive())
                .build();
    }
}
