package com.hospital.risservice.domain;

public enum ImagingPriority {
    ROUTINE("Thường quy"),
    URGENT("Khẩn"),
    STAT("Cấp cứu");

    private final String description;

    ImagingPriority(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
