package com.example.testproject.security;

// This file belongs to the com.example.testproject.security package.

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Adds conservative browser security headers without preventing same-origin styles and scripts.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SecurityHeadersFilter extends OncePerRequestFilter {

    @Override
    // Process the request and add the applicable response headers.
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        String path = request.getRequestURI().substring(request.getContextPath().length());
        // Swagger UI uses an inline bootstrap script; allow that only on its own documentation pages.
        String scriptPolicy = path.startsWith("/swagger-ui/")
                ? "script-src 'self' 'unsafe-inline'; "
                : "";
        response.setHeader("Content-Security-Policy",
                "default-src 'self'; " + scriptPolicy
                        + "style-src 'self' 'unsafe-inline'; img-src 'self' data:; "
                        + "form-action 'self'; frame-ancestors 'none'; base-uri 'self'");
        filterChain.doFilter(request, response);
    }
}
