package com.hospital.billingservice.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PaymentMethod {
    CASH("Tiền mặt"),
    CARD("Thẻ"),
    INSURANCE("Bảo hiểm"),
    TRANSFER("Chuyển khoản"),
    BANKING("Ngân hàng");

    private final String description;
}
