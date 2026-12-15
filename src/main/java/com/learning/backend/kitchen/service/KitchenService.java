package com.learning.backend.kitchen.service;

import com.learning.backend.kitchen.dto.KitchenBatchResponse;
import com.learning.backend.kitchen.dto.KitchenQueueItemResponse;
import com.learning.backend.kitchen.entity.KitchenItemStatus;
import com.learning.backend.order.dto.OrderItemResponse;

import java.util.List;

public interface KitchenService {

    OrderItemResponse updateKitchenStatus(Long orderItemId, KitchenItemStatus nextStatus);

    List<OrderItemResponse> updateBatchKitchenStatus(List<Long> orderItemIds, KitchenItemStatus nextStatus);

    List<KitchenQueueItemResponse> getKitchenQueue(KitchenItemStatus status);

    List<KitchenBatchResponse> getKitchenBatches(KitchenItemStatus status);
}
