package com.linares.ticketflow.ticket.service;

import com.linares.ticketflow.ticket.entity.Ticket;

import java.util.List;

public interface TicketService {
    Ticket createTicket(Ticket ticket, String username);
    Ticket assignTicket(Long ticketId, String technicianName);
    Ticket resolveTicket(Long ticketId);
    List<Ticket> getAllTickets();
    List<Ticket> getTicketsByUser(String username);
}
