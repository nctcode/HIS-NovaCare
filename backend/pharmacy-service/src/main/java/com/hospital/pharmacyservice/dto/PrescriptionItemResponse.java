package com.hospital.pharmacyservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionItemResponse {
    private Long id;
    private Long medicineId;
    private String medicineCode;
    private String medicineName;
    private String unit;
    private BigDecimal unitPrice;
    private String dosage;
    private String frequency;
    private Integer durationDays;
    private Integer quantity;
    private String instructions;
    private Boolean isSubstituteAllowed;
    private BigDecimal amount;
}
