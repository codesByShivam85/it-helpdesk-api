package com.helpdesk.api.service;

import com.helpdesk.api.dto.AssignTicketRequest;
import com.helpdesk.api.dto.CreateTicketRequest;
import com.helpdesk.api.dto.TicketResponse;
import com.helpdesk.api.dto.UpdateTicketStatusRequest;
import com.helpdesk.api.entity.*;
import com.helpdesk.api.exception.BusinessRuleException;
import com.helpdesk.api.repository.TicketCommentRepository;
import com.helpdesk.api.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private TicketCommentRepository commentRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private TicketService ticketService;

    private User employee;
    private User supportAgent;
    private Ticket sampleTicket;

    @BeforeEach
    void setUp() {
        employee = new User("Test Employee", "emp@company.com", "Engineering", Role.EMPLOYEE);
        employee.setId(1L);

        supportAgent = new User("Test Agent", "agent@company.com", "IT Support", Role.SUPPORT_AGENT);
        supportAgent.setId(2L);

        sampleTicket = new Ticket();
        sampleTicket.setId(10L);
        sampleTicket.setTicketCode("TKT-TEST01");
        sampleTicket.setTitle("WiFi not working");
        sampleTicket.setDescription("Cannot connect to office WiFi on 3rd floor.");
        sampleTicket.setCategory(TicketCategory.NETWORK);
        sampleTicket.setPriority(TicketPriority.HIGH);
        sampleTicket.setStatus(TicketStatus.OPEN);
        sampleTicket.setCreatedBy(employee);
    }

    @Test
    void shouldCreateTicketSuccessfully() {
        CreateTicketRequest req = new CreateTicketRequest(
                "WiFi not working",
                "Cannot connect to office WiFi on 3rd floor.",
                TicketCategory.NETWORK,
                TicketPriority.HIGH,
                1L
        );

        when(userService.findEntityById(1L)).thenReturn(employee);
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(inv -> {
            Ticket saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        TicketResponse response = ticketService.createTicket(req);

        assertNotNull(response);
        assertEquals(TicketStatus.OPEN, response.status());
        assertTrue(response.ticketCode().startsWith("TKT-"));
        assertEquals("Test Employee", response.createdBy().fullName());
    }

    @Test
    void shouldRejectAssigningTicketToRegularEmployee() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));
        when(userService.findEntityById(1L)).thenReturn(employee);

        assertThrows(
                BusinessRuleException.class,
                () -> ticketService.assignTicket(10L, new AssignTicketRequest(1L))
        );
    }

    @Test
    void shouldTransitionOpenTicketToInProgressWhenAssigned() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));
        when(userService.findEntityById(2L)).thenReturn(supportAgent);
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(inv -> inv.getArgument(0));

        TicketResponse response = ticketService.assignTicket(10L, new AssignTicketRequest(2L));

        assertEquals(TicketStatus.IN_PROGRESS, response.status());
        assertNotNull(response.assignedTo());
        assertEquals("Test Agent", response.assignedTo().fullName());
    }

    @Test
    void shouldRejectResolvingUnassignedTicket() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));

        assertThrows(
                BusinessRuleException.class,
                () -> ticketService.updateTicketStatus(10L, new UpdateTicketStatusRequest(TicketStatus.RESOLVED))
        );
    }
}
