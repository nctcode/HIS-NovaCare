package com.hospital.labservice.domain;

public enum LabOrderStatus {
    ORDERED("Chỉ định"),
    COLLECTED("Đã lấy mẫu"),
    IN_PROGRESS("Đang xét nghiệm"),
    COMPLETED("Đã có kết quả"),
    CANCELLED("Đã hủy"),
    REJECTED("Từ chối");

    private final String description;

    LabOrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
