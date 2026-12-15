package com.learning.backend.table.dto;

import com.learning.backend.table.entity.TableStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TableDeviceBindingResponse {
    private Long tableId;
    private String tableCode;
    private String tableName;
    private String area;
    private Integer capacity;
    private TableStatus status;
    private String statusLabel;
    private Long activeOrderId;
    private boolean paymentRequested;
    private String deviceId;
    private String deviceName;
    private String deviceToken;
    private String boundByStaffCode;
    private String boundByName;
    private LocalDateTime boundAt;
}
