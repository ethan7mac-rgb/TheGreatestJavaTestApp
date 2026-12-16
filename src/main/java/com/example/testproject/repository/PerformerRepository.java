package com.example.testproject.repository;

// This file belongs to the com.example.testproject.repository package.

import com.example.testproject.entity.Performer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * PerformerRepository is an application interface responsible for performer repository.
 */
public interface PerformerRepository extends JpaRepository<Performer, Long> {
    Optional<Performer> findByNameIgnoreCase(String name);
}
