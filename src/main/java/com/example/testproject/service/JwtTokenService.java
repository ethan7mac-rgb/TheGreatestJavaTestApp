package com.example.testproject.service;

// This file belongs to the com.example.testproject.service package.

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;

/**
 * Small HS256 JWT implementation for the teaching API. A production deployment
 * should supply a private JWT_SECRET and rotate it according to its key policy.
 */
/**
 * JwtTokenService is an application class responsible for jwt token service.
 */
@Service
public class JwtTokenService {

    // Stores hmac_algorithm used by this class.
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String ENCODED_HEADER = Base64.getUrlEncoder().withoutPadding()
            .encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));

    // Stores secret used by this class.
    private final byte[] secret;
    // Stores expiration seconds used by this class.
    private final long expirationSeconds;
    // Stores object mapper used by this class.
    private final ObjectMapper objectMapper;

    public JwtTokenService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-seconds:3600}") long expirationSeconds,
            ObjectMapper objectMapper) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        if (this.secret.length < 32) {
            throw new IllegalArgumentException("JWT_SECRET must be at least 32 bytes long.");
        }
        if (expirationSeconds < 60) {
            throw new IllegalArgumentException("JWT expiration must be at least 60 seconds.");
        }
        this.expirationSeconds = expirationSeconds;
        this.objectMapper = objectMapper;
    }

    // Report whether this condition is currently true.
    public String issue(String subject) {
        try {
            long now = Instant.now().getEpochSecond();
            // JWT payloads contain the username and timestamps; Base64 URL encoding makes them token-safe,
            // but does not hide them, so the signature below is what protects their integrity.
            byte[] payloadBytes = objectMapper.writeValueAsBytes(Map.of(
                    "sub", subject,
                    "iat", now,
                    "exp", now + expirationSeconds));
            String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(payloadBytes);
            // The signature covers both header and payload so edits to either part invalidate the token.
            String unsignedToken = ENCODED_HEADER + "." + payload;
            return unsignedToken + "." + Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(sign(unsignedToken));
        } catch (JsonProcessingException | GeneralSecurityException exception) {
            // Serialization failures are configuration/programming errors; surface them.
            throw new IllegalStateException("Could not create an access token.", exception);
        }
    }

    // Implement the verify operation.
    public Optional<String> verify(String token) {
        if (token == null || token.length() > 4096) {
            return Optional.empty();
        }

        try {
            // A JWT has three dot-separated pieces: header, payload, and signature.
            String[] parts = token.split("\\.", -1);
            if (parts.length != 3 || !parts[0].equals(ENCODED_HEADER)) {
                return Optional.empty();
            }

            // Re-create the signed text and compare signatures before trusting any payload claims.
            String unsignedToken = parts[0] + "." + parts[1];
            byte[] suppliedSignature = Base64.getUrlDecoder().decode(parts[2]);
            byte[] expectedSignature = sign(unsignedToken);
            if (!MessageDigest.isEqual(expectedSignature, suppliedSignature)) {
                return Optional.empty();
            }

            // Only after the signature matches do we decode the username and expiration time.
            byte[] payloadBytes = Base64.getUrlDecoder().decode(parts[1]);
            Map<String, Object> claims = objectMapper.readValue(
                    payloadBytes, new TypeReference<>() { });
            if (claims == null) {
                return Optional.empty();
            }
            Object subject = claims.get("sub");
            Object expiry = claims.get("exp");

            // Require a useful subject and a numeric expiry; malformed claims are not trusted.
            if (!(subject instanceof String) || !(expiry instanceof Number)) {
                return Optional.empty();
            }
            String username = (String) subject;
            Number expiryTime = (Number) expiry;
            // Reject blank identities and expired tokens before returning a username to the API filter.
            if (username.isBlank()
                    || expiryTime.longValue() <= Instant.now().getEpochSecond()) {
                return Optional.empty();
            }
            return Optional.of(username);
        } catch (IllegalArgumentException | IOException | GeneralSecurityException exception) {
            // Malformed or tampered tokens are normal client errors, not server failures.
            return Optional.empty();
        }
    }

    // Implement the sign operation.
    private byte[] sign(String message) throws GeneralSecurityException {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        mac.init(new SecretKeySpec(secret, HMAC_ALGORITHM));
        return mac.doFinal(message.getBytes(StandardCharsets.US_ASCII));
    }

    // Return the requested value.
    public long getExpirationSeconds() {
        return expirationSeconds;
    }
}
