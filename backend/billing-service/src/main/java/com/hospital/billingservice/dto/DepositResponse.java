package com.hospital.billingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepositResponse {
    private Long id;
    private Long patientId;
    private String patientName;
    private Long encounterId;
    private BigDecimal depositAmount;
    private LocalDateTime depositDate;
    private BigDecimal usedAmount;
    private BigDecimal refundedAmount;
    private String status;
    private String statusDescription;
    private String createdBy;
}
