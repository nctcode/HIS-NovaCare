package com.hospital.appointmentservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hospital.appointmentservice.domain.AppointmentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
public class AppointmentResponse {
    private Long id;
    private String appointmentCode;

    // Patient info
    private Long patientId;
    private String patientName;
    private String patientPhone;
    private String patientEmail;

    // Doctor info
    private Long doctorId;
    private String doctorName;
    private String doctorEmail;
    private String specialty;

    // Schedule info
    private Long scheduleId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate appointmentDate;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime slotTime;

    private String reason;
    private AppointmentStatus status;
    private String statusDisplay;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    private String createdBy;
}
