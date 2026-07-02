package com.hospital.emrservice.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class VitalSignsResponse {
    private Long id;
    private Long encounterId;
    private BigDecimal heightCm;
    private BigDecimal weightKg;
    private BigDecimal bmi;
    private BigDecimal temperature;
    private Integer pulse;
    private Integer respiratoryRate;
    private Integer systolicBp;
    private Integer diastolicBp;
    private LocalDateTime takenAt;
    private String createdBy;
}
