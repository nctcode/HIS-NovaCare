package com.hospital.pharmacyservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BatchReceivingRequest {

    @NotNull(message = "ID thuốc không được để trống")
    private Long medicineId;

    @NotBlank(message = "Số lô không được để trống")
    private String batchNo;

    @NotNull(message = "Số lượng nhập không được để trống")
    @Min(value = 1, message = "Số lượng nhập phải lớn hơn 0")
    private Integer quantity;

    @NotNull(message = "Giá nhập của lô không được để trống")
    private BigDecimal unitCost;

    private LocalDate manufactureDate;

    @NotNull(message = "Hạn sử dụng không được để trống")
    private LocalDate expiryDate;

    @NotNull(message = "Ngày nhận hàng không được để trống")
    private LocalDate receivedDate;

    private String supplier;
    private String invoiceNo;
}
