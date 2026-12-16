package com.learning.backend.order.controller;

import com.learning.backend.common.dto.ApiResponse;
import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.order.dto.CreateOrderItemRequest;
import com.learning.backend.order.dto.CreateOrderRequest;
import com.learning.backend.order.dto.OrderFilterRequest;
import com.learning.backend.order.dto.OrderResponse;
import com.learning.backend.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Order (Đặt món)", description = "API đặt món và xem chi tiết đơn hàng")
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "Xem chi tiết đơn hàng")
    @GetMapping("/{id}")
    public ApiResponse<OrderResponse> getDetailOrder(@PathVariable Long id) {
        return ApiResponse.ok(orderService.getOrderDetail(id));
    }

    @Operation(summary = "Tạo đơn hàng mới")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("isAnonymous() or hasAnyRole('WAITER', 'CASHIER', 'MANAGER', 'ADMIN')")
    public ApiResponse<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @RequestHeader(value = "X-Device-Token", required = false) String deviceToken) {
        return ApiResponse.ok("Đặt món thành công", orderService.createOrder(request, deviceToken));
    }

    @Operation(summary = "Lấy danh sách đơn hàng (Nhân viên)")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CASHIER', 'CHEF', 'WAITER')")
    public ApiResponse<PageResponse<OrderResponse>> getOrderFilter(@ParameterObject OrderFilterRequest filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ApiResponse.ok(orderService.getOrders(filter, pageable));
    }

    @Operation(summary = "Thêm mới món ăn vào đơn order")
    @PostMapping("/{id}/items")
    @PreAuthorize("isAnonymous() or hasAnyRole('WAITER', 'CASHIER', 'MANAGER', 'ADMIN')")
    public ApiResponse<OrderResponse> addItemToOrder(@PathVariable Long id,
            @Valid @RequestBody CreateOrderItemRequest request,
            @RequestHeader(value = "X-Device-Token", required = false) String deviceToken) {
        return ApiResponse.ok("Thêm món thành công", orderService.addItemToOrder(id, request, deviceToken));
    }

    @Operation(summary = "Yêu cầu thanh toán (Khách tại bàn / Phục vụ)")
    @PostMapping("/{id}/request-payment")
    @PreAuthorize("isAnonymous() or hasAnyRole('WAITER', 'CASHIER', 'MANAGER', 'ADMIN')")
    public ApiResponse<OrderResponse> requestPayment(
            @PathVariable Long id,
            @RequestHeader(value = "X-Device-Token", required = false) String deviceToken) {
        return ApiResponse.ok("Đã gửi yêu cầu thanh toán", orderService.requestPayment(id, deviceToken));
    }

    @Operation(summary = "Hủy 1 món trong đơn hàng đang mở")
    @DeleteMapping("/{id}/items/{itemId}")
    @PreAuthorize("isAnonymous() or hasAnyRole('WAITER', 'CASHIER', 'MANAGER', 'ADMIN')")
    public ApiResponse<OrderResponse> cancelOrderItem(
            @PathVariable Long id,
            @PathVariable Long itemId,
            @RequestHeader(value = "X-Device-Token", required = false) String deviceToken) {
        return ApiResponse.ok("Hủy món thành công", orderService.cancelOrderItem(id, itemId, deviceToken));
    }

    @Operation(summary = "Hủy toàn bộ đơn hàng đang mở (Khách tại bàn khi bếp chưa nấu / Nhân viên)")
    @PostMapping("/{id}/cancel")
    @PreAuthorize("isAnonymous() or hasAnyRole('WAITER', 'CASHIER', 'MANAGER', 'ADMIN')")
    public ApiResponse<OrderResponse> cancelOrder(
            @PathVariable Long id,
            @RequestHeader(value = "X-Device-Token", required = false) String deviceToken) {
        return ApiResponse.ok("Hủy đơn hàng thành công", orderService.cancelOrder(id, deviceToken));
    }
}
