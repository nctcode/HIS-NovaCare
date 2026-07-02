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
public class MedicineDto {
    private Long id;
    private String code;
    private String name;
    private String unit;
    private BigDecimal price;
    private boolean active;
}
