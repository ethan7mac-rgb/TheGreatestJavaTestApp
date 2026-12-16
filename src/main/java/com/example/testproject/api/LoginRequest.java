package com.example.testproject.api;

// This file belongs to the com.example.testproject.api package.

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Credential input accepted only by the API token endpoint.
 */
public record LoginRequest(
        @NotBlank @Size(max = 32) String username,
        @NotBlank @Size(max = 72) String password) {
}
