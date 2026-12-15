package com.learning.backend.kitchen.controller;

import com.learning.backend.common.dto.ApiResponse;
import com.learning.backend.kitchen.dto.BatchKitchenStatusRequest;
import com.learning.backend.kitchen.dto.KitchenBatchResponse;
import com.learning.backend.kitchen.dto.KitchenQueueItemResponse;
import com.learning.backend.kitchen.entity.KitchenItemStatus;
import com.learning.backend.kitchen.service.KitchenService;
import com.learning.backend.order.dto.OrderItemResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/kitchen")
@RequiredArgsConstructor
@Tag(name = "Kitchen (App Bếp)", description = "API điều phối bếp theo thời gian, gom món và cập nhật trạng thái")
public class KitchenController {

    private final KitchenService kitchenService;

    @Operation(summary = "Danh sách món đang chờ / chế biến theo thứ tự thời gian (FIFO)")
    @GetMapping("/queue")
    @PreAuthorize("hasAnyRole('CHEF', 'WAITER', 'CASHIER', 'MANAGER', 'ADMIN')")
    public ApiResponse<List<KitchenQueueItemResponse>> getQueue(
            @RequestParam(required = false) KitchenItemStatus status) {
        return ApiResponse.ok(kitchenService.getKitchenQueue(status));
    }

    @Operation(summary = "Gom nhóm tổng số lượng món cần nấu theo tên món & trạng thái")
    @GetMapping("/batches")
    @PreAuthorize("hasAnyRole('CHEF', 'WAITER', 'CASHIER', 'MANAGER', 'ADMIN')")
    public ApiResponse<List<KitchenBatchResponse>> getBatches(
            @RequestParam(required = false) KitchenItemStatus status) {
        return ApiResponse.ok(kitchenService.getKitchenBatches(status));
    }

    @Operation(summary = "Cập nhật trạng thái 1 món ăn ở bếp / phục vụ bàn")
    @PatchMapping("/items/{id}/status")
    @PreAuthorize("hasAnyRole('CHEF', 'WAITER', 'CASHIER', 'MANAGER', 'ADMIN')")
    public ApiResponse<OrderItemResponse> updateStatus(@PathVariable Long id,
            @RequestParam KitchenItemStatus status) {
        return ApiResponse.ok("Cập nhật trạng thái thành công", kitchenService.updateKitchenStatus(id, status));
    }

    @Operation(summary = "Cập nhật trạng thái hàng loạt nhiều món (gom đơn theo món)")
    @PatchMapping("/items/batch-status")
    @PreAuthorize("hasAnyRole('CHEF', 'WAITER', 'CASHIER', 'MANAGER', 'ADMIN')")
    public ApiResponse<List<OrderItemResponse>> updateBatchStatus(
            @Valid @RequestBody BatchKitchenStatusRequest request) {
        return ApiResponse.ok(
                "Đã cập nhật hàng loạt trạng thái món",
                kitchenService.updateBatchKitchenStatus(request.getOrderItemIds(), request.getStatus()));
    }
}
