package com.hospital.queueservice.dto;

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
    private Boolean emergency; // Optional: Emergency indicator
    private Boolean pregnant;  // Optional: Pregnancy indicator
}
