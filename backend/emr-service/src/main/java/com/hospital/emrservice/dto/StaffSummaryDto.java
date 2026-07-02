package com.hospital.emrservice.dto;

import lombok.Data;

@Data
public class StaffSummaryDto {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String specialty;
    private String role;
}
