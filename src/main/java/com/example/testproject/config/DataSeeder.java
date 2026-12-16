package com.example.testproject.config;

// This file belongs to the com.example.testproject.config package.

import com.example.testproject.entity.Concert;
import com.example.testproject.entity.Performer;
import com.example.testproject.entity.TicketType;
import com.example.testproject.repository.ConcertRepository;
import com.example.testproject.repository.PerformerRepository;
import com.example.testproject.repository.TicketTypeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Creates sample catalogue rows on first launch, but never overwrites user data.
 */
@Configuration
public class DataSeeder {

    // Stores log used by this class.
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    // Run after startup dependencies are ready so a fresh database has sample catalogue data.
    @Bean
    ApplicationRunner seedConcertCatalogue(
            PerformerRepository performerRepository,
            ConcertRepository concertRepository,
            TicketTypeRepository ticketTypeRepository) {
        return arguments -> {
            // Reuse existing performer rows by name to keep repeated application starts idempotent.
            Performer aurora = findOrCreatePerformer(performerRepository, "Aurora Vale");
            Performer harbour = findOrCreatePerformer(performerRepository, "The Harbour Lights");
            Performer atlas = findOrCreatePerformer(performerRepository, "Atlas Avenue");

            // Ensure each sample price tier is present before creating the sample events.
            findOrCreateTicketType(ticketTypeRepository, "Standard", "39.00");
            findOrCreateTicketType(ticketTypeRepository, "Premium", "69.00");
            findOrCreateTicketType(ticketTypeRepository, "VIP", "119.00");

            // Dates are relative to startup, keeping all seeded events in the upcoming catalogue.
            addConcertIfMissing(concertRepository, "Northern Lights Tour", aurora,
                    LocalDate.now().plusDays(7),
                    "An intimate evening of atmospheric pop and new songs.");
            addConcertIfMissing(concertRepository, "Harbour Sounds", harbour,
                    LocalDate.now().plusDays(14),
                    "A lively waterfront show featuring local favourites.");
            addConcertIfMissing(concertRepository, "Atlas: Live", atlas,
                    LocalDate.now().plusDays(21),
                    "A high-energy arena concert with a full live band.");

            log.info("Sample concert catalogue is ready.");
        };
    }

    // Return an existing case-insensitive name match, or persist a new performer with that name.
    // Find matching data in the repository.
    private Performer findOrCreatePerformer(PerformerRepository repository, String name) {
        return repository.findByNameIgnoreCase(name)
                .orElseGet(() -> repository.save(new Performer(name)));
    }

    // Add a price tier only if its unique name is not already present in the database.
    // Find matching data in the repository.
    private void findOrCreateTicketType(
            TicketTypeRepository repository, String name, String price) {
        if (repository.findByNameIgnoreCase(name).isEmpty()) {
            repository.save(new TicketType(name, new BigDecimal(price)));
        }
    }

    // Avoid duplicate sample concerts by checking their unique catalogue name before saving.
    // Implement the add concert if missing operation.
    private void addConcertIfMissing(
            ConcertRepository repository,
            String name,
            Performer performer,
            LocalDate date,
            String description) {
        if (repository.findByNameIgnoreCase(name).isEmpty()) {
            repository.save(new Concert(name, description, performer, date));
        }
    }
}
