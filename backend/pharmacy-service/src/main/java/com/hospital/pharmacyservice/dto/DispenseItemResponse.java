package com.hospital.pharmacyservice.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DispenseItemResponse {
    private Long id;
    private Long prescriptionItemId;
    private Long medicineId;
    private String medicineName;
    private String unit;
    private String batchNo;
    private Integer quantityDispensed;
    private BigDecimal unitPriceAtDispense;
    private BigDecimal amount;
}
