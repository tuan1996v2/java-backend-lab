package com.learning.backend.table.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TableDeviceAction {
    BIND("Gắn thiết bị mới"),
    REBIND("Gắn lại cùng thiết bị"),
    FORCE_TAKEOVER("Thay thế thiết bị đang gắn"),
    UNBIND("Thu hồi / Gỡ thiết bị"),
    AUTO_UNBIND("Tự động gỡ khỏi bàn cũ khi chuyển máy");

    private final String label;
}
