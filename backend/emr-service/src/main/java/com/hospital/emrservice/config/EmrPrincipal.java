package com.hospital.emrservice.config;

import lombok.Getter;

/**
 * Custom Principal to carry both username and profileId from JWT token.
 */
@Getter
public class EmrPrincipal {

    private final String username;
    private final Long profileId;

    public EmrPrincipal(String username, Long profileId) {
        this.username = username;
        this.profileId = profileId;
    }

    @Override
    public String toString() {
        return username;
    }
}
