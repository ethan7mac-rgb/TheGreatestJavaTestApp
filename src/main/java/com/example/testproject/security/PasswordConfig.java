package com.example.testproject.security;

// This file belongs to the com.example.testproject.security package.

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Centralizes password hashing so web registration, web login, and API login agree.
 */
@Configuration
public class PasswordConfig {

    @Bean
    // Implement the password encoder operation.
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
