package com.helpdesk.api.dto;

import com.helpdesk.api.entity.Role;
import com.helpdesk.api.entity.User;
import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        String department,
        Role role,
        LocalDateTime createdAt
) {
    public static UserResponse fromEntity(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getDepartment(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
