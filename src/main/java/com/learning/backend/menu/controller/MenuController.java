package com.learning.backend.menu.controller;

import com.learning.backend.common.dto.ApiResponse;
import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.menu.dto.CategoryFilterRequest;
import com.learning.backend.menu.dto.CategoryRequest;
import com.learning.backend.menu.dto.CategoryResponse;
import com.learning.backend.menu.dto.MenuItemFilterRequest;
import com.learning.backend.menu.dto.MenuItemRequest;
import com.learning.backend.menu.dto.MenuItemResponse;
import com.learning.backend.menu.entity.MenuItemStatus;
import com.learning.backend.menu.service.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Cửa ngõ nhận HTTP Request từ App Mobile cho phân hệ Thực đơn (/api/menu).
 * Nhiệm vụ của Controller rất nhẹ: nhận request -> gọi MenuService -> bọc vào
 * ApiResponse.ok(...) trả JSON.
 */
@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
@Tag(name = "Menu (App Khách)", description = "API xem danh mục và món ăn")
public class MenuController {

    private final MenuService menuService;

    /** API mẫu: GET http://localhost:8080/api/menu/categories */
    @Operation(summary = "Lấy danh sách danh mục món ăn")
    @GetMapping("/categories")
    public ApiResponse<List<CategoryResponse>> getCategories() {
        return ApiResponse.ok(menuService.getCategories());
    }

    /**
     * BÀI NHỎ 2 (Nấc 1 — Mở API GET List món ăn thuần lên Swagger UI):
     * - Ngữ cảnh App Mobile: Màn hình Thực đơn gọi `GET /api/menu` để lấy toàn bộ
     * danh sách món ăn.
     * - Yêu cầu cụ thể:
     * 1. Gắn `@GetMapping` (không cần truyền đường dẫn con, vì mặc định ăn theo
     * `/api/menu`).
     * 2. Trong thân hàm, gọi `menuService.getAllMenuItems()`, bọc vào
     * `ApiResponse.ok(...)` rồi `return`.
     * - Ví dụ JSON trả về cho Mobile:
     * `{ "success": true, "message": "Thành công", "data": [ { "id": 1, "code":
     * "MON-001", "name": "Gỏi Ngó Sen...", ... } ], "timestamp": "..." }`
     * - Công cụ / Cú pháp Java (giống hệt hàm `getCategories()` ngay bên trên):
     * `@GetMapping` + `return ApiResponse.ok(menuService.getAllMenuItems());`
     */
    @Operation(summary = "Lấy danh sách món ăn")
    @GetMapping()
    public ApiResponse<PageResponse<MenuItemResponse>> getAllMenuItems(
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ApiResponse.ok(menuService.getAllMenuItems(pageable));
    }

    @Operation(summary = "Lấy danh sách món ăn theo trạng thái")
    @GetMapping("/status")
    public ApiResponse<PageResponse<MenuItemResponse>> getAllMenuItemsByStatus(
            @RequestParam MenuItemStatus status,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ApiResponse.ok(menuService.getAllMenuItemsByStatus(status, pageable));
    }

    /**
     * BÀI TẬP NẤC 2 (Cháo — Lấy chi tiết 1 món theo ID trên URL):
     * - Ngữ cảnh App Mobile: Khách bấm vào 1 món trên FlatList để mở màn hình Chi
     * tiết món ăn (`GET /api/menu/3`).
     * - Yêu cầu cụ thể:
     * 1. Gắn `@Operation(summary = "Xem chi tiết 1 món ăn theo ID")`
     * 2. Gắn `@GetMapping("/{id}")`
     * 3. Khai báo tham số `@PathVariable Long id` để hứng con số trên URL.
     * 4. Gọi `menuService.getMenuItemDetail(id)` và bọc vào `ApiResponse.ok(...)`
     * trả về.
     * - Ví dụ luồng chạy:
     * + `GET /api/menu/3` -> `{ "success": true, "data": { "id": 3, "name": "Phở Bò
     * Tái Nạm...", ... } }`
     * + `GET /api/menu/999` -> Service tự ném lỗi 404.
     * - Công cụ: `@GetMapping("/{id}")`, `@PathVariable Long id`,
     * `ApiResponse.ok(...)`.
     */
    // TODO (Nấc 2): Tự viết hàm `getMenuItemDetail` tại đây
    @Operation(summary = "Lấy chi tiết 1 món theo ID")
    @GetMapping("/{id}")
    public ApiResponse<MenuItemResponse> getMenuItemDetail(@PathVariable Long id) {
        return ApiResponse.ok(menuService.getMenuItemDetail(id));
    }

    /**
     * BÀI TẬP NẤC 2.2 (Phần 3/3 — Controller nhận @RequestParam):
     * - Ngữ cảnh App Mobile: App gọi `GET /api/menu/by-category?categoryId=2`.
     * - Yêu cầu cụ thể:
     * 1. Gắn `@Operation(summary = "Lọc món ăn theo danh mục")`
     * 2. Gắn `@GetMapping("/by-category")`
     * 3. Hứng tham số `@RequestParam Long categoryId`
     * 4. Trả về `ApiResponse.ok(menuService.getMenuItemsByCategory(categoryId))`
     * - Ví dụ URL: `GET /api/menu/by-category?categoryId=2` -> JSON `{ "success":
     * true, "data": [ ... 3 món chính ... ] }`
     * - Công cụ: `@GetMapping("/by-category")`, `@RequestParam Long categoryId`,
     * `ApiResponse.ok(...)`.
     */
    // TODO: Viết API GET /api/menu/by-category tại đây

