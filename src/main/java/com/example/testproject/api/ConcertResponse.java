package com.example.testproject.api;

// This file belongs to the com.example.testproject.api package.

import com.example.testproject.entity.Concert;

import java.time.LocalDate;

/**
 * Public concert data deliberately excludes persistence-specific entity details.
 * Sending this record instead of a Concert entity keeps the API response shape explicit
 * and avoids exposing database relationships that clients do not need.
 */
public record ConcertResponse(
        Long id,
        String name,
        String description,
        String performer,
        LocalDate eventDate) {

    // Flatten the related performer into a name and expose only the fields intended for API clients.
    // Implement the from operation.
    public static ConcertResponse from(Concert concert) {
        // The entity stores Performer as a related object, while API clients only need its display name.
        return new ConcertResponse(
                concert.getId(),
                concert.getName(),
                concert.getDescription(),
                concert.getPerformer().getName(),
                concert.getEventDate());
    }
}
