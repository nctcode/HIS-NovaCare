package com.hospital.billingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionItemDto {
    private Long id;
    private Long medicineId;
    private String medicineCode;
    private String medicineName;
    private String unit;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal amount;
}
