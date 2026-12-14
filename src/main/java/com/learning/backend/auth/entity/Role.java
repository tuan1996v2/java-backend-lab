package com.learning.backend.auth.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Role {
    ADMIN("Chủ nhà hàng"),
    MANAGER("Quản lý nhà hàng"),
    CASHIER("Thu ngân"),
    CHEF("Đầu bếp"),
    WAITER("Phục vụ"),
    STAFF("Nhân viên chờ phân quyền");

    private final String label;
}
