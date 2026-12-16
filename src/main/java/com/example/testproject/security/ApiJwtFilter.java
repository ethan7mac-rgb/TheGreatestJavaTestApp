package com.example.testproject.security;

// This file belongs to the com.example.testproject.security package.

import com.example.testproject.service.JwtTokenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;

/**
 * Requires a signed bearer token for every versioned API route except token issuance.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class ApiJwtFilter extends OncePerRequestFilter {

    // Stores username_attribute used by this class.
    public static final String USERNAME_ATTRIBUTE = "authenticatedApiUsername";
    // Stores log used by this class.
    private static final Logger log = LoggerFactory.getLogger(ApiJwtFilter.class);

    // Stores jwt token service used by this class.
    private final JwtTokenService jwtTokenService;
    // Stores object mapper used by this class.
    private final ObjectMapper objectMapper;

    public ApiJwtFilter(JwtTokenService jwtTokenService, ObjectMapper objectMapper) {
        this.jwtTokenService = jwtTokenService;
        this.objectMapper = objectMapper;
    }

    @Override
    // Implement the should not filter operation.
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return !path.startsWith("/api/v1/") || path.equals("/api/v1/auth/token");
    }

    @Override
    // Process the request and add the applicable response headers.
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            writeUnauthorized(response, "A bearer access token is required.");
            return;
        }

        String token = authorization.substring("Bearer ".length()).trim();
        var username = jwtTokenService.verify(token);
        if (username.isEmpty()) {
            log.warn("Rejected an invalid or expired API bearer token");
            writeUnauthorized(response, "The access token is invalid or expired.");
            return;
        }

        // Put only the verified token subject on the request; controllers resolve
        // the account from the database before performing any user-owned operation.
        request.setAttribute(USERNAME_ATTRIBUTE, username.get());
        filterChain.doFilter(request, response);
    }

    // Implement the write unauthorized operation.
    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), Map.of("error", "unauthorized", "message", message));
    }
}
