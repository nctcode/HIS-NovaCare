package com.hospital.identityservice.dto;

import com.hospital.identityservice.domain.Role;
import java.util.Set;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String username,
        String email,
        Set<Role> roles,
        boolean enabled,
        Long profileId,
        java.time.Instant createdAt
) {
}
