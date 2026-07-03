package com.hospital.labservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EncounterDto {
    private Long id;
    private String encounterNumber;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private String status; // IN_PROGRESS, COMPLETED, CANCELLED
    private LocalDateTime encounterDate;
}
