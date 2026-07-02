package com.hospital.identityservice.service;

import com.hospital.identityservice.domain.StaffProfile;
import com.hospital.identityservice.domain.UserAccount;
import com.hospital.identityservice.dto.StaffResponse;
import com.hospital.identityservice.repository.StaffProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffService {

    private final StaffProfileRepository staffProfileRepository;

    @Transactional(readOnly = true)
    public StaffResponse getStaffById(Long id) {
        StaffProfile profile = staffProfileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hồ sơ nhân viên với ID: " + id));
        return mapToResponse(profile);
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> getAllDoctors() {
        return staffProfileRepository.findAllDoctors().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private StaffResponse mapToResponse(StaffProfile profile) {
        UserAccount account = profile.getUserAccount();
        return StaffResponse.builder()
                .accountId(account.getId())
                .username(account.getUsername())
                .email(account.getEmail())
                .roles(account.getRoles())
                .enabled(account.isEnabled())
                .createdAt(account.getCreatedAt())
                .profileId(profile.getId())
                .fullName(profile.getFullName())
                .practitionerLicense(profile.getPractitionerLicense())
                .department(profile.getDepartment())
                .roomId(profile.getRoomId())
                .startDate(profile.getStartDate())
                .build();
    }
}
