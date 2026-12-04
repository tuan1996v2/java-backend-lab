package com.learning.backend.order.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum OrderStatus {
    OPEN("Đang phục vụ"),
    PAID("Đã thanh toán"),
    CANCELLED("Đã hủy");

    private final String label;
}
