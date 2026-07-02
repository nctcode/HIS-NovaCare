package com.hospital.queueservice.config;

import lombok.Getter;

@Getter
public class QueuePrincipal {

    private final String username;
    private final Long profileId;

    public QueuePrincipal(String username, Long profileId) {
        this.username = username;
        this.profileId = profileId;
    }

    @Override
    public String toString() {
        return username;
    }
}
