package com.hospital.appointmentservice.config;

import lombok.Getter;

/**
 * Custom Principal to carry both username and profileId from JWT token.
 * Used by AuditorAwareImpl and business logic for ownership checks.
 */
@Getter
public class AppointmentPrincipal {

    private final String username;
    private final Long profileId;

    public AppointmentPrincipal(String username, Long profileId) {
        this.username = username;
        this.profileId = profileId;
    }

    @Override
    public String toString() {
        return username;
    }
}
