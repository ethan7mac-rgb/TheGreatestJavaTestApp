package com.example.testproject.controller;

// This file belongs to the com.example.testproject.controller package.

import com.example.testproject.service.ConcertService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Renders the public concert catalogue and its simple name/performer search.
 */
@Controller
public class HomeController {

    // Stores concert service used by this class.
    private final ConcertService concertService;

    public HomeController(ConcertService concertService) {
        this.concertService = concertService;
    }

    @GetMapping("/")
    // Implement the home operation.
    public String home(
            @RequestParam(defaultValue = "") String search,
            Model model) {
        model.addAttribute("search", search);
        model.addAttribute("concerts", concertService.getUpcomingConcerts(search));
        java.util.Optional<java.math.BigDecimal> startingPrice =
                concertService.getStartingPrice();
        if (startingPrice.isPresent()) {
            model.addAttribute("startingPrice", startingPrice.get());
        } else {
            model.addAttribute("startingPrice", null);
        }
        return "home";
    }
}
