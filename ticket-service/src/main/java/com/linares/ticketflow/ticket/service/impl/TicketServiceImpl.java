package com.linares.ticketflow.ticket.service.impl;

import com.linares.ticketflow.ticket.entity.Ticket;
import com.linares.ticketflow.ticket.repository.TicketRepository;
import com.linares.ticketflow.ticket.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;

    @Override
    @Transactional
    public Ticket createTicket(Ticket ticket, String username) {
        // El username viene del header X-User-Name inyectado por el Gateway
        ticket.setCreatedBy(username);

        // La prioridad y descripción vienen en el body del objeto 'ticket'
        // El estado "OPEN" y la fecha se ponen solos gracias al @PrePersist en la Entity
        return ticketRepository.save(ticket);
    }

    @Override
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    @Override
    public List<Ticket> getTicketsByUser(String username) {
        return ticketRepository.findByCreatedBy(username);
    }

    @Override
    @Transactional
    public Ticket assignTicket(Long ticketId, String technicianName) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        ticket.setAssignedTo(technicianName);
        ticket.setStatus("IN_PROGRESS");

        return ticketRepository.save(ticket);
    }

    @Override
    @Transactional
    public Ticket resolveTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        ticket.setStatus("RESOLVED");

        return ticketRepository.save(ticket);
    }
}