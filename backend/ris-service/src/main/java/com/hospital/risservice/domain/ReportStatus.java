package com.hospital.risservice.domain;

public enum ReportStatus {
    DRAFT("Nháp"),
    PENDING("Chờ duyệt"),
    COMPLETED("Đã duyệt");

    private final String description;

    ReportStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
