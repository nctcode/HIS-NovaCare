package com.hospital.identityservice.service;

import com.hospital.identityservice.domain.Role;
import com.hospital.identityservice.domain.StaffProfile;
import com.hospital.identityservice.domain.UserAccount;
import com.hospital.identityservice.dto.StaffCreateRequest;
import com.hospital.identityservice.dto.StaffResponse;
import com.hospital.identityservice.repository.StaffProfileRepository;
import com.hospital.identityservice.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * Service dành riêng cho ADMIN để quản lý tài khoản nhân viên y tế.
 * Bác sĩ/Y tá KHÔNG được tự ý đăng ký — phải do Admin tạo qua API này.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserAccountRepository userAccountRepository;
    private final StaffProfileRepository staffProfileRepository;
    private final PasswordEncoder passwordEncoder;

    /** Danh sách Role dành cho nhân viên (không cho phép tự đăng ký) */
    private static final Set<Role> STAFF_ROLES = Set.of(
            Role.DOCTOR, Role.NURSE, Role.RECEPTIONIST, Role.ADMIN
    );

    @Transactional
    public StaffResponse createStaff(StaffCreateRequest request) {
        log.info("[AdminService] Admin tạo tài khoản nhân viên: username={}, roles={}",
                request.getUsername(), request.getRoles());

        // Validate: chỉ tạo được các Role là nhân viên
        if (request.getRoles().contains(Role.PATIENT)) {
            throw new IllegalArgumentException("Không thể tạo tài khoản PATIENT qua API này. Dùng luồng đăng ký bệnh nhân.");
        }

        if (userAccountRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username '" + request.getUsername() + "' đã tồn tại");
        }
        if (userAccountRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email '" + request.getEmail() + "' đã được sử dụng");
        }

        if (request.getPractitionerLicense() != null
                && staffProfileRepository.existsByPractitionerLicense(request.getPractitionerLicense())) {
            throw new IllegalArgumentException("Số chứng chỉ hành nghề '" + request.getPractitionerLicense() + "' đã được đăng ký");
        }

        // Tạo UserAccount
        UserAccount account = new UserAccount();
        account.setUsername(request.getUsername());
        account.setEmail(request.getEmail());
        account.setPassword(passwordEncoder.encode(request.getPassword()));
        account.setRoles(request.getRoles());
        UserAccount savedAccount = userAccountRepository.save(account);

        // Tạo StaffProfile liên kết
        StaffProfile profile = StaffProfile.builder()
                .userAccount(savedAccount)
                .fullName(request.getFullName())
                .practitionerLicense(request.getPractitionerLicense())
                .department(request.getDepartment())
                .roomId(request.getRoomId())
                .phone(request.getPhone())
                .dateOfBirth(request.getDateOfBirth())
                .startDate(request.getStartDate())
                .build();
        StaffProfile savedProfile = staffProfileRepository.save(profile);

        // Cập nhật profileId trên UserAccount để API /auth/me có thể trả về
        savedAccount.setProfileId(savedProfile.getId());
        userAccountRepository.save(savedAccount);

        log.info("[AdminService] Tạo thành công: username={}, profileId={}", savedAccount.getUsername(), savedProfile.getId());

        return StaffResponse.builder()
                .accountId(savedAccount.getId())
                .username(savedAccount.getUsername())
                .email(savedAccount.getEmail())
                .roles(savedAccount.getRoles())
                .enabled(savedAccount.isEnabled())
                .createdAt(savedAccount.getCreatedAt())
                .profileId(savedProfile.getId())
                .fullName(savedProfile.getFullName())
                .practitionerLicense(savedProfile.getPractitionerLicense())
                .department(savedProfile.getDepartment())
                .roomId(savedProfile.getRoomId())
                .startDate(savedProfile.getStartDate())
                .build();
    }
}
