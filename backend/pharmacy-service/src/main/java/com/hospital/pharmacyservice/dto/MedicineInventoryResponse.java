package com.hospital.pharmacyservice.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicineInventoryResponse {
    private Long medicineId;
    private String code;
    private String name;
    private String unit;
    private BigDecimal price;
    private BigDecimal costPrice;
    private Integer totalRemainingQuantity;
    private boolean active;
}
