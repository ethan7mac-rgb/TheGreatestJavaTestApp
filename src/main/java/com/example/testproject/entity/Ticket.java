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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * A booking owned by one account for a concert and ticket-price tier.
 */
@Entity
@Table(name = "ticket")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Stores id used by this class.
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    // Stores user used by this class.
    private UserAccount user;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "concert_id", nullable = false)
    // Stores concert used by this class.
    private Concert concert;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "ticket_type_id", nullable = false)
    // Stores ticket type used by this class.
    private TicketType ticketType;

    // Keep the quantity bound in the entity as well as in request DTOs, so invalid
    // values cannot slip in through a different code path.
    @Min(1)
    @Max(9)
    @Column(nullable = false)
    // Stores quantity used by this class.
    private int quantity = 1;

    @Column(name = "purchase_date", nullable = false)
    // Stores purchase date used by this class.
    private LocalDateTime purchaseDate;

    protected Ticket() {
        // JPA constructor.
    }

    public Ticket(UserAccount user, Concert concert, TicketType ticketType, int quantity) {
        this.user = user;
        this.concert = concert;
        this.ticketType = ticketType;
        this.quantity = quantity;
    }

    @PrePersist
    void setPurchaseDateIfMissing() {
        // This lifecycle hook also covers tickets created outside the booking service.
        if (purchaseDate == null) {
            purchaseDate = LocalDateTime.now();
        }
    }

    /**
     * Tickets are cancellable only before the event date; a ticket for today is
     * deliberately treated as non-cancellable, matching the original T2 rule.
     */
    // Report whether this operation is currently allowed.
    public boolean canCancel() {
        return concert != null
                && concert.getEventDate() != null
                && concert.getEventDate().isAfter(LocalDate.now());
    }

    /**
     * Computes the current booking total from the selected tier and quantity.
     */
    public BigDecimal getTotalPrice() {
        return ticketType.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    // Return the requested value.
    public Long getId() {
        return id;
    }

    // Return the requested value.
    public UserAccount getUser() {
        return user;
    }

    // Return the requested value.
    public Concert getConcert() {
        return concert;
    }

    // Return the requested value.
    public TicketType getTicketType() {
        return ticketType;
    }

    // Return the requested value.
    public int getQuantity() {
        return quantity;
    }

    // Return the requested value.
    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }
}
