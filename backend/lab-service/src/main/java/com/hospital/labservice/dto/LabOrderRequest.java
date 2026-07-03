package com.hospital.labservice.dto;

import com.hospital.labservice.domain.LabPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabOrderRequest {

    @NotNull(message = "Encounter ID is required")
    private Long encounterId;

    @NotBlank(message = "Test code is required")
    private String testCode;

    @Builder.Default
    private LabPriority priority = LabPriority.ROUTINE;

    private String notes;
}
