package com.learning.backend.kitchen.service.impl;

import com.learning.backend.common.exception.BusinessException;
import com.learning.backend.common.exception.ResourceNotFoundException;
import com.learning.backend.kitchen.entity.KitchenItemStatus;
import com.learning.backend.kitchen.service.KitchenService;
import com.learning.backend.order.dto.OrderItemResponse;
import com.learning.backend.order.entity.OrderItem;
import com.learning.backend.order.repository.OrderItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class KitchenServiceImpl implements KitchenService {

    private final OrderItemRepository orderItemRepository;

    private OrderItemResponse toResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .id(item.getId())
                .menuItemId(item.getMenuItemId())
                .itemName(item.getItemName())
                .unitPrice(item.getUnitPrice())
                .quantity(item.getQuantity())
                .lineTotal(item.getLineTotal())
                .note(item.getNote())
                .kitchenStatus(item.getKitchenStatus())
                .kitchenStatusLabel(item.getKitchenStatus() != null ? item.getKitchenStatus().getLabel() : null)
                .build();
    }

    @Override
    @Transactional
    public OrderItemResponse updateKitchenStatus(Long orderItemId, KitchenItemStatus nextStatus) {
        OrderItem orderItem = orderItemRepository.findById(orderItemId)
                .filter(item -> !item.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy món trong đơn: " + orderItemId));

        validateTransitionRole(nextStatus);

        if (!orderItem.getKitchenStatus().canTransitionTo(nextStatus)) {
            throw new BusinessException(
                    "Không thể chuyển trạng thái từ " + orderItem.getKitchenStatus() + " sang " + nextStatus);
        }
        orderItem.setKitchenStatus(nextStatus);
        orderItemRepository.save(orderItem);
        return toResponse(orderItem);
    }

    private void validateTransitionRole(KitchenItemStatus nextStatus) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return;
        }
        if (nextStatus == KitchenItemStatus.SERVED) {
            if (!hasAnyRole(auth, "ROLE_WAITER", "ROLE_CASHIER", "ROLE_MANAGER", "ROLE_ADMIN")) {
                throw new AccessDeniedException("Chỉ Phục vụ, Thu ngân, Quản lý hoặc Chủ mới có quyền xác nhận đã lên món");
            }
            return;
        }
        if (nextStatus == KitchenItemStatus.COOKING || nextStatus == KitchenItemStatus.READY) {
            if (!hasAnyRole(auth, "ROLE_CHEF", "ROLE_MANAGER", "ROLE_ADMIN")) {
                throw new AccessDeniedException("Chỉ Đầu bếp, Quản lý hoặc Chủ mới có quyền cập nhật chế biến bếp");
            }
        }
    }

    private boolean hasAnyRole(Authentication auth, String... expectedRoles) {
        for (String role : expectedRoles) {
            if (auth.getAuthorities().stream().anyMatch(a -> role.equals(a.getAuthority()))) {
                return true;
            }
        }
        return false;
    }
}
