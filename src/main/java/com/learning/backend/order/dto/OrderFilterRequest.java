package com.learning.backend.order.dto;

import com.learning.backend.order.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderFilterRequest {
    private Long tableId;
    private OrderStatus status;
}
