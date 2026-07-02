package com.hospital.prescriptionservice.dto;

import lombok.Data;

@Data
public class PatientSummaryDto {
    private Long id;
    private String fullName;
    private String phone;
    private String gender;
}
