package com.learning.backend.table.dto;

import com.learning.backend.table.entity.TableStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TableResponse {
    private Long id;
    private String code;
    private String name;
    private String area;
    private Integer capacity;
    private TableStatus status;
    private String statusLabel;
    private Long activeOrderId;
    private boolean paymentRequested;
}
