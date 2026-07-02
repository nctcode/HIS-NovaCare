package com.hospital.masterdataservice.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "specialties")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Specialty extends BaseEntity {

    @NotBlank(message = "Mã chuyên khoa không được để trống")
    @Size(max = 50, message = "Mã chuyên khoa không quá 50 ký tự")
    @Column(unique = true, nullable = false, length = 50)
    private String code;

    @NotBlank(message = "Tên chuyên khoa không được để trống")
    @Size(max = 255, message = "Tên chuyên khoa không quá 255 ký tự")
    @Column(nullable = false)
    private String name;
}
