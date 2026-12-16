package com.example.testproject.security;

// This file belongs to the com.example.testproject.security package.

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Requires a browser session before ticket pages or purchase forms can be used.
 */
@Component
public class SessionAuthInterceptor implements HandlerInterceptor {

    // Stores session_user_id used by this class.
    public static final String SESSION_USER_ID = "USER_ID";

    @Override
    // Check whether the request may proceed before the controller runs.
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {
        Object userId = request.getSession(false) == null
                ? null
                : request.getSession(false).getAttribute(SESSION_USER_ID);
        if (userId instanceof Long) {
            return true;
        }

        response.sendRedirect(request.getContextPath() + "/login");
        return false;
    }
}
