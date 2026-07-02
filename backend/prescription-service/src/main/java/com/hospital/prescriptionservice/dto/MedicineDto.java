package com.hospital.prescriptionservice.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class MedicineDto {
    private Long id;
    private String code;
    private String name;
    private String unit;
    private BigDecimal price;
    private boolean active;
}
