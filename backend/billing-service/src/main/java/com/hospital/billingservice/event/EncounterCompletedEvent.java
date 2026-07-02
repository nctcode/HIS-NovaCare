package com.hospital.billingservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EncounterCompletedEvent implements Serializable {
    private Long encounterId;
    private String encounterNumber;
    private Long patientId;
    private Long doctorId;
    private Long appointmentId;
    private LocalDateTime completedAt;
}
