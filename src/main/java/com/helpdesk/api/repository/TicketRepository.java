package com.helpdesk.api.repository;

import com.helpdesk.api.entity.Ticket;
import com.helpdesk.api.entity.TicketCategory;
import com.helpdesk.api.entity.TicketPriority;
import com.helpdesk.api.entity.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query("""
            SELECT t FROM Ticket t
            LEFT JOIN t.assignedTo a
            WHERE (:status IS NULL OR t.status = :status)
              AND (:priority IS NULL OR t.priority = :priority)
              AND (:category IS NULL OR t.category = :category)
              AND (:assignedToId IS NULL OR a.id = :assignedToId)
            """)
    Page<Ticket> findWithFilters(
            @Param("status") TicketStatus status,
            @Param("priority") TicketPriority priority,
            @Param("category") TicketCategory category,
            @Param("assignedToId") Long assignedToId,
            Pageable pageable
    );

    long countByStatus(TicketStatus status);
    long countByPriority(TicketPriority priority);
    long countByCategory(TicketCategory category);
    long countByAssignedToIsNull();
}
