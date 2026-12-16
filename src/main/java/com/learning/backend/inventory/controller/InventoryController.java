package com.learning.backend.inventory.controller;

import com.learning.backend.common.dto.ApiResponse;
import com.learning.backend.inventory.dto.AdjustStockRequest;
import com.learning.backend.inventory.dto.IngredientRequest;
import com.learning.backend.inventory.dto.IngredientResponse;
import com.learning.backend.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory (Kho nguyên liệu)", description = "API quản lý tồn kho, nhập xuất và cảnh báo sắp hết hàng")
public class InventoryController {

    private final InventoryService inventoryService;

    @Operation(summary = "Danh sách nguyên liệu tồn kho (Bếp / Quản lý / Chủ)")
    @GetMapping
    @PreAuthorize("hasAnyRole('CHEF', 'MANAGER', 'ADMIN')")
    public ApiResponse<List<IngredientResponse>> getAllIngredients() {
        return ApiResponse.ok(inventoryService.getAllIngredients());
    }

    @Operation(summary = "Danh sách nguyên liệu sắp hết hàng (tồn <= ngưỡng tối thiểu)")
    @GetMapping("/low-stock")
    @PreAuthorize("hasAnyRole('CHEF', 'MANAGER', 'ADMIN')")
    public ApiResponse<List<IngredientResponse>> getLowStockIngredients() {
        return ApiResponse.ok(inventoryService.getLowStockIngredients());
    }

    @Operation(summary = "Thêm nguyên liệu mới (Quản lý / Chủ)")
    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<IngredientResponse> createIngredient(@Valid @RequestBody IngredientRequest request) {
        return ApiResponse.ok("Thêm nguyên liệu thành công", inventoryService.createIngredient(request));
    }

    @Operation(summary = "Cập nhật thông tin nguyên liệu (Quản lý / Chủ)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ApiResponse<IngredientResponse> updateIngredient(
            @PathVariable Long id,
            @Valid @RequestBody IngredientRequest request) {
        return ApiResponse.ok("Cập nhật nguyên liệu thành công", inventoryService.updateIngredient(id, request));
    }

    @Operation(summary = "Nhập / Xuất / Điều chỉnh số lượng tồn kho (Bếp / Quản lý / Chủ)")
    @PostMapping("/{id}/adjust")
    @PreAuthorize("hasAnyRole('CHEF', 'MANAGER', 'ADMIN')")
    public ApiResponse<IngredientResponse> adjustStock(
            @PathVariable Long id,
            @Valid @RequestBody AdjustStockRequest request) {
        return ApiResponse.ok("Điều chỉnh tồn kho thành công", inventoryService.adjustStock(id, request));
    }

    @Operation(summary = "Xóa mềm nguyên liệu (Quản lý / Chủ)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ApiResponse<Void> deleteIngredient(@PathVariable Long id) {
        inventoryService.deleteIngredient(id);
        return ApiResponse.ok("Xóa nguyên liệu thành công", null);
    }
}
