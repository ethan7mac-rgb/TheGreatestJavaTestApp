package com.example.testproject.repository;

// This file belongs to the com.example.testproject.repository package.

import com.example.testproject.entity.TicketType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * TicketTypeRepository is an application interface responsible for ticket type repository.
 */
public interface TicketTypeRepository extends JpaRepository<TicketType, Long> {
    List<TicketType> findAllByOrderByPriceAsc();

    Optional<TicketType> findByNameIgnoreCase(String name);
}
