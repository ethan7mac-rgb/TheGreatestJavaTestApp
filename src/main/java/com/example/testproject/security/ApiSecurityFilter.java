package com.example.testproject.security;

import com.example.testproject.service.JwtTokenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;

/**
 * Applies browser security headers and validates bearer tokens for versioned API requests.
 * Browser pages pass through this filter unchanged except for response security headers.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiSecurityFilter extends OncePerRequestFilter {

    // API controllers read this attribute after the bearer token has been verified.
    public static final String USERNAME_ATTRIBUTE = "authenticatedApiUsername";

    private final JwtTokenService jwtTokenService;
    private final ObjectMapper objectMapper;

    public ApiSecurityFilter(JwtTokenService jwtTokenService, ObjectMapper objectMapper) {
        this.jwtTokenService = jwtTokenService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        addSecurityHeaders(request, response);

        String path = getApplicationPath(request);
        boolean apiRequest = path.startsWith("/api/v1/");
        boolean tokenRequest = path.equals("/api/v1/auth/token");
        // Token issuance is the one API route that must accept credentials before a JWT exists.
        if (!apiRequest || tokenRequest) {
            filterChain.doFilter(request, response);
            return;
        }

        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            writeUnauthorized(response, "A bearer access token is required.");
            return;
        }

        String token = authorization.substring("Bearer ".length()).trim();
        java.util.Optional<String> username = jwtTokenService.verify(token);
        if (username.isEmpty()) {
            writeUnauthorized(response, "The access token is invalid or expired.");
            return;
        }

        // Controllers receive only the verified token subject; they still load the account from the database.
        request.setAttribute(USERNAME_ATTRIBUTE, username.get());
        filterChain.doFilter(request, response);
    }

    // Remove the deployment context path so route matching remains consistent.
    private String getApplicationPath(HttpServletRequest request) {
        return request.getRequestURI().substring(request.getContextPath().length());
    }

    // Configure the response without allowing cross-origin framing or content-type guessing.
    private void addSecurityHeaders(HttpServletRequest request, HttpServletResponse response) {
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");

        String scriptPolicy = getApplicationPath(request).startsWith("/swagger-ui/")
                ? "script-src 'self' 'unsafe-inline'; "
                : "";
        response.setHeader("Content-Security-Policy",
                "default-src 'self'; " + scriptPolicy
                        + "style-src 'self' 'unsafe-inline'; img-src 'self' data:; "
                        + "form-action 'self'; frame-ancestors 'none'; base-uri 'self'");
    }

    // Return a consistent JSON error for missing or invalid API credentials.
    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), Map.of("error", "unauthorized", "message", message));
    }
}
