package com.hospital.patientservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class PatientRequest {
    @NotBlank
    private String fullName;
    
    @NotNull
    private LocalDate dateOfBirth;
    
    private String gender;
    
    @NotBlank
    private String phone;
    
    private String email;
    private String address;
    
    @NotBlank
    private String cccd;
    
    private String bhyt;
    private String bloodType;
    private String emergencyContact;
}
