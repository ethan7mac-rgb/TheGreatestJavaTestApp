package com.example.testproject.security;

// This file belongs to the com.example.testproject.security package.

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Set;

/**
 * Protects state-changing browser forms against cross-site request forgery.
 * The REST API is excluded because its authentication uses an Authorization bearer token.
 */
/**
 * CsrfInterceptor is an application class responsible for csrf interceptor.
 */
@Component
public class CsrfInterceptor implements HandlerInterceptor {

    // Stores safe_methods used by this class.
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    @Override
    // Check whether the request may proceed before the controller runs.
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {
        if (SAFE_METHODS.contains(request.getMethod())
                || request.getRequestURI().startsWith(request.getContextPath() + "/api/")) {
            return true;
        }

        var session = request.getSession(false);
        Object expected = session == null
                ? null
                : session.getAttribute(CsrfTokenService.SESSION_ATTRIBUTE);
        String supplied = request.getParameter("_csrf");

        // A constant-time comparison avoids making token-prefix guesses observable.
        if (expected instanceof String expectedToken && supplied != null
                && MessageDigest.isEqual(
                        expectedToken.getBytes(StandardCharsets.UTF_8),
                        supplied.getBytes(StandardCharsets.UTF_8))) {
            return true;
        }

        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Missing or invalid CSRF token.");
        return false;
    }
}
