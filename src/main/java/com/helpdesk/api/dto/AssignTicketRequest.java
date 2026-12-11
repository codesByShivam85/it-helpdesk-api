package com.helpdesk.api.dto;

import jakarta.validation.constraints.NotNull;

public record AssignTicketRequest(
        @NotNull(message = "agentId is required")
        Long agentId
) {}
