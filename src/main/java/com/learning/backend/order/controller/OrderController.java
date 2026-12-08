package com.learning.backend.order.controller;

import com.learning.backend.common.dto.ApiResponse;
import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.order.dto.CreateOrderItemRequest;
import com.learning.backend.order.dto.CreateOrderRequest;
import com.learning.backend.order.dto.OrderFilterRequest;
import com.learning.backend.order.dto.OrderResponse;
import com.learning.backend.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Order (Đặt món)", description = "API đặt món và xem chi tiết đơn hàng")
public class OrderController {

    private final OrderService orderService;

    /**
     * BÀI TẬP ORDER NẤC 1 (Controller xem chi tiết đơn hàng):
     * - Ngữ cảnh App Mobile: App gọi `GET /api/orders/{id}`.
     * - Yêu cầu cụ thể:
     * 1. Gắn `@Operation(summary = "Xem chi tiết đơn hàng")` và
     * `@GetMapping("/{id}")`
     * 2. Nhận `@PathVariable Long id`
     * 3. Trả về `ApiResponse.ok(orderService.getOrderDetail(id))`
     * - Công cụ: `@Operation`, `@GetMapping("/{id}")`, `@PathVariable`,
     * `ApiResponse.ok(...)`.
     */
    // TODO 5: Viết endpoint `getOrderDetail` tại đây
    @Operation(summary = "Xem chi tiết đơn hàng")
    @GetMapping("/{id}")
    public ApiResponse<OrderResponse> getDetailOrder(@PathVariable Long id) {
        return ApiResponse.ok(orderService.getOrderDetail(id));
    }

    /**
     * BÀI TẬP ORDER NẤC 2 (Controller tạo đơn hàng mới):
     * - Ngữ cảnh App Mobile: App gửi JSON `{ "tableId": 1, "items": [ {
     * "menuItemId": 1, "quantity": 2, "note": "Ít cay" } ] }` lên `POST
     * /api/orders`.
     * - Yêu cầu cụ thể:
     * 1. Gắn `@Operation(summary = "Tạo đơn hàng mới")`, `@PostMapping`,
     * `@ResponseStatus(HttpStatus.CREATED)`
     * 2. Nhận `@Valid @RequestBody CreateOrderRequest request`
     * 3. Trả về `ApiResponse.ok("Đặt món thành công",
     * orderService.createOrder(request))`
     * - Công cụ: `@PostMapping`, `@ResponseStatus(HttpStatus.CREATED)`, `@Valid`,
     * `@RequestBody`, `CreateOrderRequest`.
     */
    // TODO 8 (Order Nấc 2): Viết endpoint `createOrder` tại đây
    @Operation(summary = "Tạo đơn hàng mới")
    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {

        return ApiResponse.ok(orderService.createOrder(request));
    }

    // TODO 4 (Tự lực): Viết endpoint `@GetMapping` nhận `@ParameterObject
    // OrderFilterRequest filter`
    // và `@ParameterObject @PageableDefault(size = 20, sort = "id") Pageable
    // pageable`
    // trả về `ApiResponse.ok(orderService.getOrders(filter, pageable))`.
    @Operation(summary = "Lấy dánh sách order filter")
    @GetMapping()
    public ApiResponse<PageResponse<OrderResponse>> getOrderFilter(@ParameterObject OrderFilterRequest filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ApiResponse.ok(orderService.getOrders(filter, pageable));
        // Pageable page = OrderService.getOrders(filter, pageable);

    }

    // TODO 7 (Luyện tập thêm): Viết endpoint `@PostMapping("/{id}/items")`
    // nhận `@PathVariable Long id` và `@Valid @RequestBody CreateOrderItemRequest
    // request`,
    // trả về `ApiResponse.ok("Thêm món thành công", orderService.addItemToOrder(id,
    // request))`.
    @Operation(summary = "Thêm mới món ăn vào đơn order")
    @PostMapping("/{id}/items")
    public ApiResponse<OrderResponse> addItemToOrder(@PathVariable Long id,
            @Valid @RequestBody CreateOrderItemRequest request) {
        return ApiResponse.ok(orderService.addItemToOrder(id, request));

    }
}
