package com.hospital.emrservice.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class DiagnosisResponse {
    private Long id;
    private Long encounterId;
    private String icd10Code;
    private String diagnosisName;
    private Boolean isPrimary;
    private String notes;
    private LocalDateTime createdAt;
    private String createdBy;
}
