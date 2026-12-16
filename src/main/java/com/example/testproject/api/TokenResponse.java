package com.example.testproject.api;

// This file belongs to the com.example.testproject.api package.

/**
 * OAuth-style response fields make the bearer token straightforward to consume.
 */
public record TokenResponse(String access_token, String token_type, long expires_in) {
}
