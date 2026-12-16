package com.example.testproject.repository;

// This file belongs to the com.example.testproject.repository package.

import com.example.testproject.entity.Concert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * ConcertRepository is an application interface responsible for concert repository.
 */
public interface ConcertRepository extends JpaRepository<Concert, Long> {
    List<Concert> findByEventDateAfterOrderByEventDateAsc(LocalDate date);

    Optional<Concert> findByNameIgnoreCase(String name);
}
