package com.example.testproject.security;

// This file belongs to the com.example.testproject.security package.

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Creates a random synchronizer token per browser session for unsafe HTML form requests.
 */
@Component
public class CsrfTokenService {

    // Stores session_attribute used by this class.
    public static final String SESSION_ATTRIBUTE = "CSRF_TOKEN";

    // Return the requested value.
    public String getOrCreateToken(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        Object existing = session.getAttribute(SESSION_ATTRIBUTE);
        if (existing instanceof String token) {
            return token;
        }

        String token = UUID.randomUUID().toString();
        session.setAttribute(SESSION_ATTRIBUTE, token);
        return token;
    }
}
