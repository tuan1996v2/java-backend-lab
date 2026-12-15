package com.learning.backend.kitchen.dto;

import com.learning.backend.kitchen.entity.KitchenItemStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KitchenQueueItemResponse {
    private Long id;
    private Long orderId;
    private String orderCode;
    private Long tableId;
    private String tableCode;
    private String tableName;
    private String area;
    private Long menuItemId;
    private String itemName;
    private Integer quantity;
    private String note;
    private String imageUrl;
    private KitchenItemStatus kitchenStatus;
    private String kitchenStatusLabel;
    private LocalDateTime orderedAt;
    private long waitMinutes;
}
