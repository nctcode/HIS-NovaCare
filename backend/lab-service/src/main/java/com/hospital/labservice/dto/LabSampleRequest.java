package com.hospital.labservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabSampleRequest {

    @NotBlank(message = "Sample type is required")
    private String sampleType;

    @NotBlank(message = "Container type is required")
    private String containerType;

    private String quantity;

    private String storageLocation;

    private String notes;
}
