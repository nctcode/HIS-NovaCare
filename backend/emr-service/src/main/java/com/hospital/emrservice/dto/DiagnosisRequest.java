package com.hospital.emrservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DiagnosisRequest {

    @NotBlank(message = "ICD-10 code is required")
    private String icd10Code;

    @NotBlank(message = "Diagnosis name is required")
    private String diagnosisName;

    private Boolean isPrimary = false;

    private String notes;
}
