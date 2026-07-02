package com.hospital.billingservice.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DepositStatus {
    ACTIVE("Đang sử dụng"),
    USED("Đã sử dụng"),
    REFUNDED("Đã hoàn trả"),
    CANCELLED("Đã hủy");

    private final String description;
}
