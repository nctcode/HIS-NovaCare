package com.hospital.billingservice.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum InvoiceStatus {
    PENDING("Chờ thanh toán"),
    PARTIAL("Đã thanh toán một phần"),
    PAID("Đã thanh toán"),
    CANCELLED("Đã hủy"),
    OVERDUE("Quá hạn");

    private final String description;
}
