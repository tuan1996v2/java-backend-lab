package com.learning.backend.kitchen.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum KitchenItemStatus {
    PENDING("Chờ chế biến"),
    COOKING("Đang nấu"),
    READY("Đã xong, chờ bưng"),
    SERVED("Đã phục vụ");

    private final String label;

    /**
     * State Machine: Chỉ cho phép chuyển tiến từng bước:
     * PENDING -> COOKING -> READY -> SERVED
     */
    public boolean canTransitionTo(KitchenItemStatus next) {
        if (next == null) {
            return false;
        }
        return switch (this) {
            case PENDING -> next == COOKING;
            case COOKING -> next == READY;
            case READY -> next == SERVED;
            case SERVED -> false;
        };
    }
}
