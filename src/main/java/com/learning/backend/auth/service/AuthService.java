package com.learning.backend.auth.service;

import com.learning.backend.auth.dto.AuthResponse;
import com.learning.backend.auth.dto.LoginRequest;
import com.learning.backend.auth.dto.RegisterRequest;

public interface AuthService {

    // TODO 1 (Auth): Khai báo `AuthResponse register(RegisterRequest request);`
    AuthResponse register(RegisterRequest request);

    // TODO 2 (Auth): Khai báo `AuthResponse login(LoginRequest request);`
    AuthResponse login(LoginRequest request);
}
