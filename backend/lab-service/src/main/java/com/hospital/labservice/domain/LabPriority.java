package com.hospital.labservice.domain;

public enum LabPriority {
    ROUTINE("Thường quy"),
    URGENT("Khẩn"),
    STAT("Cấp cứu");

    private final String description;

    LabPriority(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