    @Operation(summary = "Lọc món ăn theo danh mục")
    @GetMapping("/by-category")
    public ApiResponse<PageResponse<MenuItemResponse>> getMenuByCategory(@RequestParam Long categoryId,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ApiResponse.ok(menuService.getMenuItemsByCategory(categoryId, pageable));
    }

    /**
     * BÀI TẬP NẤC 3 (Cơm — API POST tạo món ăn mới):
     * - Ngữ cảnh App Mobile: App Quản lý gửi JSON lên `POST /api/menu` để thêm 1
     * món mới vào thực đơn.
     * - Yêu cầu cụ thể:
     * 1. Gắn `@Operation(summary = "Tạo món ăn mới")`
     * 2. Gắn `@PostMapping` (ăn theo đường dẫn gốc `/api/menu`)
     * 3. Gắn `@ResponseStatus(HttpStatus.CREATED)` để trả đúng HTTP status `201
     * Created`
     * 4. Khai báo tham số `@Valid @RequestBody MenuItemRequest request`
     * 5. Gọi `menuService.createMenuItem(request)` và trả về `ApiResponse.ok("Tạo
     * món ăn thành công", ...)`
     * - Ví dụ JSON gửi lên:
     * `{ "categoryId": 4, "code": "MON-011", "name": "Trà Sữa Trân Châu", "price":
     * 35000, "description": "Ít đường" }`
     * - Công cụ: `@PostMapping`, `@ResponseStatus(HttpStatus.CREATED)`, `@Valid`,
     * `@RequestBody`, `MenuItemRequest`.
     */
    // TODO (Nấc 3): Tự viết hàm `createMenuItem` tại đây

    @Operation(summary = "Tạo món ăn mới")
    @PostMapping()
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MenuItemResponse> createMenuItem(@Valid @RequestBody MenuItemRequest request) {
        return ApiResponse.ok("Tạo món ăn thành công", menuService.createMenuItem(request));
    }

    // @Operation(summary = "Lấy danh sách món ăn theo trạng thái")
    // @GetMapping("/status")
    // public ApiResponse<PageResponse<MenuItemResponse>> getAllMenuItemsByStatus(
    // @RequestParam MenuItemStatus status,
    // @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable)
    // {
    // return ApiResponse.ok(menuService.getAllMenuItemsByStatus(status, pageable));
    // }

    @Operation(summary = "Tìm kiếm có điều kiện")
    @GetMapping("/search")
    public ApiResponse<PageResponse<MenuItemResponse>> searchMenuItems(

            @ParameterObject MenuItemFilterRequest filter,
            @ParameterObject

            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ApiResponse.ok(menuService.searchMenuItems(
                filter.getKeyword(), filter.getCategoryId(), filter.getMinPrice(),
                filter.getMaxPrice(), filter.getStatus(), pageable));
    }

    @Operation(summary = "tìm kiếm có điều kiện category")
    @GetMapping("/categories/search")
    @PreAuthorize("hasAnyRole('CASHIER', 'ADMIN', 'MANAGER')")
    public ApiResponse<PageResponse<CategoryResponse>> searchCategories(@ParameterObject CategoryFilterRequest filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ApiResponse.ok(menuService.searchCategories(filter, pageable));
    }

    @Operation(summary = "Cập nhật thông tin món ăn (Quản lý / Chủ)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<MenuItemResponse> updateMenuItem(
            @PathVariable Long id,
            @Valid @RequestBody MenuItemRequest request) {
        return ApiResponse.ok("Cập nhật món ăn thành công", menuService.updateMenuItem(id, request));
    }

    @Operation(summary = "Bật/Tắt trạng thái món ăn (Còn món / Hết món)")
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('CHEF', 'MANAGER', 'ADMIN')")
    public ApiResponse<MenuItemResponse> updateMenuItemStatus(
            @PathVariable Long id,
            @RequestParam MenuItemStatus status) {
        return ApiResponse.ok("Cập nhật trạng thái món thành công", menuService.updateMenuItemStatus(id, status));
    }

    @Operation(summary = "Xóa mềm món ăn (Quản lý / Chủ)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<Void> deleteMenuItem(@PathVariable Long id) {
        menuService.deleteMenuItem(id);
        return ApiResponse.ok("Xóa món ăn thành công", null);
    }

    @Operation(summary = "Thêm danh mục món ăn (Quản lý / Chủ)")
    @PostMapping("/categories")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ApiResponse.ok("Tạo danh mục thành công", menuService.createCategory(request));
    }

    @Operation(summary = "Sửa danh mục món ăn (Quản lý / Chủ)")
    @PutMapping("/categories/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {
        return ApiResponse.ok("Cập nhật danh mục thành công", menuService.updateCategory(id, request));
    }

    @Operation(summary = "Xóa mềm danh mục món ăn (Quản lý / Chủ)")
    @DeleteMapping("/categories/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<Void> deleteCategory(@PathVariable Long id) {
        menuService.deleteCategory(id);
        return ApiResponse.ok("Xóa danh mục thành công", null);
    }
}
