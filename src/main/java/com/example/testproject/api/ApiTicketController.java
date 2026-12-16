package com.example.testproject.api;

// This file belongs to the com.example.testproject.api package.

import com.example.testproject.entity.UserAccount;
import com.example.testproject.entity.Concert;
import com.example.testproject.entity.Ticket;
import com.example.testproject.repository.UserAccountRepository;
import com.example.testproject.security.ApiSecurityFilter;
import com.example.testproject.service.BookingService;
import com.example.testproject.service.ConcertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Versioned API endpoints; identity always comes from the verified JWT subject.
 */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Concerts and tickets", description = "Browse events and manage your bookings")
public class ApiTicketController {

    // Stores concert service used by this class.
    private final ConcertService concertService;
    // Stores booking service used by this class.
    private final BookingService bookingService;
    // Stores user account repository used by this class.
    private final UserAccountRepository userAccountRepository;

    public ApiTicketController(
            ConcertService concertService,
            BookingService bookingService,
            UserAccountRepository userAccountRepository) {
        this.concertService = concertService;
        this.bookingService = bookingService;
        this.userAccountRepository = userAccountRepository;
    }

    @GetMapping("/concerts")
    @Operation(summary = "List upcoming concerts")
    // Convert persistence entities to response records before JSON serialization.
    // Implement the concerts operation.
    public List<ConcertResponse> concerts() {
        List<Concert> concerts = concertService.getUpcomingConcerts("");
        List<ConcertResponse> responses = new java.util.ArrayList<>();
        for (Concert concert : concerts) {
            responses.add(ConcertResponse.from(concert));
        }
        return responses;
    }

    @GetMapping("/tickets")
    @Operation(summary = "List the authenticated user's tickets")
    // Resolve the token identity, retrieve only its bookings, and map each booking to a safe response.
    // Implement the tickets operation.
    public List<TicketResponse> tickets(HttpServletRequest request) {
        UserAccount account = currentAccount(request);
        List<Ticket> tickets = bookingService.getTickets(account);
        List<TicketResponse> responses = new java.util.ArrayList<>();
        for (Ticket ticket : tickets) {
            responses.add(TicketResponse.from(ticket));
        }
        return responses;
    }

    @PostMapping("/tickets")
    @Operation(summary = "Book tickets for an upcoming concert")
    // The caller supplies concert, tier, and quantity; ownership is taken from the verified token.
    // Validate and create a new ticket purchase.
    public TicketResponse purchase(
            @Valid @RequestBody PurchaseRequest purchase,
            HttpServletRequest request) {
        UserAccount account = currentAccount(request);
        return TicketResponse.from(bookingService.purchase(
                account,
                purchase.concertId(),
                purchase.ticketTypeId(),
                purchase.quantity()));
    }

    @DeleteMapping("/tickets/{id}")
    @Operation(summary = "Cancel one of the authenticated user's cancellable bookings")
    // Delegate ownership and cancellation-date checks to the shared booking service.
    // Cancel the requested booking if it belongs to the current account.
    public void cancel(@PathVariable Long id, HttpServletRequest request) {
        bookingService.cancel(currentAccount(request), id);
    }

    // Read the username placed on the request by ApiSecurityFilter after signature verification.
    // Implement the current account operation.
    private UserAccount currentAccount(HttpServletRequest request) {
        Object username = request.getAttribute(ApiSecurityFilter.USERNAME_ATTRIBUTE);
        if (!(username instanceof String)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "A valid bearer token is required.");
        }
        String verifiedUsername = (String) username;
        // Re-load the account so deleted users or stale tokens cannot operate on account data.
        if (userAccountRepository.findByUsernameIgnoreCase(verifiedUsername).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "The token account no longer exists.");
        }
        return userAccountRepository.findByUsernameIgnoreCase(verifiedUsername).get();
    }
}
