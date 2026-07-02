package com.hospital.billingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceResponse {
    private Long id;
    private String invoiceNo;
    private Long patientId;
    private String patientName;
    private String patientPhone;
    private Long encounterId;
    private String encounterNo;
    private BigDecimal totalAmount;
    private BigDecimal insuranceAmount;
    private BigDecimal patientPayable;
    private BigDecimal discountAmount;
    private BigDecimal paidAmount;
    private String status;
    private String statusDescription;
    private LocalDateTime issuedDate;
    private LocalDate dueDate;
    private String notes;
    private List<InvoiceItemResponse> items;
    private List<PaymentResponse> payments;
}
