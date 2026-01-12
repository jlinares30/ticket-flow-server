package com.linares.ticketflow.ticket.controller;

import com.linares.ticketflow.ticket.entity.Ticket;
import com.linares.ticketflow.ticket.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketRepository ticketRepository;

    @GetMapping("/all")
    public ResponseEntity<List<Ticket>> getAllTickets(
            @RequestHeader(value = "X-User-Name", required = false) String username) {
        System.out.println("User: " + username);
        return ResponseEntity.ok(ticketRepository.findAll());
    }

    @PostMapping("/create")
    public ResponseEntity<Ticket> createTicket(@RequestBody Ticket ticket) {
        // Devuelve 201 Created en lugar de 200 OK, lo cual es el estándar para creación
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketRepository.save(ticket));
    }
}