package com.helpdesk.api.dto;

import java.util.Map;

public record DashboardStatsResponse(
        long totalTickets,
        long unassignedTickets,
        Map<String, Long> countByStatus,
        Map<String, Long> countByPriority,
        Map<String, Long> countByCategory
) {}
