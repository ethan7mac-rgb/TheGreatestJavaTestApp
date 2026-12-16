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
import java.util.Locale;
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
        // Filtering the small teaching-project catalogue in memory also lets a
        // single search term match either the concert or its performer.
        String term = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        return concertRepository.findByEventDateAfterOrderByEventDateAsc(LocalDate.now())
                .stream()
                .filter(concert -> term.isEmpty()
                        || concert.getName().toLowerCase(Locale.ROOT).contains(term)
                        || concert.getPerformer().getName().toLowerCase(Locale.ROOT).contains(term))
                .toList();
    }

    // Return the requested value.
    public Concert getUpcomingConcert(Long id) {
        return concertRepository.findById(id)
                .filter(concert -> concert.getEventDate().isAfter(LocalDate.now()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "That concert is missing or is no longer available for purchase."));
    }

    // Return the requested value.
    public List<TicketType> getTicketTypes() {
        return ticketTypeRepository.findAllByOrderByPriceAsc();
    }

    // Return the requested value.
    public Optional<BigDecimal> getStartingPrice() {
        return getTicketTypes().stream()
                .map(TicketType::getPrice)
                .min(BigDecimal::compareTo);
    }
}
