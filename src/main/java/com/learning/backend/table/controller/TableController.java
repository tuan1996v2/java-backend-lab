package com.learning.backend.table.controller;

import com.learning.backend.common.dto.ApiResponse;
import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.table.dto.CreateTableRequest;
import com.learning.backend.table.dto.TableFilterRequest;
import com.learning.backend.table.dto.TableResponse;
import com.learning.backend.table.service.TableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tables")
@RequiredArgsConstructor
@Tag(name = "Table (Bàn ăn)", description = "API tìm kiếm & lọc bàn ăn")
public class TableController {

    private final TableService tableService;

    /**
     * BÀI TẬP BÀN ĂN (Phần 3/3 — Controller nhận @ParameterObject Filter +
     * Pageable):
     * - Ngữ cảnh App Mobile: App gọi `GET
     * /api/tables/search?area=VIP&minCapacity=6&page=0&size=10`.
     * - Yêu cầu cụ thể:
     * 1. Gắn `@Operation(summary = "Tìm kiếm & lọc bàn ăn")` và
     * `@GetMapping("/search")`
     * 2. Nhận `@ParameterObject TableFilterRequest filter` và
     * `@ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable`
     * 3. Trả về `ApiResponse.ok(tableService.searchTables(filter, pageable))`
     * - Ví dụ JSON trả về: `{ "success": true, "data": { "content": [...], "page":
     * 0, "size": 10, ... } }`
     * - Công cụ: `@Operation`, `@GetMapping("/search")`, `@ParameterObject`,
     * `@PageableDefault`, `ApiResponse.ok(...)`.
     */
    // TODO 4: Viết endpoint `searchTables` tại đây

    @Operation(summary = "Tìm kiếm & lọc bàn ăn")
    @GetMapping("/search")
    public ApiResponse<PageResponse<TableResponse>> searchTable(@ParameterObject TableFilterRequest filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ApiResponse.ok(tableService.searchTables(filter, pageable));
    }

    // TODO 4 (Luyện tập Table): Viết `@PostMapping` +
    // `@ResponseStatus(HttpStatus.CREATED)`
    // nhận `@Valid @RequestBody CreateTableRequest request`, trả về
    // `ApiResponse.ok("Tạo bàn thành công", tableService.createTable(request))`.
    @Operation(summary = "Tạo bàn mới")
    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<TableResponse> createTable(@Valid @RequestBody CreateTableRequest request) {
        return ApiResponse.ok(tableService.createTable(request));
    }
}
