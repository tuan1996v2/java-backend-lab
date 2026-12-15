package com.learning.backend.table.dto;

import com.learning.backend.table.entity.TableDeviceAction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TableDeviceLogResponse {
    private Long id;
    private Long tableId;
    private String tableCode;
    private TableDeviceAction action;
    private String actionLabel;
    private String deviceId;
    private String deviceName;
    private String previousDeviceId;
    private Long actorUserId;
    private String actorUsername;
    private String actorName;
    private String actorStaffCode;
    private String note;
    private LocalDateTime createdAt;
}
