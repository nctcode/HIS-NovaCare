package com.hospital.emrservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EncounterStartedEvent implements Serializable {
    private Long encounterId;
    private String encounterNumber;
    private Long patientId;
    private Long doctorId;
    private Long appointmentId;
    private LocalDateTime encounterDate;
}
