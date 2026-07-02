package com.hospital.masterdataservice.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "departments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Department extends BaseEntity {

    @NotBlank(message = "Mã khoa/phòng ban không được để trống")
    @Size(max = 50, message = "Mã khoa/phòng ban không quá 50 ký tự")
    @Column(unique = true, nullable = false, length = 50)
    private String code;

    @NotBlank(message = "Tên khoa/phòng ban không được để trống")
    @Size(max = 255, message = "Tên khoa/phòng ban không quá 255 ký tự")
    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Builder.Default
    @Column(nullable = false)
    private Boolean active = true;
}
