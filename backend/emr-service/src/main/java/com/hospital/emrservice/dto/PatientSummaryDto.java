package com.hospital.emrservice.dto;

import lombok.Data;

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
