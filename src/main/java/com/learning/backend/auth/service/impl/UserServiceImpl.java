package com.learning.backend.auth.service.impl;

import com.learning.backend.auth.dto.ChangePasswordRequest;
import com.learning.backend.auth.dto.CreateStaffRequest;
import com.learning.backend.auth.dto.RoleResponse;
import com.learning.backend.auth.dto.UpdateProfileRequest;
import com.learning.backend.auth.dto.UserFilterRequest;
import com.learning.backend.auth.dto.UserResponse;
import com.learning.backend.auth.entity.Role;
import com.learning.backend.auth.entity.User;
import com.learning.backend.auth.repository.UserRepository;
import com.learning.backend.auth.repository.UserSpecification;
import com.learning.backend.auth.service.StaffCodeGenerator;
import com.learning.backend.auth.service.UserService;
import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.common.exception.BusinessException;
import com.learning.backend.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final StaffCodeGenerator staffCodeGenerator;

    @Override
    public PageResponse<UserResponse> searchUsers(UserFilterRequest filter, Pageable pageable) {
        Specification<User> spec = UserSpecification.filter(filter);
        Page<UserResponse> page = userRepository.findAll(spec, pageable).map(this::toResponse);
        return PageResponse.from(page);
    }

    @Override
    public List<RoleResponse> getRoles() {
        return Arrays.stream(Role.values())
                .map(r -> new RoleResponse(r.name(), r.getLabel()))
                .toList();
    }

    @Override
    @Transactional
    public UserResponse createUser(CreateStaffRequest request) {
        String username = request.getUsername().trim().toLowerCase();
        if (userRepository.existsByUsernameIgnoreCaseAndDeletedFalse(username)) {
            throw new BusinessException("Username đã tồn tại: " + username, HttpStatus.CONFLICT);
        }
        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName().trim())
                .phone(request.getPhone())
                .staffCode(staffCodeGenerator.generateUniqueStaffCode())
                .role(request.getRole())
                .active(true)
                .build();
        return toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse updateUserRole(Long id, Role role) {
        User user = userRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với id: " + id));
        user.setRole(role);
        return toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse updateProfile(Long id, UpdateProfileRequest request) {
        User user = userRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với id: " + id));
        assertCanMutateUser(user);
        user.setFullName(request.getFullName().trim());
        user.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);
        return toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với id: " + id));
        user.setDeleted(true);
        user.setActive(false);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void changePassword(Long id, ChangePasswordRequest request) {
        User user = userRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với id: " + id));
        assertCanMutateUser(user);
        applyPasswordChange(user, request);
    }

    @Override
    public UserResponse getMyProfile(String username) {
        User user = userRepository.findByUsernameAndDeletedFalse(username.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng: " + username));
        return toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateMyProfile(String username, UpdateProfileRequest request) {
        User user = userRepository.findByUsernameAndDeletedFalse(username.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng: " + username));
        user.setFullName(request.getFullName().trim());
        user.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);
        return toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public void changeMyPassword(String username, ChangePasswordRequest request) {
        User user = userRepository.findByUsernameAndDeletedFalse(username.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng: " + username));
        applyPasswordChange(user, request);
    }

    private void applyPasswordChange(User user, ChangePasswordRequest request) {
        String otp = request.getOtp() != null ? request.getOtp().trim() : "";
        if (!otp.matches("\\d{6}")) {
            throw new BusinessException("Mã OTP phải gồm 6 chữ số", HttpStatus.BAD_REQUEST);
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("Mật khẩu cũ không đúng", HttpStatus.BAD_REQUEST);
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    private void assertCanMutateUser(User targetUser) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new BusinessException("Chưa xác thực người dùng", HttpStatus.UNAUTHORIZED);
        }
        boolean isManagerOrAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()) || "ROLE_MANAGER".equals(a.getAuthority()));
        boolean isOwner = targetUser.getUsername().equalsIgnoreCase(auth.getName());
        if (!isManagerOrAdmin && !isOwner) {
            throw new BusinessException("Bạn không có quyền thao tác tài khoản này", HttpStatus.FORBIDDEN);
        }
    }

    @Override
    @Transactional
    public UserResponse resetStaffCode(Long id) {
        User user = userRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với id: " + id));
        user.setStaffCode(staffCodeGenerator.generateUniqueStaffCode());
        return toResponse(userRepository.save(user));
    }

    private UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .staffCode(user.getStaffCode())
                .role(user.getRole())
                .roleLabel(user.getRole() != null ? user.getRole().getLabel() : null)
                .active(user.isActive())
                .build();
    }
}
