package com.helpdesk.api.config;

import com.helpdesk.api.entity.*;
import com.helpdesk.api.repository.TicketCommentRepository;
import com.helpdesk.api.repository.TicketRepository;
import com.helpdesk.api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final TicketCommentRepository commentRepository;

    public DataInitializer(
            UserRepository userRepository,
            TicketRepository ticketRepository,
            TicketCommentRepository commentRepository) {
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
        this.commentRepository = commentRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User emp1 = userRepository.save(new User("Aarav Sharma", "aarav.sharma@company.com", "Engineering", Role.EMPLOYEE));
        User emp2 = userRepository.save(new User("Priya Verma", "priya.verma@company.com", "Finance", Role.EMPLOYEE));
        User agent1 = userRepository.save(new User("Rohan Mehta", "rohan.mehta@company.com", "IT Support", Role.SUPPORT_AGENT));
        User admin = userRepository.save(new User("Neha Kapoor", "neha.kapoor@company.com", "IT Operations", Role.ADMIN));

        Ticket t1 = new Ticket();
        t1.setTicketCode("TKT-1001");
        t1.setTitle("VPN connection dropping frequently on Windows 11");
        t1.setDescription("Corporate VPN disconnects every 15 minutes when working from home on broadband.");
        t1.setCategory(TicketCategory.NETWORK);
        t1.setPriority(TicketPriority.HIGH);
        t1.setStatus(TicketStatus.IN_PROGRESS);
        t1.setCreatedBy(emp1);
        t1.setAssignedTo(agent1);

        Ticket t2 = new Ticket();
        t2.setTicketCode("TKT-1002");
        t2.setTitle("Request IntelliJ IDEA Ultimate license activation");
        t2.setDescription("Need JetBrains license assigned to my corporate email for backend microservice development.");
        t2.setCategory(TicketCategory.SOFTWARE);
        t2.setPriority(TicketPriority.MEDIUM);
        t2.setStatus(TicketStatus.OPEN);
        t2.setCreatedBy(emp1);

        Ticket t3 = new Ticket();
        t3.setTicketCode("TKT-1003");
        t3.setTitle("Laptop battery draining rapidly");
        t3.setDescription("Battery drops from 100% to 15% within 45 minutes during video calls. Requesting diagnostic check.");
        t3.setCategory(TicketCategory.HARDWARE);
        t3.setPriority(TicketPriority.MEDIUM);
        t3.setStatus(TicketStatus.RESOLVED);
        t3.setCreatedBy(emp2);
        t3.setAssignedTo(agent1);

        Ticket t4 = new Ticket();
        t4.setTicketCode("TKT-1004");
        t4.setTitle("Production read-only DB access for Q3 audit");
        t4.setDescription("Need temporary read-only access to reporting database for financial reconciliation.");
        t4.setCategory(TicketCategory.ACCESS_REQUEST);
        t4.setPriority(TicketPriority.CRITICAL);
        t4.setStatus(TicketStatus.OPEN);
        t4.setCreatedBy(emp2);
        t4.setAssignedTo(admin);

        ticketRepository.saveAll(List.of(t1, t2, t3, t4));

        commentRepository.saveAll(List.of(
                new TicketComment(t1, agent1, "Investigating VPN gateway logs. Please share your client version."),
                new TicketComment(t1, emp1, "Using AnyConnect v5.1.2 on Windows 11."),
                new TicketComment(t3, agent1, "Replaced faulty battery cell and verified charging cycle.")
        ));
    }
}
