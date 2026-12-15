package com.learning.backend.kitchen.service.impl;

import com.learning.backend.common.exception.BusinessException;
import com.learning.backend.common.exception.ResourceNotFoundException;
import com.learning.backend.kitchen.dto.KitchenBatchResponse;
import com.learning.backend.kitchen.dto.KitchenQueueItemResponse;
import com.learning.backend.kitchen.entity.KitchenItemStatus;
import com.learning.backend.kitchen.service.KitchenService;
import com.learning.backend.menu.entity.MenuItem;
import com.learning.backend.menu.repository.MenuItemRepository;
import com.learning.backend.order.dto.OrderItemResponse;
import com.learning.backend.order.entity.Order;
import com.learning.backend.order.entity.OrderItem;
import com.learning.backend.order.entity.OrderStatus;
import com.learning.backend.order.repository.OrderItemRepository;
import com.learning.backend.order.repository.OrderRepository;
import com.learning.backend.table.entity.DiningTable;
import com.learning.backend.table.repository.TableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class KitchenServiceImpl implements KitchenService {

    private static final List<KitchenItemStatus> ACTIVE_KITCHEN_STATUSES = List.of(
            KitchenItemStatus.PENDING,
            KitchenItemStatus.COOKING,
            KitchenItemStatus.READY);

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final TableRepository tableRepository;
    private final MenuItemRepository menuItemRepository;

    private OrderItemResponse toResponse(OrderItem item, String imageUrl) {
        return OrderItemResponse.builder()
                .id(item.getId())
                .menuItemId(item.getMenuItemId())
                .itemName(item.getItemName())
                .unitPrice(item.getUnitPrice())
                .quantity(item.getQuantity())
                .lineTotal(item.getLineTotal())
                .note(item.getNote())
                .imageUrl(imageUrl)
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
        String imageUrl = menuItemRepository.findById(orderItem.getMenuItemId())
                .map(MenuItem::getImageUrl)
                .orElse(null);
        return toResponse(orderItem, imageUrl);
    }

    @Override
    @Transactional
    public List<OrderItemResponse> updateBatchKitchenStatus(List<Long> orderItemIds, KitchenItemStatus nextStatus) {
        if (orderItemIds == null || orderItemIds.isEmpty()) {
            throw new BusinessException("Danh sách món cần cập nhật không được để trống");
        }
        validateTransitionRole(nextStatus);

        Set<Long> uniqueIds = new LinkedHashSet<>(orderItemIds);
        List<OrderItem> items = orderItemRepository.findAllByIdInAndDeletedFalse(uniqueIds);
        if (items.size() != uniqueIds.size()) {
            throw new ResourceNotFoundException("Một số món cần cập nhật không tồn tại hoặc đã bị xóa");
        }

        for (OrderItem item : items) {
            if (!item.getKitchenStatus().canTransitionTo(nextStatus)) {
                throw new BusinessException(
                        "Món '" + item.getItemName() + "' không thể chuyển trạng thái từ "
                                + item.getKitchenStatus() + " sang " + nextStatus);
            }
            item.setKitchenStatus(nextStatus);
        }

        List<OrderItem> saved = orderItemRepository.saveAll(items);
        Map<Long, String> imageMap = loadImageMap(saved.stream().map(OrderItem::getMenuItemId).collect(Collectors.toSet()));
        return saved.stream().map(entry -> toResponse(entry, imageMap.get(entry.getMenuItemId()))).toList();
    }

    @Override
    public List<KitchenQueueItemResponse> getKitchenQueue(KitchenItemStatus status) {
        List<Order> openOrders = orderRepository.findByStatusAndDeletedFalse(OrderStatus.OPEN);
        if (openOrders.isEmpty()) {
            return List.of();
        }

        Map<Long, Order> orderMap = openOrders.stream()
                .collect(Collectors.toMap(Order::getId, Function.identity()));

        Set<Long> tableIds = openOrders.stream()
                .map(Order::getTableId)
                .collect(Collectors.toSet());
        Map<Long, DiningTable> tableMap = tableRepository.findAllById(tableIds).stream()
                .collect(Collectors.toMap(DiningTable::getId, Function.identity()));

        Collection<KitchenItemStatus> statuses = status != null ? List.of(status) : ACTIVE_KITCHEN_STATUSES;
        List<OrderItem> items = orderItemRepository
                .findByOrderIdInAndDeletedFalseAndKitchenStatusInOrderByCreatedAtAscIdAsc(orderMap.keySet(), statuses);
        Map<Long, String> imageMap = loadImageMap(items.stream().map(OrderItem::getMenuItemId).collect(Collectors.toSet()));

        LocalDateTime now = LocalDateTime.now();
        return items.stream()
                .sorted(Comparator
                        .comparingInt((OrderItem item) -> statusPriority(item.getKitchenStatus()))
                        .thenComparing(OrderItem::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(OrderItem::getId))
                .map(item -> toQueueResponse(item, orderMap.get(item.getOrderId()), tableMap, imageMap.get(item.getMenuItemId()), now))
                .toList();
    }

    private Map<Long, String> loadImageMap(Set<Long> menuItemIds) {
        if (menuItemIds == null || menuItemIds.isEmpty()) {
            return Map.of();
        }
        return menuItemRepository.findAllById(menuItemIds).stream()
                .filter(m -> m.getImageUrl() != null)
                .collect(Collectors.toMap(MenuItem::getId, MenuItem::getImageUrl, (first, second) -> first));
    }

    @Override
    public List<KitchenBatchResponse> getKitchenBatches(KitchenItemStatus status) {
        List<KitchenQueueItemResponse> queueItems = getKitchenQueue(status);
        if (queueItems.isEmpty()) {
            return List.of();
        }

        Map<String, List<KitchenQueueItemResponse>> grouped = new LinkedHashMap<>();
        for (KitchenQueueItemResponse item : queueItems) {
            String key = item.getMenuItemId() + ":" + item.getKitchenStatus();
            grouped.computeIfAbsent(key, ignored -> new ArrayList<>()).add(item);
        }

        return grouped.values().stream()
                .map(this::toBatchResponse)
                .sorted(Comparator
                        .comparingInt((KitchenBatchResponse batch) -> statusPriority(batch.getKitchenStatus()))
                        .thenComparing(KitchenBatchResponse::getOldestOrderedAt,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    private KitchenQueueItemResponse toQueueResponse(
            OrderItem item,
            Order order,
            Map<Long, DiningTable> tableMap,
            String imageUrl,
            LocalDateTime now) {
        DiningTable table = order != null ? tableMap.get(order.getTableId()) : null;
        LocalDateTime orderedAt = item.getCreatedAt();
        long waitMinutes = orderedAt != null ? Math.max(0L, Duration.between(orderedAt, now).toMinutes()) : 0L;

        return KitchenQueueItemResponse.builder()
                .id(item.getId())
                .orderId(item.getOrderId())
                .orderCode(order != null ? order.getOrderCode() : null)
                .tableId(order != null ? order.getTableId() : null)
                .tableCode(table != null ? table.getCode() : null)
                .tableName(table != null ? table.getName() : (order != null ? "Bàn #" + order.getTableId() : null))
                .area(table != null ? table.getArea() : null)
                .menuItemId(item.getMenuItemId())
                .itemName(item.getItemName())
                .quantity(item.getQuantity())
                .note(item.getNote())
                .imageUrl(imageUrl)
                .kitchenStatus(item.getKitchenStatus())
                .kitchenStatusLabel(item.getKitchenStatus() != null ? item.getKitchenStatus().getLabel() : null)
                .orderedAt(orderedAt)
                .waitMinutes(waitMinutes)
                .build();
    }

    private KitchenBatchResponse toBatchResponse(List<KitchenQueueItemResponse> groupItems) {
        KitchenQueueItemResponse first = groupItems.get(0);
        int totalQty = groupItems.stream().mapToInt(item -> item.getQuantity() != null ? item.getQuantity() : 0).sum();
        int distinctOrders = (int) groupItems.stream().map(KitchenQueueItemResponse::getOrderId).distinct().count();
        long maxWait = groupItems.stream().mapToLong(KitchenQueueItemResponse::getWaitMinutes).max().orElse(0L);
        LocalDateTime oldest = groupItems.stream()
                .map(KitchenQueueItemResponse::getOrderedAt)
                .filter(dt -> dt != null)
                .min(LocalDateTime::compareTo)
                .orElse(null);

        return KitchenBatchResponse.builder()
                .menuItemId(first.getMenuItemId())
                .itemName(first.getItemName())
                .kitchenStatus(first.getKitchenStatus())
                .kitchenStatusLabel(first.getKitchenStatusLabel())
                .totalQuantity(totalQty)
                .orderCount(distinctOrders)
                .oldestOrderedAt(oldest)
                .maxWaitMinutes(maxWait)
                .items(groupItems)
                .build();
    }

    private int statusPriority(KitchenItemStatus status) {
        if (status == null) {
            return 99;
        }
        return switch (status) {
            case PENDING -> 0;
            case COOKING -> 1;
            case READY -> 2;
            case SERVED -> 3;
        };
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
