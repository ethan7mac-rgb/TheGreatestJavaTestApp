package com.example.testproject.form;

// This file belongs to the com.example.testproject.form package.

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * The browser may choose a valid ticket tier and a small bounded quantity only.
 */
public class PurchaseForm {

    @NotNull(message = "Choose a ticket type.")
    @Positive(message = "Choose a valid ticket type.")
    // Stores ticket type id used by this class.
    private Long ticketTypeId;

    @Min(value = 1, message = "Buy at least one ticket.")
    @Max(value = 9, message = "A single booking can contain at most 9 tickets.")
    // Stores quantity used by this class.
    private int quantity = 1;

    // Return the requested value.
    public Long getTicketTypeId() {
        return ticketTypeId;
    }

    // Update this object's value.
    public void setTicketTypeId(Long ticketTypeId) {
        this.ticketTypeId = ticketTypeId;
    }

    // Return the requested value.
    public int getQuantity() {
        return quantity;
    }

    // Update this object's value.
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
