package com.learning.backend.auth.dto;

import com.learning.backend.auth.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserFilterRequest {
    private String keyword;
    private Role role;
    private Boolean active;
}
