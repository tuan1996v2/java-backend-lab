package com.learning.backend.auth.controller;

import com.learning.backend.auth.dto.UserFilterRequest;
import com.learning.backend.auth.dto.UserResponse;
import com.learning.backend.auth.service.UserService;
import com.learning.backend.common.dto.ApiResponse;
import com.learning.backend.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User (Nhân viên & Khách hàng)", description = "API tìm kiếm & lọc tài khoản")
public class UserController {

    private final UserService userService;

    // TODO 4: Viết `@GetMapping("/search")` nhận `@ParameterObject
    // UserFilterRequest filter`
    // và `@ParameterObject @PageableDefault(size = 20, sort = "id") Pageable
    // pageable`
    @Operation(summary = "Tìm kiếm người dùng")
    @GetMapping("/search")
    public ApiResponse<PageResponse<UserResponse>> searchUser(@ParameterObject UserFilterRequest filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ApiResponse.ok(userService.searchUsers(filter, pageable));
    }
}
