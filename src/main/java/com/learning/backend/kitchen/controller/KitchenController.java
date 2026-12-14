package com.learning.backend.kitchen.controller;

import com.learning.backend.common.dto.ApiResponse;
import com.learning.backend.kitchen.entity.KitchenItemStatus;
import com.learning.backend.kitchen.service.KitchenService;
import com.learning.backend.order.dto.OrderItemResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/kitchen")
@RequiredArgsConstructor
@Tag(name = "Kitchen (App Bếp)", description = "API cập nhật trạng thái chế biến món ăn")
public class KitchenController {

    private final KitchenService kitchenService;

    /**
     * BÀI TẬP KITCHEN (Phần 2/2 — Controller @PatchMapping):
     * - Ngữ cảnh App Bếp: App gọi `PATCH
     * /api/kitchen/items/1/status?status=COOKING`.
     * - Yêu cầu cụ thể:
     * 1. Gắn `@Operation(summary = "Cập nhật trạng thái món ăn ở bếp")` và
     * `@PatchMapping("/items/{id}/status")`
     * 2. Nhận `@PathVariable Long id` và `@RequestParam KitchenItemStatus status`
     * 3. Trả về `ApiResponse.ok("Cập nhật trạng thái thành công",
     * kitchenService.updateKitchenStatus(id, status))`
     * - Công cụ: `@PatchMapping`, `@PathVariable`, `@RequestParam`,
     * `KitchenItemStatus`.
     */
    // TODO 3 (Kitchen): Viết endpoint `updateKitchenStatus` tại đây
    @Operation(summary = "Cập nhật trạng thái món ăn ở bếp")
    @PatchMapping("/items/{id}/status")
    @PreAuthorize("hasAnyRole('CHEF', 'MANAGER', 'ADMIN')")
    public ApiResponse<OrderItemResponse> updateStatus(@PathVariable Long id,
            @RequestParam KitchenItemStatus status) {
        return ApiResponse.ok("Cập nhật trạng thái thành công", kitchenService.updateKitchenStatus(id, status));

    }

}
