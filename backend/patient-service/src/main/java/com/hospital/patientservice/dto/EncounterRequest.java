package com.hospital.patientservice.dto;

import lombok.Data;

@Data
public class EncounterRequest {
    private Long doctorId;
    private String reasonForVisit;
    private String bloodPressure;
    private Integer heartRate;
    private Double temperature;
    private Double weight;
    private String diagnosis;
    private String icd10Code;
    private String notes;
}
