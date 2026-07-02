package com.hospital.identityservice.controller;

import com.hospital.identityservice.dto.StaffCreateRequest;
import com.hospital.identityservice.dto.StaffResponse;
import com.hospital.identityservice.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller nội bộ dành riêng cho ADMIN để quản lý nhân sự.
 * Bảo vệ bằng @PreAuthorize — chỉ tài khoản có Role ADMIN mới được gọi.
 */
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    /**
     * Tạo tài khoản nhân viên y tế (Bác sĩ, Y tá, Lễ tân...).
     * Chỉ ADMIN mới được phép gọi API này.
     */
    @PostMapping("/staff/create")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public StaffResponse createStaff(@Valid @RequestBody StaffCreateRequest request) {
        return adminService.createStaff(request);
    }
}
