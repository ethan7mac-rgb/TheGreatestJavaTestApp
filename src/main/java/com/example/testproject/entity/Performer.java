package com.example.testproject.entity;

// This file belongs to the com.example.testproject.entity package.

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * An artist or group that performs at a concert.
 */
@Entity
@Table(name = "performer")
public class Performer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Stores id used by this class.
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    // Stores name used by this class.
    private String name;

    protected Performer() {
        // JPA needs a no-argument constructor when it rebuilds rows from the database.
    }

    public Performer(String name) {
        this.name = name;
    }

    // Return the requested value.
    public Long getId() {
        return id;
    }

    // Return the requested value.
    public String getName() {
        return name;
    }
}
