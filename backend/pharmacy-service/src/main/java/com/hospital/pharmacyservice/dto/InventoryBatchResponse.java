package com.hospital.pharmacyservice.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryBatchResponse {
    private Long id;
    private Long medicineId;
    private String medicineName;
    private String batchNo;
    private Integer quantity;
    private Integer remainingQuantity;
    private BigDecimal unitCost;
    private LocalDate manufactureDate;
    private LocalDate expiryDate;
    private LocalDate receivedDate;
    private String supplier;
    private String invoiceNo;
    private boolean active;
}
