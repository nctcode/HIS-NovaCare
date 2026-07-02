package com.hospital.prescriptionservice.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EncounterResponseDto {
    private Long id;
    private String encounterNumber;
    private Long patientId;
    private Long doctorId;
    private String status; // e.g. "IN_PROGRESS", "COMPLETED", "CANCELLED"
    private LocalDateTime encounterDate;
}
