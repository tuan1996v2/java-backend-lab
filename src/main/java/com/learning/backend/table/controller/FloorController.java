package com.learning.backend.table.controller;

import com.learning.backend.common.dto.ApiResponse;
import com.learning.backend.table.dto.FloorRequest;
import com.learning.backend.table.dto.FloorResponse;
import com.learning.backend.table.service.FloorService;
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
@RequestMapping("/api/floors")
@RequiredArgsConstructor
@Tag(name = "Floor (Tầng / Khu vực)", description = "API quản lý tầng và khu vực bàn ăn")
public class FloorController {

    private final FloorService floorService;

    @Operation(summary = "Danh sách tầng / khu vực (Nhân viên)")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CASHIER', 'CHEF', 'WAITER')")
    public ApiResponse<List<FloorResponse>> getAllFloors() {
        return ApiResponse.ok(floorService.getAllFloors());
    }

    @Operation(summary = "Thêm tầng mới (Quản lý / Chủ)")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<FloorResponse> createFloor(@Valid @RequestBody FloorRequest request) {
        return ApiResponse.ok("Tạo tầng thành công", floorService.createFloor(request));
    }

    @Operation(summary = "Cập nhật thông tin tầng (Quản lý / Chủ)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<FloorResponse> updateFloor(
            @PathVariable Long id,
            @Valid @RequestBody FloorRequest request) {
        return ApiResponse.ok("Cập nhật tầng thành công", floorService.updateFloor(id, request));
    }

    @Operation(summary = "Xóa mềm tầng (Quản lý / Chủ)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<Void> deleteFloor(@PathVariable Long id) {
        floorService.deleteFloor(id);
        return ApiResponse.ok("Xóa tầng thành công", null);
    }
}
