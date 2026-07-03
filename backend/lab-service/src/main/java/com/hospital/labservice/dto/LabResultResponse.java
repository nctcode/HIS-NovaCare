package com.hospital.labservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabResultResponse {
    private Long id;
    private Long labOrderId;
    private String testCode;
    private String testName;
    private String resultValue;
    private String unit;
    private String referenceRange;
    private Boolean isAbnormal;
    private String abnormalFlag;
    private String interpretedText;
    private Long validatedBy;
    private LocalDateTime validatedAt;
}
