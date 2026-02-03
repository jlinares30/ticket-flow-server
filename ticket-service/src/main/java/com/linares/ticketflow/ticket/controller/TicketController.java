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

    private final TicketService ticketService;

    @GetMapping("/all")
    public ResponseEntity<List<Ticket>> getAllTickets() {
        return ResponseEntity.ok(ticketService.getAllTickets());
    }

    @GetMapping("/by-user")
    public ResponseEntity<List<Ticket>> getAllTicketsByUserName(
            @RequestHeader(value = "X-User-Name") String username) {
        System.out.println("User: " + username);
        return ResponseEntity.ok(ticketService.getTicketsByUser(username));
    }

    @PostMapping("/create")
    public ResponseEntity<Ticket> create(@RequestBody Ticket ticket,
            @RequestHeader("X-User-Name") String username) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ticketService.createTicket(ticket, username));
    }

    @PutMapping("/{ticketId}/assign")
    public ResponseEntity<Ticket> assign(@PathVariable Long ticketId,
                                         @RequestParam String username) {
        return ResponseEntity.ok(ticketService.assignTicket(ticketId, username));
    }

    @PutMapping("/{id}/resolve")
    public ResponseEntity<Ticket> resolveTicket(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.resolveTicket(id));
    }

    @PostMapping("/{ticketId}/notes")
    public ResponseEntity<Ticket> addPrivateNote(
            @PathVariable Long ticketId,
            @RequestBody String note, // O un DTO si prefieres
            @RequestHeader("X-User-Name") String username) {
        // Aquí el Service debe validar si el usuario es ROLE_TECHNICIAN_PREMIUM
        return ResponseEntity.ok(ticketService.addPrivateNote(ticketId, note, username));
    }

    @GetMapping("/assigned")
    public ResponseEntity<List<Ticket>> getAssignedTickets(
            @RequestHeader("X-User-Name") String technicianUsername) {
        // Esto es vital para el Dashboard del Técnico
        return ResponseEntity.ok(ticketService.getTicketsByTechnician(technicianUsername));
    }

    @PutMapping("/next-urgent")
    public ResponseEntity<Ticket> assignNextUrgent(
            @RequestHeader("X-User-Name") String technicianUsername) {
        // El Service busca el ticket de mayor prioridad (HIGH/CRITICAL) que esté OPEN
        return ResponseEntity.ok(ticketService.assignNextPriorityTicket(technicianUsername));
    }

    @PostMapping("/{ticketId}/comments")
    public ResponseEntity<Ticket> addComment(
            @PathVariable Long ticketId,
            @RequestBody String comment,
            @RequestHeader("X-User-Name") String username) {
        // Permite que el cliente y técnico hablen de forma asíncrona
        return ResponseEntity.ok(ticketService.addComment(ticketId, comment, username));
    }
}