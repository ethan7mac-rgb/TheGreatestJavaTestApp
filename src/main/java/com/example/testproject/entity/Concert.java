package com.example.testproject.entity;

// This file belongs to the com.example.testproject.entity package.

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * A dated concert connected to one performer, mirroring the java-t2 schema.
 */
@Entity
@Table(name = "concert")
public class Concert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Stores id used by this class.
    private Long id;

    @Column(nullable = false, length = 140)
    // Stores name used by this class.
    private String name;

    @Column(length = 1500)
    // Stores description used by this class.
    private String description;

    // EAGER is intentional: the small catalogue needs the performer name in both views and API DTOs.
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "performer_id", nullable = false)
    // Stores performer used by this class.
    private Performer performer;

    @Column(name = "event_date", nullable = false)
    // Stores event date used by this class.
    private LocalDate eventDate;

    protected Concert() {
        // JPA constructor.
    }

    public Concert(String name, String description, Performer performer, LocalDate eventDate) {
        this.name = name;
        this.description = description;
        this.performer = performer;
        this.eventDate = eventDate;
    }

    // Return the requested value.
    public Long getId() {
        return id;
    }

    // Return the requested value.
    public String getName() {
        return name;
    }

    // Return the requested value.
    public String getDescription() {
        return description;
    }

    // Return the requested value.
    public Performer getPerformer() {
        return performer;
    }

    // Return the requested value.
    public LocalDate getEventDate() {
        return eventDate;
    }
}
