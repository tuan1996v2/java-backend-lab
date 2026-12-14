package com.learning.backend.auth.service.impl;

import com.learning.backend.auth.dto.AuthResponse;
import com.learning.backend.auth.dto.LoginRequest;
import com.learning.backend.auth.dto.RegisterRequest;
import com.learning.backend.auth.entity.Role;
import com.learning.backend.auth.entity.User;
import com.learning.backend.auth.repository.UserRepository;
import com.learning.backend.auth.security.JwtService;
import com.learning.backend.auth.service.AuthService;
import com.learning.backend.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /**
     * TODO 3 (Auth — Đăng ký tài khoản mới):
     * - Nhớ gắn `@Override` và `@Transactional`.
     * - Các bước:
     * 1. Check trùng `username` bằng
     * `userRepository.existsByUsernameIgnoreCaseAndDeletedFalse(request.getUsername())`
     * -> nếu trùng ném `BusinessException("Username đã tồn tại",
     * HttpStatus.CONFLICT)`.
     * 2. Tạo `User` mới: `password = passwordEncoder.encode(request.getPassword())`
     * (băm BCrypt!).
     * 3. Lưu `User saved = userRepository.save(user);`
     * 4. Tạo JWT: `String token = jwtService.generateToken(saved.getUsername(),
     * saved.getRole());`
     * 5. Trả về
     * `AuthResponse.builder().accessToken(token).username(...).fullName(...).role(...).build()`.
     */
    // TODO 3: Implement `register(RegisterRequest request)` tại đây
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String userName = request.getUsername().trim().toLowerCase();
        if (userRepository.existsByUsernameIgnoreCaseAndDeletedFalse(userName)) {
            throw new BusinessException("Username đã tồn tại", HttpStatus.CONFLICT);
        }
        String password = passwordEncoder.encode(request.getPassword());
        User user = User.builder()
                .username(userName)
                .password(password)
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .role(Role.STAFF)
                .build();
        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved.getUsername(), saved.getRole());
        return AuthResponse.builder().accessToken(token).username(userName).fullName(user.getFullName())
                .role(user.getRole()).build();
    }

    /**
     * TODO 4 (Auth — Đăng nhập):
     * - Các bước:
     * 1. Tìm `User` theo `request.getUsername()` -> không thấy ném
     * `BusinessException("Sai tài khoản hoặc mật khẩu", HttpStatus.UNAUTHORIZED)`.
     * 2. Kiểm tra mật khẩu bằng `passwordEncoder.matches(request.getPassword(),
     * user.getPassword())`
     * -> nếu `false` ném `BusinessException("Sai tài khoản hoặc mật khẩu",
     * HttpStatus.UNAUTHORIZED)`.
     * 3. Tạo JWT: `String token = jwtService.generateToken(user.getUsername(),
     * user.getRole());`
     * 4. Trả về `AuthResponse`.
     */
    // TODO 4: Implement `login(LoginRequest request)` tại đây
    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String userName = request.getUsername().trim().toLowerCase();
        String password = request.getPassword().trim();

        User user = userRepository.findByUsernameAndDeletedFalse(userName)
                .orElseThrow(() -> new BusinessException("Sai tài khoản hoặc mật khẩu"));
        if (passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("Sai mật khẩu hoạc tài khoản");
        }

        String token = jwtService.generateToken(userName, user.getRole());
        return AuthResponse.builder().accessToken(token).username(userName).fullName(user.getFullName())
                .role(user.getRole()).build();

    }

}
