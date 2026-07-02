package com.hospital.masterdataservice.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "icd10_codes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Icd10Code extends BaseEntity {

    @NotBlank(message = "Mã ICD-10 không được để trống")
    @Size(max = 20, message = "Mã ICD-10 không quá 20 ký tự")
    @Column(unique = true, nullable = false, length = 20)
    private String code;

    @NotBlank(message = "Mô tả bệnh không được để trống")
    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;
}
