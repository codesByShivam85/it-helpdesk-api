package com.helpdesk.api.dto;

import com.helpdesk.api.entity.TicketStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTicketStatusRequest(
        @NotNull(message = "status is required (OPEN, IN_PROGRESS, RESOLVED, CLOSED)")
        TicketStatus status
) {}
