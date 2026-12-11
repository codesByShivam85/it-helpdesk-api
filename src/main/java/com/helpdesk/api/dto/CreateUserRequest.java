package com.helpdesk.api.dto;

import com.helpdesk.api.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Please provide a valid email address")
        String email,

        @NotBlank(message = "Department is required")
        @Size(max = 80, message = "Department must not exceed 80 characters")
        String department,

        @NotNull(message = "Role is required (EMPLOYEE, SUPPORT_AGENT, or ADMIN)")
        Role role
) {}
