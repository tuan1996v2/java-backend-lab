package com.learning.backend.auth.service;

import com.learning.backend.auth.dto.ChangePasswordRequest;
import com.learning.backend.auth.dto.CreateStaffRequest;
import com.learning.backend.auth.dto.RoleResponse;
import com.learning.backend.auth.dto.UpdateProfileRequest;
import com.learning.backend.auth.dto.UserFilterRequest;
import com.learning.backend.auth.dto.UserResponse;
import com.learning.backend.auth.entity.Role;
import com.learning.backend.common.dto.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {

    PageResponse<UserResponse> searchUsers(UserFilterRequest filter, Pageable pageable);

    List<RoleResponse> getRoles();

    UserResponse createUser(CreateStaffRequest request);

    UserResponse updateUserRole(Long id, Role role);

    UserResponse updateProfile(Long id, UpdateProfileRequest request);

    void deleteUser(Long id);

    void changePassword(Long id, ChangePasswordRequest request);

    UserResponse getMyProfile(String username);

    UserResponse updateMyProfile(String username, UpdateProfileRequest request);

    void changeMyPassword(String username, ChangePasswordRequest request);

    UserResponse resetStaffCode(Long id);
}
