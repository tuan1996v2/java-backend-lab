package com.learning.backend.order.dto;

import com.learning.backend.order.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private String orderCode;
    private Long tableId;
    private String tableName;
    private OrderStatus status;
    private String statusLabel;
    private BigDecimal totalAmount;
    private boolean paymentRequested;
    private LocalDateTime paymentRequestedAt;
    private LocalDateTime createdAt;
    private List<OrderItemResponse> items;
}
