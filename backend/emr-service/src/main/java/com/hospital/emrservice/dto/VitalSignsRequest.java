package com.hospital.emrservice.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class VitalSignsRequest {
    private BigDecimal heightCm;
    private BigDecimal weightKg;
    private BigDecimal temperature;
    private Integer pulse;
    private Integer respiratoryRate;
    private Integer systolicBp;
    private Integer diastolicBp;
}
