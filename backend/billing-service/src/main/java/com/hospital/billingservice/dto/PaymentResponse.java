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
public class PaymentResponse {
    private Long id;
    private Long invoiceId;
    private String paymentMethod;
    private String paymentMethodDescription;
    private BigDecimal amount;
    private String referenceNo;
    private LocalDateTime paidAt;
    private String performedBy;
    private String notes;
}
