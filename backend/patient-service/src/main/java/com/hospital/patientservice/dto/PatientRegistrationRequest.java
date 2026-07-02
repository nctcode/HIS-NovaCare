package com.hospital.patientservice.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

/**
 * DTO cho API đăng ký bệnh nhân trực tiếp (có đầy đủ thông tin hành chính).
 * Sử dụng tại: POST /api/v1/patients/register
 */
@Data
public class PatientRegistrationRequest {

    @NotBlank(message = "Họ tên không được để trống")
    private String fullName;

    @NotNull(message = "Ngày sinh không được để trống")
    @Past(message = "Ngày sinh phải ở quá khứ")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Giới tính không được để trống")
    private String gender;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^(0[3-9][0-9]{8})$", message = "Số điện thoại không hợp lệ (VD: 0912345678)")
    private String phone;

    private String email;

    private String address;

    @NotBlank(message = "Số CCCD không được để trống")
    @Size(min = 12, max = 12, message = "Số CCCD phải đúng 12 chữ số")
    @Pattern(regexp = "\\d{12}", message = "CCCD chỉ gồm chữ số")
    private String cccd;

    private String bhyt;

    private String bloodType;

    /** Thông tin người thân liên hệ khẩn cấp: "Họ tên - SĐT - Quan hệ" */
    private String emergencyContact;
}
