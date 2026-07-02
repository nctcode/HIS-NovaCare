package com.hospital.identityservice.dto;

import com.hospital.identityservice.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDate;
import java.util.Set;

/**
 * DTO để Admin tạo tài khoản nhân viên y tế.
 * Dùng tại: POST /api/v1/admin/staff/create
 */
@Data
public class StaffCreateRequest {

    @NotBlank(message = "Username không được để trống")
    @Size(min = 3, max = 50, message = "Username phải từ 3-50 ký tự")
    private String username;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không hợp lệ")
    private String email;

    /** Mật khẩu mặc định — nhân viên sẽ đổi lần đầu đăng nhập */
    @NotBlank(message = "Mật khẩu không được để trống")
    @Size(min = 8, message = "Mật khẩu phải từ 8 ký tự")
    private String password;

    @NotNull(message = "Vai trò không được để trống")
    private Set<Role> roles;

    // Thông tin hồ sơ chuyên môn (StaffProfile)
    @NotBlank(message = "Họ tên không được để trống")
    private String fullName;

    private String practitionerLicense;
    private String department;
    private String roomId;
    private String phone;
    private LocalDate dateOfBirth;
    private LocalDate startDate;
}
