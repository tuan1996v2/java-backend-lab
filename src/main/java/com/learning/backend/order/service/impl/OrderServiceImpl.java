package com.learning.backend.order.service.impl;

import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.common.exception.BusinessException;
import com.learning.backend.common.exception.ResourceNotFoundException;
import com.learning.backend.common.realtime.RealtimeEventService;
import com.learning.backend.kitchen.entity.KitchenItemStatus;
import com.learning.backend.menu.dto.MenuItemResponse;
import com.learning.backend.menu.entity.MenuItem;
import com.learning.backend.menu.entity.MenuItemStatus;
import com.learning.backend.menu.repository.MenuItemRepository;
import com.learning.backend.order.dto.CreateOrderItemRequest;
import com.learning.backend.order.dto.CreateOrderRequest;
import com.learning.backend.order.dto.OrderFilterRequest;
import com.learning.backend.order.dto.OrderItemResponse;
import com.learning.backend.order.dto.OrderResponse;
import com.learning.backend.order.entity.Order;
import com.learning.backend.order.entity.OrderItem;
import com.learning.backend.order.entity.OrderStatus;
import com.learning.backend.order.repository.OrderItemRepository;
import com.learning.backend.order.repository.OrderRepository;
import com.learning.backend.order.repository.OrderSpecification;
import com.learning.backend.order.service.OrderService;
import com.learning.backend.table.dto.TableResponse;
import com.learning.backend.table.entity.DiningTable;
import com.learning.backend.table.entity.TableStatus;
import com.learning.backend.table.repository.TableRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

        private final OrderRepository orderRepository;
        private final OrderItemRepository orderItemRepository;
        private final TableRepository tableRepository;
        private final MenuItemRepository menuItemRepository;
        private final RealtimeEventService realtimeEventService;

        /**
         * BÀI TẬP ORDER NẤC 1 (Xem chi tiết 1 đơn hàng — Khóa ngoại mềm ID thuần):
         * - Ngữ cảnh App Mobile: Nhân viên/khách bấm vào đơn hàng để xem danh sách các
         * món đã gọi.
         * - Yêu cầu cụ thể:
         * 1. Tìm `Order` theo `id` (chưa xóa mềm) -> không có ném
         * `ResourceNotFoundException`.
         * 2. Tìm `DiningTable` theo `order.getTableId()` để lấy `tableName` (nếu không
         * thấy để `"Bàn #" + order.getTableId()`).
         * 3. Gọi `orderItemRepository.findByOrderIdAndDeletedFalse(id)` -> map sang
         * `List<OrderItemResponse>` bằng `this::toItemResponse`.
         * 4. Ghép lại thành `OrderResponse` và trả về.
         * - Công cụ: `orderRepository.findByIdAndDeletedFalse(id)`,
         * `tableRepository.findById(...)`,
         * `orderItemRepository.findByOrderIdAndDeletedFalse(id)`,
         * `OrderResponse.builder()...build()`.
         */
        // TODO 4: Implement `getOrderDetail(Long id)` tại đây

        private OrderItemResponse toItemResponse(OrderItem item, String imageUrl) {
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
                                .kitchenStatusLabel(item.getKitchenStatus() != null
                                                ? item.getKitchenStatus().getLabel()
                                                : null)
                                .build();
        }

        @Override
        public OrderResponse getOrderDetail(Long id) {
                Order order = orderRepository.findByIdAndDeletedFalse(id)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy đơn hàng với id: " + id));
                List<OrderItem> orderItems = orderItemRepository.findByOrderIdAndDeletedFalse(id);
                List<Long> menuIds = orderItems.stream().map(OrderItem::getMenuItemId).distinct().toList();
                Map<Long, String> imageByMenuId = menuIds.isEmpty()
                                ? Map.of()
                                : menuItemRepository.findAllById(menuIds).stream()
                                                .filter(m -> m.getImageUrl() != null)
                                                .collect(Collectors.toMap(MenuItem::getId, MenuItem::getImageUrl,
                                                                (first, second) -> first));
                String tableName = tableRepository.findById(order.getTableId()).map(DiningTable::getName)
                                .orElse("Bàn #" + order.getTableId());
                List<OrderItemResponse> items = orderItems.stream()
                                .map(entry -> toItemResponse(entry, imageByMenuId.get(entry.getMenuItemId())))
                                .toList();
                return OrderResponse.builder()
                                .id(order.getId())
                                .orderCode(order.getOrderCode())
                                .tableId(order.getTableId())
                                .tableName(tableName)
                                .status(order.getStatus())
                                .statusLabel(order.getStatus().getLabel())
                                .totalAmount(order.getTotalAmount())
                                .paymentRequested(order.isPaymentRequested())
                                .paymentRequestedAt(order.getPaymentRequestedAt())
                                .createdAt(order.getCreatedAt())
                                .items(items)
                                .build();

        }

        /**
         * BÀI TẬP ORDER NẤC 2 (Tạo đơn hàng mới — @Transactional + Snapshot giá +
         * BigDecimal):
         * - Ngữ cảnh App Mobile: Khách ngồi vào bàn, chọn 2 món rồi bấm "Đặt món"
         * (`POST /api/orders`).
         * - Yêu cầu cụ thể (bắt buộc gắn `@Override` và `@Transactional` để mở quyền
         * ghi & tự Rollback nếu lỗi):
         * 1. Tìm `DiningTable` theo `request.getTableId()` -> không có ném
         * `ResourceNotFoundException`.
         * (Nếu bàn đang `OCCUPIED` có thể ném `BusinessException("Bàn đang có khách",
         * HttpStatus.CONFLICT)`).
         * 2. Tạo `Order` mới: `orderCode = "ORD-" + System.currentTimeMillis()`,
         * `tableId = table.getId()`, `status = OrderStatus.OPEN`, `totalAmount =
         * BigDecimal.ZERO`, rồi `orderRepository.save(order)` để lấy `order.getId()`.
         * 3. Duyệt từng `CreateOrderItemRequest itemReq` trong `request.getItems()`:
         * - Tìm `MenuItem` theo `itemReq.getMenuItemId()` -> không có ném
         * `ResourceNotFoundException`.
         * - Nếu món đang `SOLD_OUT` -> ném `BusinessException("Món đã hết: " +
         * menuItem.getName())`.
         * - Tính `lineTotal =
         * menuItem.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()))`.
         * - Cộng dồn vào `totalAmount = totalAmount.add(lineTotal)`.
         * - Tạo `OrderItem` (Snapshot `itemName = menuItem.getName()`, `unitPrice =
         * menuItem.getPrice()`, `orderId = order.getId()`) rồi
         * `orderItemRepository.save(...)`.
         * 4. Cập nhật `order.setTotalAmount(totalAmount)` và
         * `orderRepository.save(order)`.
         * 5. Đổi trạng thái bàn `table.setStatus(TableStatus.OCCUPIED)` và
         * `tableRepository.save(table)`.
         * 6. Trả về `getOrderDetail(order.getId())`.
         * - Công cụ: `@Transactional`, `MenuItemRepository`,
         * `BigDecimal.multiply(...)`, `BigDecimal.add(...)`, `TableStatus.OCCUPIED`.
         */
        // TODO 7 (Order Nấc 2): Implement `createOrder(CreateOrderRequest request)` tại
        // đây
        @Override
        @Transactional
        public OrderResponse createOrder(CreateOrderRequest request, String deviceToken) {
                DiningTable table = tableRepository.findByIdAndDeletedFalse(request.getTableId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy bàn với id: " + request.getTableId()));
                validateDeviceTokenIfAnonymous(table, deviceToken);
                if (table.getStatus() == TableStatus.LOCKED) {
                        throw new BusinessException("Bàn đang bị khóa, không thể tạo đơn", HttpStatus.CONFLICT);
                }
                if (table.getStatus() == TableStatus.RESERVED && !isStaffAuthenticated()) {
                        throw new BusinessException("Bàn đang được đặt trước, vui lòng liên hệ nhân viên để mở bàn",
                                        HttpStatus.CONFLICT);
                }
                boolean hasOpenOrder = orderRepository
                                .findFirstByTableIdAndStatusAndDeletedFalseOrderByIdDesc(table.getId(), OrderStatus.OPEN)
                                .isPresent();
                if (table.getStatus() == TableStatus.OCCUPIED || hasOpenOrder) {
                        throw new BusinessException("Bàn đang có khách, vui lòng gọi thêm món vào đơn hiện tại",
                                        HttpStatus.CONFLICT);
                }
                Order order = Order.builder()
                                .orderCode("ORD-" + System.currentTimeMillis())
                                .tableId(table.getId())
                                .status(OrderStatus.OPEN)
                                .totalAmount(BigDecimal.ZERO)
                                .build();
                order = orderRepository.save(order);

                BigDecimal totalAmount = BigDecimal.ZERO;
                for (CreateOrderItemRequest item : request.getItems()) {
                        if (item == null || item.getMenuItemId() == null) {
                                throw new ResourceNotFoundException("Món không tồn tại");
                        }

                        MenuItem menuItem = menuItemRepository.findById(item.getMenuItemId())
                                        .orElseThrow(() -> new ResourceNotFoundException(
                                                        "Không tìm thấy món ăn với id: " + item.getMenuItemId()));
                        if (menuItem.getStatus() == MenuItemStatus.SOLD_OUT) {
                                throw new BusinessException("Món ăn đã hết hàng: " + menuItem.getName(),
                                                HttpStatus.CONFLICT);
                        }
                        BigDecimal lineTotal = menuItem.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                        totalAmount = totalAmount.add(lineTotal);
                        OrderItem orderItem = OrderItem.builder()
                                        .orderId(order.getId())
                                        .menuItemId(menuItem.getId())
                                        .itemName(menuItem.getName())
                                        .unitPrice(menuItem.getPrice())
                                        .quantity(item.getQuantity())
                                        .lineTotal(lineTotal)
                                        .note(item.getNote())
                                        .build();

                        orderItemRepository.save(orderItem);

                }
                order.setTotalAmount(totalAmount);
                orderRepository.save(order);
                table.setStatus(TableStatus.OCCUPIED);
                tableRepository.save(table);
                OrderResponse response = getOrderDetail(order.getId());
                realtimeEventService.publish(RealtimeEventService.CHANNEL_KITCHEN, "ORDER_CREATED", response);
                return response;
        }

        private OrderResponse toResponse(Order o, String tableName) {
                return OrderResponse.builder()
                                .id(o.getId())
                                .orderCode(o.getOrderCode())
                                .tableId(o.getTableId())
                                .tableName(tableName)
                                .status(o.getStatus())
                                .statusLabel(o.getStatus().getLabel())
                                .totalAmount(o.getTotalAmount())
                                .paymentRequested(o.isPaymentRequested())
                                .paymentRequestedAt(o.getPaymentRequestedAt())
                                .createdAt(o.getCreatedAt())
                                .items(List.of())
                                .build();
        }

        @Override
        public PageResponse<OrderResponse> getOrders(OrderFilterRequest filterRequest, Pageable pageable) {
                Specification<Order> spec = OrderSpecification.filter(filterRequest);
                Page<Order> orderPage = orderRepository.findAll(spec, pageable);
                List<Long> tableIds = orderPage.getContent().stream().map(Order::getTableId).distinct().toList();
                Map<Long, String> tableNames = tableIds.isEmpty()
                                ? Map.of()
                                : tableRepository.findAllById(tableIds).stream()
                                                .collect(Collectors.toMap(DiningTable::getId, DiningTable::getName,
                                                                (first, second) -> first));
                Page<OrderResponse> page = orderPage.map(
                                o -> toResponse(o, tableNames.getOrDefault(o.getTableId(), "Bàn #" + o.getTableId())));
                return PageResponse.from(page);
        }

        @Override
        @Transactional
        public OrderResponse addItemToOrder(Long orderId, CreateOrderItemRequest request, String deviceToken) {
                Order order = orderRepository.findByIdAndDeletedFalse(orderId).orElseThrow(
                                () -> new ResourceNotFoundException("Không tìm thấy đơn hàng với id: " + orderId));
                if (order.getStatus() != OrderStatus.OPEN) {
                        throw new BusinessException("Đơn hàng đã đóng, không thể gọi thêm món", HttpStatus.CONFLICT);
                }
                DiningTable table = tableRepository.findByIdAndDeletedFalse(order.getTableId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy bàn với id: " + order.getTableId()));
                validateDeviceTokenIfAnonymous(table, deviceToken);
                if (table.getStatus() == TableStatus.LOCKED) {
                        throw new BusinessException("Bàn đang bị khóa, không thể gọi thêm món", HttpStatus.CONFLICT);
                }
                MenuItem item = menuItemRepository.findById(request.getMenuItemId())
                                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy món ăn"));
                if (item.getStatus() == MenuItemStatus.SOLD_OUT) {
                        throw new BusinessException("Món ăn đã hết hàng: " + item.getName(), HttpStatus.CONFLICT);
                }
                BigDecimal lineTotal = item.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));
                OrderItem orderItem = OrderItem.builder()
                                .orderId(order.getId())
                                .menuItemId(item.getId())
                                .itemName(item.getName())
                                .unitPrice(item.getPrice())
                                .quantity(request.getQuantity())
                                .lineTotal(lineTotal)
                                .note(request.getNote())
                                .build();
                orderItemRepository.save(orderItem);
                order.setTotalAmount(order.getTotalAmount().add(lineTotal));
                order.setPaymentRequested(false);
                order.setPaymentRequestedAt(null);
                orderRepository.save(order);
                return getOrderDetail(orderId);
        }

        @Override
        @Transactional
        public OrderResponse requestPayment(Long orderId, String deviceToken) {
                Order order = orderRepository.findByIdAndDeletedFalse(orderId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy đơn hàng với id: " + orderId));
                DiningTable table = tableRepository.findByIdAndDeletedFalse(order.getTableId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy bàn với id: " + order.getTableId()));
                validateDeviceTokenIfAnonymous(table, deviceToken);
                if (order.getStatus() != OrderStatus.OPEN) {
                        throw new BusinessException("Đơn hàng đã đóng, không thể yêu cầu thanh toán",
                                        HttpStatus.CONFLICT);
                }
                order.setPaymentRequested(true);
                order.setPaymentRequestedAt(LocalDateTime.now());
                orderRepository.save(order);
                OrderResponse response = getOrderDetail(orderId);
                realtimeEventService.publish(RealtimeEventService.CHANNEL_CASHIER, "PAYMENT_REQUESTED", response);
                return response;
        }

        @Override
        @Transactional
        public OrderResponse cancelOrderItem(Long orderId, Long itemId, String deviceToken) {
                Order order = orderRepository.findByIdAndDeletedFalse(orderId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy đơn hàng với id: " + orderId));
                if (order.getStatus() != OrderStatus.OPEN) {
                        throw new BusinessException("Đơn hàng đã đóng, không thể hủy món", HttpStatus.CONFLICT);
                }
                DiningTable table = tableRepository.findByIdAndDeletedFalse(order.getTableId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy bàn với id: " + order.getTableId()));
                validateDeviceTokenIfAnonymous(table, deviceToken);

                OrderItem item = orderItemRepository.findById(itemId)
                                .filter(i -> !i.isDeleted() && orderId.equals(i.getOrderId()))
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy món trong đơn hàng"));
                if (item.getKitchenStatus() != KitchenItemStatus.PENDING && !hasManagerOrAdminRole()) {
                        throw new BusinessException(
                                        "Món đã được bếp tiếp nhận chế biến, chỉ Quản lý/Chủ mới có quyền hủy",
                                        HttpStatus.CONFLICT);
                }

                item.setDeleted(true);
                orderItemRepository.save(item);

                List<OrderItem> remainingItems = orderItemRepository.findByOrderIdAndDeletedFalse(orderId);
                if (remainingItems.isEmpty()) {
                        order.setTotalAmount(BigDecimal.ZERO);
                        order.setStatus(OrderStatus.CANCELLED);
                        orderRepository.save(order);

                        if (table.getStatus() == TableStatus.OCCUPIED) {
                                table.setStatus(TableStatus.AVAILABLE);
                                tableRepository.save(table);
                        }

                        OrderResponse response = getOrderDetail(orderId);
                        realtimeEventService.publish(RealtimeEventService.CHANNEL_ALL, "ORDER_CANCELLED", response);
                        return response;
                }

                BigDecimal nextTotal = order.getTotalAmount().subtract(item.getLineTotal()).max(BigDecimal.ZERO);
                order.setTotalAmount(nextTotal);
                orderRepository.save(order);

                OrderResponse response = getOrderDetail(orderId);
                realtimeEventService.publish(RealtimeEventService.CHANNEL_KITCHEN, "ORDER_ITEM_CANCELLED", response);
                return response;
        }

        @Override
        @Transactional
        public OrderResponse cancelOrder(Long orderId, String deviceToken) {
                Order order = orderRepository.findByIdAndDeletedFalse(orderId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy đơn hàng với id: " + orderId));
                if (order.getStatus() != OrderStatus.OPEN) {
                        throw new BusinessException("Chỉ có thể hủy đơn hàng đang mở", HttpStatus.CONFLICT);
                }
                DiningTable table = tableRepository.findByIdAndDeletedFalse(order.getTableId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy bàn với id: " + order.getTableId()));
                validateDeviceTokenIfAnonymous(table, deviceToken);

                boolean hasCookedItem = orderItemRepository.findByOrderIdAndDeletedFalse(orderId).stream()
                                .anyMatch(item -> item.getKitchenStatus() != KitchenItemStatus.PENDING);
                if (hasCookedItem) {
                        throw new BusinessException(
                                        "Đơn hàng đã có món đang nấu hoặc đã phục vụ, không thể hủy toàn bộ đơn",
                                        HttpStatus.CONFLICT);
                }

                order.setStatus(OrderStatus.CANCELLED);
                orderRepository.save(order);

                if (table.getStatus() == TableStatus.OCCUPIED) {
                        table.setStatus(TableStatus.AVAILABLE);
                        tableRepository.save(table);
                }

                OrderResponse response = getOrderDetail(orderId);
                realtimeEventService.publish(RealtimeEventService.CHANNEL_ALL, "ORDER_CANCELLED", response);
                return response;
        }

        private boolean hasManagerOrAdminRole() {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth == null || auth.getAuthorities() == null) {
                        return false;
                }
                return auth.getAuthorities().stream()
                                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority())
                                                || "ROLE_MANAGER".equals(a.getAuthority()));
        }

        private void validateDeviceTokenIfAnonymous(DiningTable table, String deviceToken) {
                if (isStaffAuthenticated() || table.getDeviceToken() == null) {
                        return;
                }
                if (deviceToken == null || deviceToken.isBlank()) {
                        throw new BusinessException(
                                        "Thiếu header X-Device-Token của thiết bị iPad tại bàn",
                                        HttpStatus.UNAUTHORIZED);
                }
                if (!deviceToken.equals(table.getDeviceToken())) {
                        throw new BusinessException(
                                        "Token thiết bị không hợp lệ hoặc đã bị thu hồi khỏi bàn này",
                                        HttpStatus.UNAUTHORIZED);
                }
        }

        private boolean isStaffAuthenticated() {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
        }

}
