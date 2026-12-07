package com.learning.backend.kitchen.service;

import com.learning.backend.kitchen.entity.KitchenItemStatus;
import com.learning.backend.order.dto.OrderItemResponse;

public interface KitchenService {

    // TODO 1 (Kitchen): Khai báo `OrderItemResponse updateKitchenStatus(Long
    // orderItemId, KitchenItemStatus nextStatus);`
    OrderItemResponse updateKitchenStatus(Long orderItemId, KitchenItemStatus nextStatus);
}
