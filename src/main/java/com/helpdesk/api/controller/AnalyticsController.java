package com.helpdesk.api.controller;

import com.helpdesk.api.dto.DashboardStatsResponse;
import com.helpdesk.api.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
@Tag(name = "Analytics", description = "Dashboard summary metrics for IT Operations")
public class AnalyticsController {

    private final TicketService ticketService;

    public AnalyticsController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/summary")
    @Operation(summary = "Get aggregated ticket counts by status, priority, and category")
    public ResponseEntity<DashboardStatsResponse> getDashboardSummary() {
        return ResponseEntity.ok(ticketService.getDashboardStats());
    }
}
