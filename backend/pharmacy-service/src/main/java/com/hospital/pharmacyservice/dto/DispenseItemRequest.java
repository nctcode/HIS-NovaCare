package com.hospital.pharmacyservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DispenseItemRequest {

    @NotNull(message = "prescriptionItemId không được để trống")
    private Long prescriptionItemId;

    @NotNull(message = "batchId không được để trống")
    private Long batchId;

    @NotNull(message = "quantityDispensed không được để trống")
    @Positive(message = "Số lượng cấp phát phải lớn hơn 0")
    private Integer quantityDispensed;
}
