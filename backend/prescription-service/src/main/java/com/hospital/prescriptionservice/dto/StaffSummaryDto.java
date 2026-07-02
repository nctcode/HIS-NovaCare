package com.hospital.prescriptionservice.dto;

import lombok.Data;

@Data
public class StaffSummaryDto {
    private Long id;
    private String fullName;
    private String username;
    private String role;
}
