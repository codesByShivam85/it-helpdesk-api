package com.helpdesk.api.service;

import com.helpdesk.api.dto.*;
import com.helpdesk.api.entity.*;
import com.helpdesk.api.exception.BusinessRuleException;
import com.helpdesk.api.exception.ResourceNotFoundException;
import com.helpdesk.api.repository.TicketCommentRepository;
import com.helpdesk.api.repository.TicketRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TicketCommentRepository commentRepository;
    private final UserService userService;

    public TicketService(
            TicketRepository ticketRepository,
            TicketCommentRepository commentRepository,
            UserService userService) {
        this.ticketRepository = ticketRepository;
        this.commentRepository = commentRepository;
        this.userService = userService;
    }

    @Transactional
    public TicketResponse createTicket(CreateTicketRequest request) {
        User creator = userService.findEntityById(request.createdByUserId());

        Ticket ticket = new Ticket();
        ticket.setTicketCode(generateTicketCode());
        ticket.setTitle(request.title().trim());
        ticket.setDescription(request.description().trim());
        ticket.setCategory(request.category());
        ticket.setPriority(request.priority());
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setCreatedBy(creator);

        Ticket saved = ticketRepository.save(ticket);
        return TicketResponse.fromEntity(saved, true);
    }

    public Page<TicketResponse> getTickets(
            TicketStatus status,
            TicketPriority priority,
            TicketCategory category,
            Long assignedToId,
            int page,
            int size,
            String sortBy,
            String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        return ticketRepository
                .findWithFilters(status, priority, category, assignedToId, pageable)
                .map(ticket -> TicketResponse.fromEntity(ticket, false));
    }

    public TicketResponse getTicketById(Long ticketId) {
        Ticket ticket = findEntityById(ticketId);
        return TicketResponse.fromEntity(ticket, true);
    }

    @Transactional
    public TicketResponse assignTicket(Long ticketId, AssignTicketRequest request) {
        Ticket ticket = findEntityById(ticketId);

        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new BusinessRuleException("Cannot assign a CLOSED ticket. Reopen it first.");
        }

        User agent = userService.findEntityById(request.agentId());
        if (agent.getRole() == Role.EMPLOYEE) {
            throw new BusinessRuleException(
                    "Tickets can only be assigned to SUPPORT_AGENT or ADMIN users.");
        }

        ticket.setAssignedTo(agent);
        if (ticket.getStatus() == TicketStatus.OPEN) {
            ticket.setStatus(TicketStatus.IN_PROGRESS);
        }

        return TicketResponse.fromEntity(ticketRepository.save(ticket), true);
    }

    @Transactional
    public TicketResponse updateTicketStatus(Long ticketId, UpdateTicketStatusRequest request) {
        Ticket ticket = findEntityById(ticketId);
        TicketStatus newStatus = request.status();

        if (ticket.getStatus() == TicketStatus.CLOSED && newStatus != TicketStatus.OPEN) {
            throw new BusinessRuleException(
                    "A CLOSED ticket can only be transitioned back to OPEN.");
        }

        if (newStatus == TicketStatus.RESOLVED && ticket.getAssignedTo() == null) {
            throw new BusinessRuleException(
                    "Cannot mark an unassigned ticket as RESOLVED. Assign a support agent first.");
        }

        ticket.setStatus(newStatus);
        return TicketResponse.fromEntity(ticketRepository.save(ticket), true);
    }

    @Transactional
    public CommentResponse addComment(Long ticketId, AddCommentRequest request) {
        Ticket ticket = findEntityById(ticketId);
        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new BusinessRuleException("Cannot add comments to a CLOSED ticket.");
        }

        User author = userService.findEntityById(request.authorId());
        TicketComment comment = new TicketComment(ticket, author, request.message().trim());
        TicketComment saved = commentRepository.save(comment);
        return CommentResponse.fromEntity(saved);
    }

    @Transactional
    public void deleteTicket(Long ticketId) {
        Ticket ticket = findEntityById(ticketId);
        ticketRepository.delete(ticket);
    }

    public DashboardStatsResponse getDashboardStats() {
        long total = ticketRepository.count();
        long unassigned = ticketRepository.countByAssignedToIsNull();

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (TicketStatus status : TicketStatus.values()) {
            byStatus.put(status.name(), ticketRepository.countByStatus(status));
        }

        Map<String, Long> byPriority = new LinkedHashMap<>();
        for (TicketPriority priority : TicketPriority.values()) {
            byPriority.put(priority.name(), ticketRepository.countByPriority(priority));
        }

        Map<String, Long> byCategory = new LinkedHashMap<>();
        for (TicketCategory category : TicketCategory.values()) {
            byCategory.put(category.name(), ticketRepository.countByCategory(category));
        }

        return new DashboardStatsResponse(total, unassigned, byStatus, byPriority, byCategory);
    }

    private Ticket findEntityById(Long ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with ID: " + ticketId));
    }

    private String generateTicketCode() {
        String randomSuffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "TKT-" + randomSuffix;
    }
}
