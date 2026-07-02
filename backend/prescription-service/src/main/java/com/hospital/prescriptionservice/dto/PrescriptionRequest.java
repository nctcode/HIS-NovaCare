package com.hospital.prescriptionservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class PrescriptionRequest {

    @NotNull(message = "encounterId không được để trống")
    private Long encounterId;

    @NotNull(message = "patientId không được để trống")
    private Long patientId;

    @NotNull(message = "doctorId không được để trống")
    private Long doctorId;

    private String notes;

    @NotEmpty(message = "Đơn thuốc phải có ít nhất một thuốc")
    @Valid
    private List<PrescriptionItemRequest> items;
}
