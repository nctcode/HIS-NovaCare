package com.hospital.risservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ImagingReportRequest {
    @NotBlank(message = "Findings are required")
    private String findings;

    @NotBlank(message = "Impression is required")
    private String impression;

    private String recommendations;
    private Boolean isUrgent = false;
    private String reportContent; // Optional detailed description
}
