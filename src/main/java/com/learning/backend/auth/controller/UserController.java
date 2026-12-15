package com.learning.backend.auth.controller;

import com.learning.backend.auth.dto.ChangePasswordRequest;
import com.learning.backend.auth.dto.CreateStaffRequest;
import com.learning.backend.auth.dto.RoleResponse;
import com.learning.backend.auth.dto.UpdateProfileRequest;
import com.learning.backend.auth.dto.UserFilterRequest;
import com.learning.backend.auth.dto.UserResponse;
import com.learning.backend.auth.entity.Role;
import com.learning.backend.auth.service.UserService;
import com.learning.backend.common.dto.ApiResponse;
import com.learning.backend.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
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

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User & Role (Nhân viên & Quản lý)", description = "API quản lý nhân viên, hồ sơ, đổi mật khẩu và phân quyền")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Danh sách tài khoản (lọc & phân trang)")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @GetMapping("/search")
    public ApiResponse<PageResponse<UserResponse>> searchUsers(
            @ParameterObject UserFilterRequest filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ApiResponse.ok(userService.searchUsers(filter, pageable));
    }

    @Operation(summary = "Lấy danh sách vai trò (Role)")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @GetMapping("/roles")
    public ApiResponse<List<RoleResponse>> getRoles() {
        return ApiResponse.ok(userService.getRoles());
    }

    @Operation(summary = "Admin tạo tài khoản nhân viên & gán quyền")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserResponse> createUser(@Valid @RequestBody CreateStaffRequest request) {
        return ApiResponse.ok("Tạo tài khoản thành công", userService.createUser(request));
    }

    @Operation(summary = "Admin đổi quyền (Role) cho nhân viên")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PatchMapping("/{id}/role")
    public ApiResponse<UserResponse> updateUserRole(@PathVariable Long id, @RequestParam Role role) {
        return ApiResponse.ok("Cập nhật quyền thành công", userService.updateUserRole(id, role));
    }

    @Operation(summary = "Quản lý cấp lại mã nhân viên 6 số mới")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PatchMapping("/{id}/reset-staff-code")
    public ApiResponse<UserResponse> resetStaffCode(@PathVariable Long id) {
        return ApiResponse.ok("Đã cấp lại mã nhân viên mới", userService.resetStaffCode(id));
    }

    @Operation(summary = "Xem thông tin tài khoản hiện tại")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me")
    public ApiResponse<UserResponse> getMyProfile(Authentication authentication) {
        return ApiResponse.ok(userService.getMyProfile(authentication.getName()));
    }

    @Operation(summary = "Cập nhật hồ sơ cá nhân hiện tại")
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/me")
    public ApiResponse<UserResponse> updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.ok(
                "Cập nhật thông tin cá nhân thành công",
                userService.updateMyProfile(authentication.getName(), request));
    }

    @Operation(summary = "Đổi mật khẩu tài khoản hiện tại (cần OTP)")
    @PreAuthorize("isAuthenticated()")
    @PatchMapping("/me/password")
    public ApiResponse<Void> changeMyPassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {
        userService.changeMyPassword(authentication.getName(), request);
        return ApiResponse.ok("Đổi mật khẩu thành công", null);
    }

    @Operation(summary = "Cập nhật thông tin cá nhân")
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}")
    public ApiResponse<UserResponse> updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.ok("Cập nhật thông tin cá nhân thành công", userService.updateProfile(id, request));
    }

    @Operation(summary = "Xóa mềm tài khoản")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ApiResponse.ok("Xóa tài khoản thành công", null);
    }

    @Operation(summary = "Đổi mật khẩu (cần OTP)")
    @PreAuthorize("isAuthenticated()")
    @PatchMapping("/{id}/password")
    public ApiResponse<Void> changePassword(
            @PathVariable Long id,
            @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(id, request);
        return ApiResponse.ok("Đổi mật khẩu thành công", null);
    }
}
