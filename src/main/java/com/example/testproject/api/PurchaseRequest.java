package com.example.testproject.api;

// This file belongs to the com.example.testproject.api package.

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * JSON request for booking a ticket without accepting user IDs from the caller.
 */
public record PurchaseRequest(
        @NotNull @Positive Long concertId,
        @NotNull @Positive Long ticketTypeId,
        @Min(1) @Max(9) int quantity) {
}
