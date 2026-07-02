package com.hospital.prescriptionservice.config;

import lombok.Getter;

@Getter
public class PrescriptionPrincipal {

    private final String username;
    private final Long profileId;

    public PrescriptionPrincipal(String username, Long profileId) {
        this.username = username;
        this.profileId = profileId;
    }

    @Override
    public String toString() {
        return username;
    }
}
