package com.learning.backend.table.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TableStatus {
    AVAILABLE("Trống"),
    OCCUPIED("Đang có khách"),
    RESERVED("Đã đặt trước"),
    LOCKED("Đang khóa");

    private final String label;
}
