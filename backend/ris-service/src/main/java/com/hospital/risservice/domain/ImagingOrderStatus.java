package com.hospital.risservice.domain;

public enum ImagingOrderStatus {
    ORDERED("Chỉ định"),
    SCHEDULED("Đã lên lịch"),
    IN_PROGRESS("Đang chụp"),
    COMPLETED("Đã có kết quả"),
    CANCELLED("Đã hủy"),
    REJECTED("Từ chối");

    private final String description;

    ImagingOrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
