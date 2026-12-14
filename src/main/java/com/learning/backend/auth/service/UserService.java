package com.learning.backend.auth.service;

import com.learning.backend.auth.dto.UserFilterRequest;
import com.learning.backend.auth.dto.UserResponse;
import com.learning.backend.common.dto.PageResponse;
import org.springframework.data.domain.Pageable;

public interface UserService {

    // TODO 2: Khai báo `PageResponse<UserResponse> searchUsers(UserFilterRequest filter, Pageable pageable);`
    PageResponse<UserResponse> searchUsers(UserFilterRequest filter, Pageable pageable);
}
