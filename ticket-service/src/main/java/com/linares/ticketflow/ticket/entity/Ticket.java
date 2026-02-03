package com.linares.ticketflow.ticket.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title; // Ej: "Mi laptop no enciende"

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description; // Detalle del problema

    @Column(name = "private_note", columnDefinition = "TEXT")
    private String privateNote;

    @Column(columnDefinition = "TEXT")
    private String comments;

    @Column(nullable = false)
    private String priority; // LOW, MEDIUM, HIGH, CRITICAL

    @Column(nullable = false)
    private String status; // OPEN, IN_PROGRESS, RESOLVED, CLOSED

    // Identificadores de usuario (vienen del Header X-User-Name del Gateway)
    @Column(nullable = false)
    private String createdBy; // Quién reporta el error

    private String assignedTo; // Técnico asignado (puede ser nulo al inicio)

    // Auditoría (Para saber cuánto tarda en resolverse)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.status = "OPEN"; // Todo ticket nace abierto
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}