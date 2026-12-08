package com.learning.backend.order.service.impl;

import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.common.exception.BusinessException;
import com.learning.backend.common.exception.ResourceNotFoundException;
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
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

        private final OrderRepository orderRepository;
        private final OrderItemRepository orderItemRepository;
        private final TableRepository tableRepository;
        private final MenuItemRepository menuItemRepository;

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

        private OrderItemResponse toItemResponse(OrderItem item) {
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
        public OrderResponse getOrderDetail(Long id) {
                List<OrderItem> orderItems = orderItemRepository.findByOrderIdAndDeletedFalse(id);
                Order order = orderRepository.findByIdAndDeletedFalse(id)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy đơn hàng với id: " + id));
                String tableName = tableRepository.findById(order.getTableId()).map(DiningTable::getName)
                                .orElse("Bàn #" + order.getTableId());
                List<OrderItemResponse> items = orderItems.stream().map(this::toItemResponse).toList();
                return OrderResponse.builder()
                                .id(order.getId())
                                .orderCode(order.getOrderCode())
                                .tableId(order.getTableId())
                                .tableName(tableName).status(order.getStatus())
                                .statusLabel(order.getStatus().getLabel())
                                .totalAmount(order.getTotalAmount()).createdAt(order.getCreatedAt()).items(items)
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
        public OrderResponse createOrder(CreateOrderRequest request) {
                DiningTable table = tableRepository.findById(request.getTableId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy bàn với id: " + request.getTableId()));
                if (table.getStatus() == TableStatus.OCCUPIED) {
                        throw new BusinessException("Bàn đang có khách ", HttpStatus.CONFLICT);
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
                                throw new BusinessException("Món ăn đã hết hàng");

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
                return getOrderDetail(order.getId());
        }

        private OrderResponse toResponse(Order o) {
                return OrderResponse.builder()
                                .id(o.getId())
                                .orderCode(o.getOrderCode())
                                .tableId(o.getTableId())
                                .status(o.getStatus())
                                .statusLabel(o.getStatus().getLabel())
                                .totalAmount(o.getTotalAmount())
                                .createdAt(o.getCreatedAt())
                                .items(List.of())
                                .build();
        }

        // TODO 3 (Tự lực): Implement `getOrders(OrderFilterRequest filter, Pageable
        // pageable)` tại đây
        // Gợi ý: gọi `OrderSpecification.filter(filter)` ->
        // `orderRepository.findAll(spec, pageable)`
        // rồi `.map(o -> ...)` sang `OrderResponse` (có thể để `items = List.of()` ở
        // màn hình danh sách) và `PageResponse.from(...)`.
        @Override
        public PageResponse<OrderResponse> getOrders(OrderFilterRequest filterRequest, Pageable pageable) {
                Specification<Order> spec = OrderSpecification.filter(filterRequest);
                Page<OrderResponse> page = orderRepository.findAll(spec, pageable).map(this::toResponse);
                return PageResponse.from(page);

        }

        // TODO 6 (Luyện tập thêm): Implement `addItemToOrder(Long orderId,
        // CreateOrderItemRequest request)` tại đây
        // Yêu cầu (nhớ gắn `@Override` và `@Transactional`):
        // 1. Tìm `Order` theo `orderId` (không thấy -> `ResourceNotFoundException`).
        // 2. Nếu `order.getStatus() != OrderStatus.OPEN` -> ném `BusinessException("Đơn
        // hàng đã đóng, không thể gọi thêm món")`.
        // 3. Tìm `MenuItem` theo `request.getMenuItemId()` (không thấy -> 404, nếu
        // `SOLD_OUT` -> `BusinessException`).
        // 4. Tính `lineTotal`, lưu `OrderItem` mới (nhớ `.orderId(order.getId())`),
        // cộng dồn vào `order.getTotalAmount()` rồi `orderRepository.save(order)`.
        // 5. Trả về `getOrderDetail(order.getId())`.
        @Override
        @Transactional
        public OrderResponse addItemToOrder(Long orderId, CreateOrderItemRequest request) {
                Order order = orderRepository.findById(orderId).orElseThrow(
                                () -> new ResourceNotFoundException("Khong tìm thấy sản phẩm có id : " + orderId));
                if (order.getStatus() != OrderStatus.OPEN) {
                        throw new BusinessException("Đơn hàng đã đống, không thể gọi thêm món");
                }
                MenuItem item = menuItemRepository.findById(request.getMenuItemId())
                                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm"));
                if (item.getStatus() == MenuItemStatus.SOLD_OUT) {
                        throw new BusinessException("sản phẩm đã hết");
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
                orderRepository.save(order);
                return getOrderDetail(orderId);

        }

}
