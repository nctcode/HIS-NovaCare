package com.hospital.identityservice.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Email hoặc username không được để trống")
        String loginId,

        @NotBlank(message = "Mật khẩu không được để trống")
        String password
) {
}
