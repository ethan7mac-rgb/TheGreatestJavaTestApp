package com.example.testproject.service;

// This file belongs to the com.example.testproject.service package.

import com.example.testproject.entity.Concert;
import com.example.testproject.entity.Ticket;
import com.example.testproject.entity.TicketType;
import com.example.testproject.entity.UserAccount;
import com.example.testproject.repository.ConcertRepository;
import com.example.testproject.repository.TicketRepository;
import com.example.testproject.repository.TicketTypeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

/**
 * Enforces booking and cancellation rules once for both the browser and REST API.
 */
@Service
public class BookingService {

    // Stores ticket repository used by this class.
    private final TicketRepository ticketRepository;
    // Stores concert repository used by this class.
    private final ConcertRepository concertRepository;
    // Stores ticket type repository used by this class.
    private final TicketTypeRepository ticketTypeRepository;

    public BookingService(
            TicketRepository ticketRepository,
            ConcertRepository concertRepository,
            TicketTypeRepository ticketTypeRepository) {
        this.ticketRepository = ticketRepository;
        this.concertRepository = concertRepository;
        this.ticketTypeRepository = ticketTypeRepository;
    }

    @Transactional(readOnly = true)
    // Return the requested value.
    public List<Ticket> getTickets(UserAccount account) {
        return ticketRepository.findByUserIdOrderByConcert_EventDateAsc(account.getId());
    }

    @Transactional
    // Validate and create a new ticket purchase.
    public Ticket purchase(UserAccount account, Long concertId, Long ticketTypeId, int quantity) {
        // Re-check all client-controlled values in the service, even when the
        // web/API layer has already performed Bean Validation.
        if (quantity < 1 || quantity > 9) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose between 1 and 9 tickets.");
        }

        // The concert must both exist and still be in the future to be bookable.
        if (concertRepository.findById(concertId).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "That future concert could not be found.");
        }
        Concert concert = concertRepository.findById(concertId).get();
        if (!concert.getEventDate().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "That future concert could not be found.");
        }

        if (ticketTypeRepository.findById(ticketTypeId).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Choose an available ticket type.");
        }
        TicketType ticketType = ticketTypeRepository.findById(ticketTypeId).get();

        // Save one ticket record containing the purchaser, event, selected price tier, and quantity.
        return ticketRepository.save(new Ticket(account, concert, ticketType, quantity));
    }

    @Transactional
    // Cancel the requested booking if it belongs to the current account.
    public void cancel(UserAccount account, Long ticketId) {
        // Find by both identifiers so changing a URL cannot cancel another user's ticket.
        if (ticketRepository.findByIdAndUserId(ticketId, account.getId()).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "That ticket was not found in your account.");
        }
        Ticket ticket = ticketRepository.findByIdAndUserId(ticketId, account.getId()).get();

        if (!ticket.canCancel()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Tickets for today or a past concert cannot be cancelled.");
        }
        ticketRepository.delete(ticket);
    }
}
