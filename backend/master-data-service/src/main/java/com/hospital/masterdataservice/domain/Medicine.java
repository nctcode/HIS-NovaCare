package com.hospital.masterdataservice.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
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

    @NotBlank(message = "Mã thuốc không được để trống")
    @Column(unique = true, nullable = false, length = 50)
    private String code;

    @NotBlank(message = "Tên thuốc không được để trống")
    @Column(nullable = false, length = 255)
    private String name;

    @NotBlank(message = "Đơn vị tính không được để trống")
    @Column(nullable = false, length = 50)
    private String unit;

    @NotNull(message = "Đơn giá không được để trống")
    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;
}
