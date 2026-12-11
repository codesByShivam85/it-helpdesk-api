package com.helpdesk.api.dto;

import com.helpdesk.api.entity.TicketComment;
import java.time.LocalDateTime;

public record CommentResponse(
        Long id,
        Long authorId,
        String authorName,
        String authorRole,
        String message,
        LocalDateTime createdAt
) {
    public static CommentResponse fromEntity(TicketComment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getAuthor().getId(),
                comment.getAuthor().getFullName(),
                comment.getAuthor().getRole().name(),
                comment.getMessage(),
                comment.getCreatedAt()
        );
    }
}
