package com.hospital.pharmacyservice.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "medicines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Medicine extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Mã thuốc không được để trống")
    @Column(name = "medicine_code", unique = true, nullable = false, length = 50)
    private String medicineCode;

    @NotBlank(message = "Tên thuốc không được để trống")
    @Column(name = "medicine_name", nullable = false, length = 255)
    private String medicineName;

    @Column(name = "generic_name", length = 255)
    private String genericName;

    @NotBlank(message = "Đơn vị tính không được để trống")
    @Column(nullable = false, length = 50)
    private String unit;

    @NotNull(message = "Đơn giá không được để trống")
    @Column(name = "unit_price", nullable = false, precision = 18, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "cost_price", precision = 18, scale = 2)
    private BigDecimal costPrice;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;
}
