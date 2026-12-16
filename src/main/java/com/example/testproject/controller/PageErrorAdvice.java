package com.example.testproject.controller;

// This file belongs to the com.example.testproject.controller package.

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;

/**
 * Turns expected browser workflow errors into a clear page with the right HTTP status.
 * API errors use their separate JSON advice class.
 */
/**
 * PageErrorAdvice is an application class responsible for page error advice.
 */
@ControllerAdvice(basePackages = "com.example.testproject.controller")
public class PageErrorAdvice {

    @ExceptionHandler(ResponseStatusException.class)
    // Implement the handle status error operation.
    public ModelAndView handleStatusError(
            ResponseStatusException exception,
            HttpServletRequest request) {
        ModelAndView page = new ModelAndView("error");
        page.setStatus(HttpStatus.valueOf(exception.getStatusCode().value()));
        page.addObject("status", exception.getStatusCode().value());
        page.addObject("message", exception.getReason() == null
                ? "The request could not be completed."
                : exception.getReason());
        page.addObject("path", request.getRequestURI());
        return page;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    // Implement the handle invalid request operation.
    public ModelAndView handleInvalidRequest(
            IllegalArgumentException exception,
            HttpServletRequest request) {
        ModelAndView page = new ModelAndView("error");
        page.setStatus(HttpStatus.BAD_REQUEST);
        page.addObject("status", HttpStatus.BAD_REQUEST.value());
        page.addObject("message", exception.getMessage());
        page.addObject("path", request.getRequestURI());
        return page;
    }
}
