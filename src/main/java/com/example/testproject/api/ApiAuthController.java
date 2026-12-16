package com.example.testproject.api;

// This file belongs to the com.example.testproject.api package.

import com.example.testproject.service.AccountService;
import com.example.testproject.service.JwtTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Exchanges valid account credentials for a short-lived signed API bearer token.
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Issue a bearer token for the REST API")
public class ApiAuthController {

    // Stores account service used by this class.
    private final AccountService accountService;
    // Stores jwt token service used by this class.
    private final JwtTokenService jwtTokenService;

    // Constructor injection makes the account verifier and token issuer explicit dependencies.
    public ApiAuthController(AccountService accountService, JwtTokenService jwtTokenService) {
        this.accountService = accountService;
        this.jwtTokenService = jwtTokenService;
    }

    @PostMapping("/token")
    @Operation(summary = "Exchange username and password for a JWT access token")
    // Validate submitted credentials, authenticate the account, and return a signed bearer token.
    // Implement the token operation.
    public TokenResponse token(@Valid @RequestBody LoginRequest request) {
        // Reject invalid credentials with the same unauthorized response instead of revealing which value failed.
        java.util.Optional<com.example.testproject.entity.UserAccount> account =
                accountService.authenticate(request.username(), request.password());
        if (account.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login failed.");
        }

        // Include the signed token, its required Authorization scheme, and its lifetime in seconds.
        return new TokenResponse(
                jwtTokenService.issue(account.get().getUsername()),
                "Bearer",
                jwtTokenService.getExpirationSeconds());
    }
}
