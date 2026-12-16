package com.example.testproject.config;

// This file belongs to the com.example.testproject.config package.

import com.example.testproject.security.BrowserSecurity;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Centralizes browser request checks; API authentication is handled by its JWT filter.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    // Stores the combined browser security interceptor.
    private final BrowserSecurity browserSecurity;

    public WebConfig(BrowserSecurity browserSecurity) {
        this.browserSecurity = browserSecurity;
    }

    @Override
    // Implement the add interceptors operation.
    public void addInterceptors(InterceptorRegistry registry) {
        // Register one interceptor for browser CSRF and account-session checks.
        registry.addInterceptor(browserSecurity);
    }
}
