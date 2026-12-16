package com.example.testproject.repository;

// This file belongs to the com.example.testproject.repository package.

import com.example.testproject.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * TicketRepository is an application interface responsible for ticket repository.
 */
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByUserIdOrderByConcert_EventDateAsc(Long userId);

    Optional<Ticket> findByIdAndUserId(Long id, Long userId);
}
