package com.helpdesk.api.dto;

import com.helpdesk.api.entity.Ticket;
import com.helpdesk.api.entity.TicketCategory;
import com.helpdesk.api.entity.TicketPriority;
import com.helpdesk.api.entity.TicketStatus;
import java.time.LocalDateTime;
import java.util.List;

public record TicketResponse(
        Long id,
        String ticketCode,
        String title,
        String description,
        TicketCategory category,
        TicketPriority priority,
        TicketStatus status,
        UserSummary createdBy,
        UserSummary assignedTo,
        List<CommentResponse> comments,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record UserSummary(Long id, String fullName, String email, String role) {}

    public static TicketResponse fromEntity(Ticket ticket, boolean includeComments) {
        UserSummary creator = new UserSummary(
                ticket.getCreatedBy().getId(),
                ticket.getCreatedBy().getFullName(),
                ticket.getCreatedBy().getEmail(),
                ticket.getCreatedBy().getRole().name()
        );

        UserSummary assignee = ticket.getAssignedTo() != null
                ? new UserSummary(
                        ticket.getAssignedTo().getId(),
                        ticket.getAssignedTo().getFullName(),
                        ticket.getAssignedTo().getEmail(),
                        ticket.getAssignedTo().getRole().name())
                : null;

        List<CommentResponse> commentList = includeComments
                ? ticket.getComments().stream().map(CommentResponse::fromEntity).toList()
                : List.of();

        return new TicketResponse(
                ticket.getId(),
                ticket.getTicketCode(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getCategory(),
                ticket.getPriority(),
                ticket.getStatus(),
                creator,
                assignee,
                commentList,
                ticket.getCreatedAt(),
                ticket.getUpdatedAt()
        );
    }
}
