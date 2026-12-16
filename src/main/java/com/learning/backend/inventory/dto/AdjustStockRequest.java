package com.learning.backend.inventory.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class AdjustStockRequest {

    @NotNull(message = "Số lượng điều chỉnh không được để trống")
    private BigDecimal delta;

    private String reason;
}
