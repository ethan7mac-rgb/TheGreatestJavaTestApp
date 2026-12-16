package com.example.testproject.api;

// This file belongs to the com.example.testproject.api package.

import com.example.testproject.entity.Ticket;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A safe representation of a booking; password hashes and account fields never leave the server.
 */
public record TicketResponse(
        Long id,
        String concert,
        String performer,
        LocalDate eventDate,
        String ticketType,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal total,
        boolean cancellable) {

    // Copy public booking details from the entity without exposing its user or persistence relationships.
    // Implement the from operation.
    public static TicketResponse from(Ticket ticket) {
        // Read the tier price once and include it with the total calculated by the ticket entity.
        BigDecimal unitPrice = ticket.getTicketType().getPrice();
        return new TicketResponse(
                ticket.getId(),
                ticket.getConcert().getName(),
                ticket.getConcert().getPerformer().getName(),
                ticket.getConcert().getEventDate(),
                ticket.getTicketType().getName(),
                ticket.getQuantity(),
                unitPrice,
                ticket.getTotalPrice(),
                ticket.canCancel());
    }
}
