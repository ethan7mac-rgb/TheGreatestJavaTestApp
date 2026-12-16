package com.example.testproject.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Set;
import java.util.UUID;

/**
 * Centralizes browser authentication, CSRF protection, session tokens, and password hashing.
 * API authentication remains in ApiSecurityFilter and uses bearer tokens instead of browser sessions.
 */
@Configuration
public class BrowserSecurity implements HandlerInterceptor {

    public static final String SESSION_USER_ID = "USER_ID";
    public static final String CSRF_TOKEN = "CSRF_TOKEN";
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    // Reuse one strong password encoder for every web and API account operation.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Create or reuse one random synchronizer token for the current browser session.
    public String getOrCreateToken(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        Object existing = session.getAttribute(CSRF_TOKEN);
        if (existing instanceof String) {
            return (String) existing;
        }

        String token = UUID.randomUUID().toString();
        session.setAttribute(CSRF_TOKEN, token);
        return token;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {
        // API requests use bearer-token authentication and are not submitted as browser forms.
        if (request.getRequestURI().startsWith(request.getContextPath() + "/api/")) {
            return true;
        }

        // Read-only requests do not change server data, so only unsafe methods need a CSRF token.
        if (!SAFE_METHODS.contains(request.getMethod()) && !hasValidCsrfToken(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Missing or invalid CSRF token.");
            return false;
        }

        // Keep the session check limited to booking pages; browsing and account forms stay public.
        String path = request.getRequestURI().substring(request.getContextPath().length());
        boolean accountRoute = path.startsWith("/tickets/")
                || path.equals("/tickets")
                || path.matches("/concerts/[^/]+/purchase");
        HttpSession session = request.getSession(false);
        if (accountRoute && (session == null
                || !(session.getAttribute(SESSION_USER_ID) instanceof Long))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        return true;
    }

    // Compare tokens without revealing timing differences from a guessed prefix.
    private boolean hasValidCsrfToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object expected = null;
        if (session != null) {
            expected = session.getAttribute(CSRF_TOKEN);
        }
        String supplied = request.getParameter("_csrf");
        if (!(expected instanceof String) || supplied == null) {
            return false;
        }
        String expectedToken = (String) expected;
        // Constant-time comparison avoids leaking how much of a guessed token was correct.
        return MessageDigest.isEqual(
                expectedToken.getBytes(StandardCharsets.UTF_8),
                supplied.getBytes(StandardCharsets.UTF_8));
    }
}
