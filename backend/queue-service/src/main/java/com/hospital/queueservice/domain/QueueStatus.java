package com.hospital.queueservice.domain;

public enum QueueStatus {
    WAITING("Đang chờ"),
    CALLED("Đã gọi số"),
    IN_PROGRESS("Đang khám"),
    COMPLETED("Đã hoàn thành"),
    SKIPPED("Bỏ qua");

    private final String displayName;

    QueueStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
