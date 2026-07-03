package com.hospital.risservice.dto;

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
    private String status;
    private LocalDateTime encounterDate;
}
