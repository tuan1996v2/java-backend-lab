package com.learning.backend.kitchen.service.impl;

import com.learning.backend.common.exception.BusinessException;
import com.learning.backend.common.exception.ResourceNotFoundException;
import com.learning.backend.kitchen.entity.KitchenItemStatus;
import com.learning.backend.kitchen.service.KitchenService;
import com.learning.backend.order.dto.OrderItemResponse;
import com.learning.backend.order.entity.OrderItem;
import com.learning.backend.order.repository.OrderItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class KitchenServiceImpl implements KitchenService {

    private final OrderItemRepository orderItemRepository;

    /**
     * BÀI TẬP KITCHEN (Phần 1/2 — Enum State Machine):
     * - Ngữ cảnh App Bếp: Đầu bếp bấm "Bắt đầu nấu" (`COOKING`) hoặc "Nấu xong"
     * (`READY`) cho 1 món trong đơn.
     * - Yêu cầu cụ thể (nhớ gắn `@Override` và `@Transactional`):
     * 1. Tìm `OrderItem` theo `orderItemId` -> không thấy ném
     * `ResourceNotFoundException`.
     * 2. Kiểm tra chuyển trạng thái hợp lệ: nếu
     * `!item.getKitchenStatus().canTransitionTo(nextStatus)`
     * -> ném `BusinessException("Không thể chuyển trạng thái từ " +
     * item.getKitchenStatus() + " sang " + nextStatus)`.
     * 3. Cập nhật `item.setKitchenStatus(nextStatus)` và
     * `orderItemRepository.save(item)`.
     * 4. Trả về `toResponse(item)`.
     * - Công cụ: `@Transactional`, `orderItemRepository.findById(...)`,
     * `canTransitionTo(...)`, `BusinessException`.
     */
    // TODO 2 (Kitchen): Implement `updateKitchenStatus(Long orderItemId,
    // KitchenItemStatus nextStatus)` tại đây

    private OrderItemResponse toResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .id(item.getId())
                .menuItemId(item.getMenuItemId())
                .itemName(item.getItemName())
                .unitPrice(item.getUnitPrice())
                .quantity(item.getQuantity())
                .lineTotal(item.getLineTotal())
                .note(item.getNote())
                .build();
    }

    @Override
    @Transactional
    public OrderItemResponse updateKitchenStatus(Long orderItemId, KitchenItemStatus nextStatus) {
        OrderItem orderItem = orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy order" + orderItemId));
        if (!orderItem.getKitchenStatus().canTransitionTo(nextStatus)) {
            throw new BusinessException(
                    "Không thể chuyển trạng thái từ " + orderItem.getKitchenStatus() + " sang " + nextStatus);
        }
        orderItem.setKitchenStatus(nextStatus);
        orderItemRepository.save(orderItem);
        return toResponse(orderItem);

    }
}
