package com.hospital.appointmentservice.dto;

import lombok.Data;

/**
 * Summary DTO for patient data fetched from Patient Service via Feign.
 */
@Data
public class PatientSummaryDto {
    private Long id;
    private String patientCode;
    private String fullName;
    private String phone;
    private String email;
    private String dateOfBirth;
    private String gender;
}
