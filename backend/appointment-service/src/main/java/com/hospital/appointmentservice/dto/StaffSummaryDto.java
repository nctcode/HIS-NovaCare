package com.hospital.appointmentservice.dto;

import lombok.Data;

/**
 * Staff/Doctor summary DTO received from Identity Service via Feign.
 */
@Data
public class StaffSummaryDto {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String specialty;
    private String role;
}
