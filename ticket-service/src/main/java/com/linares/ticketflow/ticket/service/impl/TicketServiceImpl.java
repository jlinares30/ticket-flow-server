package com.linares.ticketflow.ticket.service.impl;

import com.linares.ticketflow.ticket.entity.Ticket;
import com.linares.ticketflow.ticket.repository.TicketRepository;
import com.linares.ticketflow.ticket.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final RestTemplate restTemplate;

    @Value("${NOTIFICATION_SERVICE_URL:http://localhost:8085/api/v1/notifications/send/}")
    private String notificationBaseUrl;

    @Override
    @Transactional
    public Ticket createTicket(Ticket ticket, String username) {
        ticket.setCreatedBy(username);
        // La prioridad viene del frontend (BASIC = LOW/NORMAL, PREMIUM = HIGH)
        return ticketRepository.save(ticket);
    }

    // --- FUNCIONES PARA EL TÉCNICO ---

    @Override
    @Transactional
    public Ticket assignTicket(Long ticketId, String technicianName) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        ticket.setAssignedTo(technicianName);
        ticket.setStatus("IN_PROGRESS");
        Ticket savedTicket = ticketRepository.save(ticket);

        // 2. Notificar al Cliente (Creador del ticket)
        try {
            String url = notificationBaseUrl + ticket.getCreatedBy();
            String message = "📌 Tu ticket #" + ticketId + " ha sido asignado al técnico: " + technicianName;

            // Enviamos la petición al microservicio de notificaciones
            restTemplate.postForEntity(url, message, String.class);
        } catch (Exception e) {
            // Logueamos el error pero no bloqueamos la transacción del ticket
            System.err.println("Error enviando notificación: " + e.getMessage());
        }

        return savedTicket;
    }

    @Override
    @Transactional
    public Ticket addPrivateNote(Long ticketId, String note, String username) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        // Seguridad: Solo el técnico asignado puede añadir notas privadas
        if (ticket.getAssignedTo() == null || !ticket.getAssignedTo().equals(username)) {
            throw new RuntimeException("No tienes permiso para añadir notas en este ticket");
        }

        ticket.setPrivateNote(note); // Asumiendo que tienes este campo en tu Entity
        return ticketRepository.save(ticket);
    }

    @Override
    @Transactional
    public Ticket assignNextPriorityTicket(String technicianName) {
        // Lógica Premium: Busca el ticket más antiguo que sea HIGH priority y esté OPEN
        return ticketRepository.findAll().stream()
                .filter(t -> "OPEN".equals(t.getStatus()))
                .filter(t -> "HIGH".equals(t.getPriority()) || "CRITICAL".equals(t.getPriority()))
                .findFirst()
                .map(t -> {
                    t.setAssignedTo(technicianName);
                    t.setStatus("IN_PROGRESS");
                    return ticketRepository.save(t);
                })
                .orElseThrow(() -> new RuntimeException("No hay tickets prioritarios pendientes"));
    }

    // --- CONSULTAS ---

    @Override
    public List<Ticket> getTicketsByTechnician(String username) {
        return ticketRepository.findByAssignedTo(username);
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
    public Ticket resolveTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));
        ticket.setStatus("RESOLVED");
        return ticketRepository.save(ticket);
    }

    @Override
    @Transactional
    public Ticket addComment(Long ticketId, String comment, String username) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        // 1. Formateamos el nuevo comentario con fecha y autor
        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String newEntry = String.format("[%s] %s: %s\n", timestamp, username, comment);

        // 2. Lo concatenamos al historial existente (asegúrate de tener este campo en tu Entity)
        String currentComments = ticket.getComments() != null ? ticket.getComments() : "";
        ticket.setComments(currentComments + newEntry);

        // 3. Persistimos los cambios
        return ticketRepository.save(ticket);
    }
}