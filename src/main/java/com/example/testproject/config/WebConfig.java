package com.example.testproject.config;

// This file belongs to the com.example.testproject.config package.

import com.example.testproject.security.CsrfInterceptor;
import com.example.testproject.security.SessionAuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Centralizes browser request checks; API authentication is handled by its JWT filter.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    // Stores csrf interceptor used by this class.
    private final CsrfInterceptor csrfInterceptor;
    // Stores session auth interceptor used by this class.
    private final SessionAuthInterceptor sessionAuthInterceptor;

    public WebConfig(
            CsrfInterceptor csrfInterceptor,
            SessionAuthInterceptor sessionAuthInterceptor) {
        this.csrfInterceptor = csrfInterceptor;
        this.sessionAuthInterceptor = sessionAuthInterceptor;
    }

    @Override
    // Implement the add interceptors operation.
    public void addInterceptors(InterceptorRegistry registry) {
        // Check CSRF first so even public login and registration forms are protected.
        registry.addInterceptor(csrfInterceptor);

        // Only account-specific ticket workflows need a browser login.
        registry.addInterceptor(sessionAuthInterceptor)
                // These account-specific routes require a browser session; public pages remain accessible.
                .addPathPatterns("/tickets/**", "/concerts/*/purchase");
    }
}
