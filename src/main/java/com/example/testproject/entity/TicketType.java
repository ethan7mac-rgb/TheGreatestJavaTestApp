package com.example.testproject.entity;

// This file belongs to the com.example.testproject.entity package.

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * A purchasable price tier, such as Standard, Premium, or VIP.
 */
@Entity
@Table(name = "ticket_type")
public class TicketType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Stores id used by this class.
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    // Stores name used by this class.
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    // Stores price used by this class.
    private BigDecimal price;

    protected TicketType() {
        // JPA constructor.
    }

    public TicketType(String name, BigDecimal price) {
        this.name = name;
        this.price = price;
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
    public BigDecimal getPrice() {
        return price;
    }
}
