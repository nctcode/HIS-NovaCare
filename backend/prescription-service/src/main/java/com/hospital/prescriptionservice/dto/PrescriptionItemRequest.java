package com.hospital.prescriptionservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PrescriptionItemRequest {

    @NotNull(message = "medicineId không được để trống")
    private Long medicineId;

    @NotBlank(message = "Liều lượng không được để trống")
    private String dosage;

    @NotBlank(message = "Tần suất không được để trống")
    private String frequency;

    @NotNull(message = "Số ngày sử dụng không được để trống")
    @Min(value = 1, message = "Số ngày sử dụng phải lớn hơn hoặc bằng 1")
    private Integer durationDays;

    @NotNull(message = "Số lượng không được để trống")
    @Min(value = 1, message = "Số lượng phải lớn hơn hoặc bằng 1")
    private Integer quantity;

    private String instructions;

    private Boolean isSubstituteAllowed = false;
}
