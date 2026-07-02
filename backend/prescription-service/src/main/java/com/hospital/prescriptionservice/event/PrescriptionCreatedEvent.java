package com.hospital.prescriptionservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionCreatedEvent {
    private Long prescriptionId;
    private String prescriptionNo;
    private Long patientId;
    private Long doctorId;
    private Long encounterId;
    private List<PrescriptionItemEvent> items;
    private BigDecimal totalAmount;
    private String notes;
}
