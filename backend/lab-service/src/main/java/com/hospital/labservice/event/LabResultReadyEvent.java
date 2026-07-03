package com.hospital.labservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabResultReadyEvent implements Serializable {
    private Long labOrderId;
    private String orderCode;
    private Long encounterId;
    private Long patientId;
    private String testCode;
    private String testName;
    private String resultValue;
    private String unit;
    private String referenceRange;
    private Boolean isAbnormal;
    private String abnormalFlag;
    private BigDecimal price; // For Billing Service
    private LocalDateTime completedAt;
}
