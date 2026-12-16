package com.example.testproject.controller;

// This file belongs to the com.example.testproject.controller package.

import com.example.testproject.entity.UserAccount;
import com.example.testproject.entity.Concert;
import com.example.testproject.form.PurchaseForm;
import com.example.testproject.repository.UserAccountRepository;
import com.example.testproject.security.BrowserSecurity;
import com.example.testproject.service.BookingService;
import com.example.testproject.service.ConcertService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Browser pages for buying, listing, and cancelling a signed-in user's tickets.
 */
@Controller
public class TicketController {

    // Stores concert service used by this class.
    private final ConcertService concertService;
    // Stores booking service used by this class.
    private final BookingService bookingService;
    // Stores user account repository used by this class.
    private final UserAccountRepository userAccountRepository;

    public TicketController(
            ConcertService concertService,
            BookingService bookingService,
            UserAccountRepository userAccountRepository) {
        this.concertService = concertService;
        this.bookingService = bookingService;
        this.userAccountRepository = userAccountRepository;
    }

    @GetMapping("/concerts/{id}/purchase")
    // Validate and create a new ticket purchase.
    public String purchasePage(@PathVariable Long id, Model model) {
        model.addAttribute("concert", concertService.getUpcomingConcert(id));
        model.addAttribute("ticketTypes", concertService.getTicketTypes());
        model.addAttribute("purchaseForm", new PurchaseForm());
        return "tickets/purchase";
    }

    @PostMapping("/concerts/{id}/purchase")
    // Validate and create a new ticket purchase.
    public String purchase(
            @PathVariable Long id,
            @Valid @ModelAttribute("purchaseForm") PurchaseForm form,
            BindingResult bindingResult,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {
        Concert concert = concertService.getUpcomingConcert(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("concert", concert);
            model.addAttribute("ticketTypes", concertService.getTicketTypes());
            return "tickets/purchase";
        }

        UserAccount account = currentAccount(request);
        bookingService.purchase(account, id, form.getTicketTypeId(), form.getQuantity());
        redirectAttributes.addFlashAttribute("notice", "Your tickets have been booked.");
        return "redirect:/tickets";
    }

    @GetMapping("/tickets")
    // Implement the ticket list operation.
    public String ticketList(HttpServletRequest request, Model model) {
        model.addAttribute("tickets", bookingService.getTickets(currentAccount(request)));
        return "tickets/list";
    }

    @PostMapping("/tickets/{id}/cancel")
    // Cancel the requested booking if it belongs to the current account.
    public String cancel(
            @PathVariable Long id,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        bookingService.cancel(currentAccount(request), id);
        redirectAttributes.addFlashAttribute("notice", "The ticket booking was cancelled.");
        return "redirect:/tickets";
    }

    // Implement the current account operation.
    private UserAccount currentAccount(HttpServletRequest request) {
        jakarta.servlet.http.HttpSession session = request.getSession(false);
        Object userId = session == null
                ? null
                : session.getAttribute(BrowserSecurity.SESSION_USER_ID);
        if (!(userId instanceof Long)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in first.");
        }
        Long id = (Long) userId;
        if (userAccountRepository.findById(id).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Your account is no longer available.");
        }
        return userAccountRepository.findById(id).get();
    }
}
