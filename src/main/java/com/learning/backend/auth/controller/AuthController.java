package com.learning.backend.auth.controller;

import com.learning.backend.auth.dto.AuthResponse;
import com.learning.backend.auth.dto.LoginRequest;
import com.learning.backend.auth.dto.RegisterRequest;
import com.learning.backend.auth.service.AuthService;
import com.learning.backend.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth (Đăng nhập & Đăng ký)", description = "API xác thực JWT")
public class AuthController {

    private final AuthService authService;

    // TODO 5: Viết `@PostMapping("/register")` +
    // `@ResponseStatus(HttpStatus.CREATED)` nhận `@Valid @RequestBody
    // RegisterRequest request`
    @Operation(summary = "Đăng ký")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok(authService.register(request));

    }

    // TODO 6: Viết `@PostMapping("/login")` nhận `@Valid @RequestBody LoginRequest
    // request`

    @Operation(summary = "Đăng nhập")
    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }
}
