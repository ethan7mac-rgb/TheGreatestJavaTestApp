package com.example.testproject.service;

// This file belongs to the com.example.testproject.service package.

import com.example.testproject.entity.Concert;
import com.example.testproject.entity.TicketType;
import com.example.testproject.repository.ConcertRepository;
import com.example.testproject.repository.TicketTypeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Queries the event catalogue and applies the same "future concerts only" rule
 * used by the original T2 home page.
 */
/**
 * ConcertService is an application class responsible for concert service.
 */
@Service
public class ConcertService {

    // Stores concert repository used by this class.
    private final ConcertRepository concertRepository;
    // Stores ticket type repository used by this class.
    private final TicketTypeRepository ticketTypeRepository;

    public ConcertService(
            ConcertRepository concertRepository,
            TicketTypeRepository ticketTypeRepository) {
        this.concertRepository = concertRepository;
        this.ticketTypeRepository = ticketTypeRepository;
    }

    // Return the requested value.
    public List<Concert> getUpcomingConcerts(String search) {
        // Check the name and performer for a simple text search.
        String term = "";
        if (search != null) {
            term = search.trim().toLowerCase();
        }

        List<Concert> upcoming = concertRepository
                .findByEventDateAfterOrderByEventDateAsc(LocalDate.now());
        List<Concert> matches = new java.util.ArrayList<>();

        for (Concert concert : upcoming) {
            // An empty search shows every future concert; otherwise either name may match.
            boolean concertMatches = term.isEmpty()
                    || concert.getName().toLowerCase().contains(term)
                    || concert.getPerformer().getName().toLowerCase().contains(term);
            if (concertMatches) {
                matches.add(concert);
            }
        }
        return matches;
    }

    // Return the requested value.
    public Concert getUpcomingConcert(Long id) {
        // An existing concert is still unavailable for purchase once its date is today or earlier.
        if (concertRepository.findById(id).isPresent()) {
            Concert concert = concertRepository.findById(id).get();
            if (concert.getEventDate().isAfter(LocalDate.now())) {
                return concert;
            }
        }
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "That concert is missing or is no longer available for purchase.");
    }

    // Return the requested value.
    public List<TicketType> getTicketTypes() {
        return ticketTypeRepository.findAllByOrderByPriceAsc();
    }

    // Return the requested value.
    public Optional<BigDecimal> getStartingPrice() {
        BigDecimal lowestPrice = null;
        for (TicketType ticketType : getTicketTypes()) {
            // Keep the smallest price seen so far; null means the list has no price yet.
            if (lowestPrice == null || ticketType.getPrice().compareTo(lowestPrice) < 0) {
                lowestPrice = ticketType.getPrice();
            }
        }
        if (lowestPrice == null) {
            return Optional.empty();
        }
        return Optional.of(lowestPrice);
    }
}
