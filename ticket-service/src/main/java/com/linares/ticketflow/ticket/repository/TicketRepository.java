package com.linares.ticketflow.ticket.repository;

import com.linares.ticketflow.ticket.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    // Basic CRUD methods are already included
}