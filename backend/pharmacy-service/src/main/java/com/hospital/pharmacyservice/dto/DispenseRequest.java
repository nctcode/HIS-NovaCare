package com.hospital.pharmacyservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DispenseRequest {

    @NotNull(message = "prescriptionId không được để trống")
    private Long prescriptionId;

    @NotNull(message = "pharmacistId không được để trống")
    private Long pharmacistId;

    private String notes;

    @NotEmpty(message = "Danh sách cấp phát không được trống")
    @Valid
    private List<DispenseItemRequest> items;
}
