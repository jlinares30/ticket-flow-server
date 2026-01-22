package com.linares.ticketflow.ticket.controller;

import com.linares.ticketflow.ticket.entity.Ticket;
import com.linares.ticketflow.ticket.repository.TicketRepository;
import com.linares.ticketflow.ticket.service.TicketService;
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
    private final TicketService ticketService;


    @GetMapping("/all")
    public ResponseEntity<List<Ticket>> getAllTickets(
            @RequestHeader(value = "X-User-Name", required = false) String username) {
        System.out.println("User: " + username);
        return ResponseEntity.ok(ticketRepository.findAll());
    }

    @PostMapping("/create")
    public ResponseEntity<Ticket> create(@RequestBody Ticket ticket,
                                         @RequestHeader("X-User-Name") String username) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ticketService.createTicket(ticket, username));
    }

    @PutMapping("/{id}/assign")
    public ResponseEntity<Ticket> assign(@PathVariable Long id,
                                         @RequestParam String technician) {
        return ResponseEntity.ok(ticketService.assignTicket(id, technician));
    }

    @PutMapping("/{id}/resolve")
    public ResponseEntity<Ticket> resolveTicket(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.resolveTicket(id));
    }
}