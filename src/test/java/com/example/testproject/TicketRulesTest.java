package com.example.testproject;

import com.example.testproject.entity.Concert;
import com.example.testproject.entity.Performer;
import com.example.testproject.entity.Ticket;
import com.example.testproject.entity.TicketType;
import com.example.testproject.entity.UserAccount;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketRulesTest {

    private Ticket ticketForDate(LocalDate date) {
        Performer performer = new Performer("Test Performer");
        Concert concert = new Concert("Test Concert", "Test details", performer, date);
        TicketType type = new TicketType("Standard", new BigDecimal("25.00"));
        UserAccount account = new UserAccount("test-user", "test@example.com", "not-a-real-password-hash");
        return new Ticket(account, concert, type, 1);
    }

    @Test
    void onlyFutureConcertsCanBeCancelled() {
        LocalDate today = LocalDate.now();

        assertTrue(ticketForDate(today.plusDays(1)).canCancel());
        assertFalse(ticketForDate(today).canCancel());
        assertFalse(ticketForDate(today.minusDays(1)).canCancel());
    }
}
