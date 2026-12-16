package com.example.testproject;

// This file belongs to the com.example.testproject package.

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Starts the Concert Ticket Hub and lets Spring discover the controllers,
 * services, repositories, security filters, and database entities.
 */
/**
 * ConcertTicketApplication is an application class responsible for concert ticket application.
 */
@SpringBootApplication
public class ConcertTicketApplication {

    // Implement the main operation.
    public static void main(String[] args) {
        // Hand control to Spring Boot, which creates the application context and starts the web server.
        SpringApplication.run(ConcertTicketApplication.class, args);
    }
}
