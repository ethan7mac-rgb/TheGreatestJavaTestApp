package com.example.testproject.api;

// This file belongs to the com.example.testproject.api package.

import com.example.testproject.entity.Concert;

import java.time.LocalDate;

/**
 * Public concert data deliberately excludes persistence-specific entity details.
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
        return new ConcertResponse(
                concert.getId(),
                concert.getName(),
                concert.getDescription(),
                concert.getPerformer().getName(),
                concert.getEventDate());
    }
}
