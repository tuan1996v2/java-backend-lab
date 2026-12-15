package com.learning.backend.kitchen.dto;

import com.learning.backend.kitchen.entity.KitchenItemStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KitchenBatchResponse {
    private Long menuItemId;
    private String itemName;
    private KitchenItemStatus kitchenStatus;
    private String kitchenStatusLabel;
    private Integer totalQuantity;
    private Integer orderCount;
    private LocalDateTime oldestOrderedAt;
    private long maxWaitMinutes;
    private List<KitchenQueueItemResponse> items;
}
