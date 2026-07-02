package com.hospital.emrservice.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AppointmentSummaryDto {
    private Long id;
    private String appointmentCode;
    private Long patientId;
    private Long doctorId;
    private Long scheduleId;
    private LocalDate appointmentDate;
    private LocalTime slotTime;
    private String reason;
    private String status;
}
