package com.example.testproject;

import com.example.testproject.service.JwtTokenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtTokenServiceTest {

    private final JwtTokenService tokenService =
            new JwtTokenService("test-secret-that-is-long-enough-for-hmac-sha256", 3600, new ObjectMapper());

    @Test
    void issuedTokenVerifiesToItsSubject() {
        String token = tokenService.issue("concert-fan");

        assertEquals("concert-fan", tokenService.verify(token).orElseThrow());
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = tokenService.issue("concert-fan");
        String[] parts = token.split("\\.");
        parts[1] = (parts[1].charAt(0) == 'a' ? "b" : "a") + parts[1].substring(1);
        String tamperedToken = String.join(".", parts);

        assertTrue(tokenService.verify(tamperedToken).isEmpty());
    }
}
