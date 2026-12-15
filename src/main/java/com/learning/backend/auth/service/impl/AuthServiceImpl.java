package com.learning.backend.auth.service.impl;

import com.learning.backend.auth.dto.AuthResponse;
import com.learning.backend.auth.dto.LoginRequest;
import com.learning.backend.auth.dto.RegisterRequest;
import com.learning.backend.auth.entity.Role;
import com.learning.backend.auth.entity.User;
import com.learning.backend.auth.repository.UserRepository;
import com.learning.backend.auth.security.JwtService;
import com.learning.backend.auth.service.AuthService;
import com.learning.backend.auth.service.StaffCodeGenerator;
import com.learning.backend.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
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
    private final StaffCodeGenerator staffCodeGenerator;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String userName = request.getUsername().trim().toLowerCase();
        if (userRepository.existsByUsernameIgnoreCaseAndDeletedFalse(userName)) {
            throw new BusinessException("Username đã tồn tại", HttpStatus.CONFLICT);
        }
        String otp = request.getOtp() != null ? request.getOtp().trim() : "";
        if (!otp.matches("\\d{6}")) {
            throw new BusinessException("Mã OTP phải gồm 6 chữ số", HttpStatus.BAD_REQUEST);
        }

        String password = passwordEncoder.encode(request.getPassword());
        User user = User.builder()
                .username(userName)
                .password(password)
                .fullName(request.getFullName().trim())
                .phone(request.getPhone() != null ? request.getPhone().trim() : null)
                .staffCode(staffCodeGenerator.generateUniqueStaffCode())
                .role(Role.STAFF)
                .active(true)
                .build();
        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved.getUsername(), saved.getRole());
        return AuthResponse.builder()
                .accessToken(token)
                .userId(saved.getId())
                .username(saved.getUsername())
                .fullName(saved.getFullName())
                .phone(saved.getPhone())
                .staffCode(saved.getStaffCode())
                .role(saved.getRole())
                .build();
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String userName = request.getUsername().trim().toLowerCase();
        String password = request.getPassword().trim();

        User user = userRepository.findByUsernameAndDeletedFalse(userName)
                .orElseThrow(() -> new BusinessException("Sai tài khoản hoặc mật khẩu", HttpStatus.UNAUTHORIZED));
        if (!user.isActive()) {
            throw new BusinessException("Tài khoản đã bị khóa hoặc ngưng hoạt động", HttpStatus.FORBIDDEN);
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("Sai tài khoản hoặc mật khẩu", HttpStatus.UNAUTHORIZED);
        }

        String token = jwtService.generateToken(user.getUsername(), user.getRole());
        return AuthResponse.builder()
                .accessToken(token)
                .userId(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .staffCode(user.getStaffCode())
                .role(user.getRole())
                .build();
    }
}
