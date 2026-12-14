package com.learning.backend.auth.service.impl;

import com.learning.backend.auth.dto.UserFilterRequest;
import com.learning.backend.auth.dto.UserResponse;
import com.learning.backend.auth.entity.User;
import com.learning.backend.auth.repository.UserRepository;
import com.learning.backend.auth.repository.UserSpecification;
import com.learning.backend.auth.service.UserService;
import com.learning.backend.common.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    // TODO 3: Implement `searchUsers(UserFilterRequest filter, Pageable pageable)`
    // tại đây

    private UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .role(user.getRole())
                .roleLabel(user.getRole() != null ? user.getRole().getLabel() : null)
                .active(user.isActive())
                .build();
    }

    @Override
    public PageResponse<UserResponse> searchUsers(UserFilterRequest filter, Pageable pageable) {
        Specification<User> spec = UserSpecification.filter(filter);
        Page<UserResponse> page = userRepository.findAll(spec, pageable).map(this::toResponse);
        return PageResponse.from(page);
    }
}
