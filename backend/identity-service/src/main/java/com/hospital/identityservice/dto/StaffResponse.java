package com.hospital.identityservice.dto;

import com.hospital.identityservice.domain.Role;
import lombok.Builder;
import lombok.Data;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

/** Response trả về sau khi Admin tạo tài khoản nhân viên */
@Data
@Builder
public class StaffResponse {
    private UUID accountId;
    private String username;
    private String email;
    private Set<Role> roles;
    private boolean enabled;
    private Instant createdAt;

    // StaffProfile info
    private Long profileId;
    private String fullName;
    private String practitionerLicense;
    private String department;
    private String roomId;
    private LocalDate startDate;
}
