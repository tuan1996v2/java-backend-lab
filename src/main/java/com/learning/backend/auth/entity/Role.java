package com.learning.backend.auth.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Role {
    CUSTOMER("Khách hàng"),
    CHEF("Đầu bếp"),
    CASHIER("Thu ngân"),
    ADMIN("Quản lý");

    private final String label;
}
