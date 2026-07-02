package com.hospital.notificationservice.event;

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
public class InvoiceCreatedEvent implements Serializable {
    private Long invoiceId;
    private String invoiceNo;
    private Long patientId;
    private Long encounterId;
    private BigDecimal totalAmount;
    private BigDecimal patientPayable;
    private LocalDateTime issuedDate;
}
