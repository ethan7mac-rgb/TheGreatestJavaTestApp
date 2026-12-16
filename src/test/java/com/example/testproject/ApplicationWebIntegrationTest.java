package com.example.testproject;

import com.example.testproject.entity.UserAccount;
import com.example.testproject.entity.Concert;
import com.example.testproject.entity.Performer;
import com.example.testproject.entity.Ticket;
import com.example.testproject.entity.TicketType;
import com.example.testproject.repository.ConcertRepository;
import com.example.testproject.repository.PerformerRepository;
import com.example.testproject.repository.TicketRepository;
import com.example.testproject.repository.TicketTypeRepository;
import com.example.testproject.repository.UserAccountRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.Map;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Exercises the real Spring context, database mappings, templates, and API filters together.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApplicationWebIntegrationTest {

    private static final String USERNAME = "integration-fan";
    private static final String PASSWORD = "IntegrationPass1!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private ConcertRepository concertRepository;

    @Autowired
    private PerformerRepository performerRepository;

    @Autowired
    private TicketTypeRepository ticketTypeRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void createIntegrationFixtures() {
        // Remove bookings first because tickets hold a foreign key to their owner.
        ticketRepository.deleteAll();
        // Each test supplies its own catalogue data so no startup seed class is required.
        concertRepository.deleteAll();
        ticketTypeRepository.deleteAll();
        performerRepository.deleteAll();

        Performer performer = performerRepository.save(new Performer("Northern Lights"));
        concertRepository.save(new Concert(
                "Northern Lights Tour",
                "An intimate evening of atmospheric pop and new songs.",
                performer,
                LocalDate.now().plusDays(7)));
        ticketTypeRepository.save(new TicketType("Standard", new BigDecimal("39.00")));

        userAccountRepository.findByUsernameIgnoreCase(USERNAME)
                .ifPresent(userAccountRepository::delete);
        userAccountRepository.save(new UserAccount(
                USERNAME, "integration@example.com", passwordEncoder.encode(PASSWORD)));
    }

    @Test
    void homeAndRegistrationPagesRenderFromTheDatabase() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Upcoming concerts")))
                .andExpect(content().string(containsString("Northern Lights Tour")));

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Create an account")));
    }

    @Test
    void versionedApiRejectsRequestsWithoutJwt() throws Exception {
        mockMvc.perform(get("/api/v1/concerts"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("unauthorized"));
    }

    @Test
    void issuedJwtCanAccessTheConcertApiAndBookTickets() throws Exception {
        String token = issueToken();

        mockMvc.perform(get("/api/v1/concerts")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").exists());

        Concert concert = upcomingConcert();
        TicketType ticketType = cheapestTicketType();
        String purchaseBody = objectMapper.writeValueAsString(Map.of(
                "concertId", concert.getId(),
                "ticketTypeId", ticketType.getId(),
                "quantity", 2));
        mockMvc.perform(post("/api/v1/tickets")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(purchaseBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.total").value(78.0));

        mockMvc.perform(get("/api/v1/tickets")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].quantity").value(2));
    }

    @Test
    void apiCannotCancelAnotherAccountsTicket() throws Exception {
        String token = issueToken();
        UserAccount otherAccount = userAccountRepository.save(new UserAccount(
                "other-fan", "other@example.com", passwordEncoder.encode("DifferentPass1!")));
        Ticket otherUsersTicket = ticketRepository.save(
                new Ticket(otherAccount, upcomingConcert(), cheapestTicketType(), 1));

        mockMvc.perform(delete("/api/v1/tickets/{id}", otherUsersTicket.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("not_found"));
    }

    @Test
    void signedInTicketPagesRenderBookingsAndTicketPurchaseOptions() throws Exception {
        UserAccount account = userAccountRepository.findByUsernameIgnoreCase(USERNAME).orElseThrow();
        Concert concert = upcomingConcert();
        TicketType ticketType = cheapestTicketType();
        ticketRepository.save(new Ticket(account, concert, ticketType, 1));

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("USER_ID", account.getId());

        mockMvc.perform(get("/tickets").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(concert.getName())))
                .andExpect(content().string(containsString("Cancel booking")));

        mockMvc.perform(get("/concerts/{id}/purchase", concert.getId()).session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Confirm booking")))
                .andExpect(content().string(containsString(ticketType.getName())));
    }

    @Test
    void ticketPagesRedirectVisitorsToLogin() throws Exception {
        mockMvc.perform(get("/tickets"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void apiPurchaseValidationRejectsMoreThanNineTickets() throws Exception {
        String token = issueToken();
        String invalidPurchase = objectMapper.writeValueAsString(Map.of(
                "concertId", upcomingConcert().getId(),
                "ticketTypeId", cheapestTicketType().getId(),
                "quantity", 10));

        mockMvc.perform(post("/api/v1/tickets")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPurchase))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("validation_failed"))
                .andExpect(jsonPath("$.fields.quantity").exists());
    }

    @Test
    void browserPostWithoutCsrfTokenIsRejected() throws Exception {
        mockMvc.perform(post("/logout"))
                .andExpect(status().isForbidden());
    }

    private String issueToken() throws Exception {
        String requestBody = objectMapper.writeValueAsString(
                Map.of("username", USERNAME, "password", PASSWORD));
        MvcResult tokenResponse = mockMvc.perform(post("/api/v1/auth/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token_type").value("Bearer"))
                .andReturn();

        return objectMapper.readTree(tokenResponse.getResponse().getContentAsString())
                .get("access_token").asText();
    }

    private Concert upcomingConcert() {
        return concertRepository
                .findByEventDateAfterOrderByEventDateAsc(LocalDate.now()).getFirst();
    }

    private TicketType cheapestTicketType() {
        return ticketTypeRepository.findAllByOrderByPriceAsc().getFirst();
    }
}
