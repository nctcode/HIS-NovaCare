package com.hospital.labservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabResultRequest {

    @NotBlank(message = "Result value is required")
    private String resultValue;

    private Boolean isAbnormal;

    private String abnormalFlag; // HIGH, LOW, CRITICAL

    private String interpretedText;
}
