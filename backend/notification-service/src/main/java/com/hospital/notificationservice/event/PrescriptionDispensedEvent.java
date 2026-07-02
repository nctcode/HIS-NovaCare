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
public class PrescriptionDispensedEvent implements Serializable {
    private Long prescriptionId;
    private Long dispenseRecordId;
    private Long patientId;
    private Long pharmacistId;
    private BigDecimal totalAmount;
    private String notes;
    private LocalDateTime dispensedAt;
}
