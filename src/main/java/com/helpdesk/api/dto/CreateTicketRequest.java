package com.helpdesk.api.dto;

import com.helpdesk.api.entity.TicketCategory;
import com.helpdesk.api.entity.TicketPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
        @NotBlank(message = "Title is required")
        @Size(min = 5, max = 150, message = "Title must be between 5 and 150 characters")
        String title,

        @NotBlank(message = "Description is required")
        @Size(min = 10, max = 2000, message = "Description must be between 10 and 2000 characters")
        String description,

        @NotNull(message = "Category is required (HARDWARE, SOFTWARE, NETWORK, ACCESS_REQUEST)")
        TicketCategory category,

        @NotNull(message = "Priority is required (LOW, MEDIUM, HIGH, CRITICAL)")
        TicketPriority priority,

        @NotNull(message = "createdByUserId is required")
        Long createdByUserId
) {}
