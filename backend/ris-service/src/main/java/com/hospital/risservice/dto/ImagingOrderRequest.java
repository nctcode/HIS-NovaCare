package com.hospital.risservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ImagingOrderRequest {
    @NotNull(message = "Encounter ID is required")
    private Long encounterId;

    @NotNull(message = "Patient ID is required")
    private Long patientId;

    @NotNull(message = "Doctor ID is required")
    private Long doctorId;

    @NotBlank(message = "Modality Code is required")
    private String modalityCode;

    private String bodyPart;
    private String clinicalIndication;
    private String priority; // ROUTINE, URGENT, STAT
    private String notes;
}
