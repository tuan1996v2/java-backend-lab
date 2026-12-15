package com.learning.backend.order.dto;

import com.learning.backend.kitchen.entity.KitchenItemStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResponse {
    private Long id;
    private Long menuItemId;
    private String itemName;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal lineTotal;
    private String note;
    private String imageUrl;
    private KitchenItemStatus kitchenStatus;
    private String kitchenStatusLabel;
}
