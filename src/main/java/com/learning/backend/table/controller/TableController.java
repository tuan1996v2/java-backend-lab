package com.learning.backend.table.controller;

import com.learning.backend.common.dto.ApiResponse;
import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.table.dto.BindTableDeviceRequest;
import com.learning.backend.table.dto.CreateTableRequest;
import com.learning.backend.table.dto.TableDeviceBindingResponse;
import com.learning.backend.table.dto.TableDeviceLogResponse;
import com.learning.backend.table.dto.TableFilterRequest;
import com.learning.backend.table.dto.TableResponse;
import com.learning.backend.table.dto.TransferTableRequest;
import com.learning.backend.table.dto.UpdateTableStatusRequest;
import com.learning.backend.table.service.TableService;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
@RequiredArgsConstructor
@Tag(name = "Table (Bàn ăn)", description = "API tìm kiếm, chi tiết & quản lý trạng thái bàn ăn")
public class TableController {

    private final TableService tableService;

    @Operation(summary = "Tìm kiếm & lọc toàn bộ bàn ăn (Nhân viên)")
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CASHIER', 'CHEF', 'WAITER')")
    public ApiResponse<PageResponse<TableResponse>> searchTable(@ParameterObject TableFilterRequest filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ApiResponse.ok(tableService.searchTables(filter, pageable));
    }

    @Operation(summary = "Xem trạng thái 1 bàn ăn & đơn hiện tại (iPad tại bàn / Nhân viên)")
    @GetMapping("/{id}")
    public ApiResponse<TableResponse> getTableById(
            @PathVariable Long id,
            @RequestHeader(value = "X-Device-Token", required = false) String deviceToken) {
        return ApiResponse.ok(tableService.getTableById(id, deviceToken));
    }

    @Operation(summary = "Tạo bàn mới (Quản lý / Chủ)")
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<TableResponse> createTable(@Valid @RequestBody CreateTableRequest request) {
        return ApiResponse.ok("Tạo bàn thành công", tableService.createTable(request));
    }

    @Operation(summary = "Cập nhật thông tin bàn (Quản lý / Chủ)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<TableResponse> updateTable(@PathVariable Long id,
            @Valid @RequestBody CreateTableRequest request) {
        return ApiResponse.ok("Cập nhật bàn thành công", tableService.updateTable(id, request));
    }

    @Operation(summary = "Xóa mềm bàn (Quản lý / Chủ)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<Void> deleteTable(@PathVariable Long id) {
        tableService.deleteTable(id);
        return ApiResponse.ok("Xóa bàn thành công", null);
    }

    @Operation(summary = "Đổi trạng thái bàn (Khóa/Mở khóa chỉ dành cho Quản lý/Chủ)")
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('WAITER', 'CASHIER', 'MANAGER', 'ADMIN')")
    public ApiResponse<TableResponse> updateTableStatus(@PathVariable Long id,
            @Valid @RequestBody UpdateTableStatusRequest request) {
        return ApiResponse.ok("Cập nhật trạng thái bàn thành công",
                tableService.updateTableStatus(id, request.getStatus()));
    }

    @Operation(summary = "Chuyển bàn đang ăn sang bàn trống khác")
    @PostMapping("/{id}/transfer")
    @PreAuthorize("hasAnyRole('WAITER', 'CASHIER', 'MANAGER', 'ADMIN')")
    public ApiResponse<TableResponse> transferTable(@PathVariable Long id,
            @Valid @RequestBody TransferTableRequest request) {
        return ApiResponse.ok("Chuyển bàn thành công",
                tableService.transferTable(id, request.getToTableId()));
    }

    @Operation(summary = "Gắn iPad vào bàn bằng mã bàn + mã nhân viên 6 số (Không cần login)")
    @PostMapping("/bind-device")
    public ApiResponse<TableDeviceBindingResponse> bindDevice(@Valid @RequestBody BindTableDeviceRequest request) {
        return ApiResponse.ok("Gắn thiết bị vào bàn thành công", tableService.bindDevice(request));
    }

    @Operation(summary = "Thu hồi / Gỡ thiết bị iPad đang gắn trên bàn (Quản lý / Chủ)")
    @DeleteMapping("/{id}/device")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<TableResponse> unbindDevice(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        return ApiResponse.ok("Đã thu hồi thiết bị khỏi bàn", tableService.unbindDevice(id, reason));
    }

    @Operation(summary = "Xem lịch sử truy vết gắn / gỡ / thay thế iPad (Quản lý / Chủ)")
    @GetMapping("/device-logs")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<List<TableDeviceLogResponse>> getDeviceLogs(
            @RequestParam(required = false) Long tableId) {
        return ApiResponse.ok(tableService.getDeviceLogs(tableId));
    }
}
