package com.linares.ticketflow.ticket.repository;

import com.linares.ticketflow.ticket.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    // Basic CRUD methods are already included

    @Override
    Optional<Ticket> findById(Long aLong);
    List<Ticket> findByAssignedTo(String username);
    List<Ticket> findByCreatedBy(String username);
    Optional<Ticket> findFirstByStatusAndPriorityInOrderByIdAsc(String status, List<String> priorities);
}