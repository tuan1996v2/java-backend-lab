package com.learning.backend.table.dto;

import com.learning.backend.table.entity.TableStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableFilterRequest {
    private String keyword;
    private String area;
    private Integer minCapacity;
    private TableStatus status;
}
