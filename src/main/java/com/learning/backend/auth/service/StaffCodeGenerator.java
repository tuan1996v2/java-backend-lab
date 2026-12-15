package com.learning.backend.auth.service;

import com.learning.backend.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
@RequiredArgsConstructor
public class StaffCodeGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;

    /** Sinh mã nhân viên 6 chữ số (100000 - 999999) duy nhất */
    public String generateUniqueStaffCode() {
        for (int attempt = 0; attempt < 50; attempt++) {
            String candidate = String.valueOf(100000 + RANDOM.nextInt(900000));
            if (!userRepository.existsByStaffCode(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Không thể sinh mã nhân viên duy nhất, vui lòng thử lại");
    }
}
