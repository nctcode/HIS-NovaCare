package com.hospital.prescriptionservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionStatusUpdatedEvent {
    private Long prescriptionId;
    private String prescriptionNo;
    private Long patientId;
    private String status;
}
