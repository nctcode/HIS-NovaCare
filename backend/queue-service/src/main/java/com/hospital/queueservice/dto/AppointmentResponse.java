package com.hospital.queueservice.dto;

import lombok.Data;

@Data
public class AppointmentResponse {
    private Long id;
    private String appointmentCode;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private String appointmentDate;
    private String slotTime;
    private String reason;
    private String status;
}
