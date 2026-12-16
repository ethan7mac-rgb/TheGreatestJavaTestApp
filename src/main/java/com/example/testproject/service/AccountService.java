package com.example.testproject.service;

// This file belongs to the com.example.testproject.service package.

import com.example.testproject.entity.UserAccount;
import com.example.testproject.repository.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Owns account registration and authentication rules so browser and API login
 * share identical password, lockout, and logging behavior.
 */
/**
 * AccountService is an application class responsible for account service.
 */
@Service
public class AccountService {

    // Stores log used by this class.
    private static final Logger log = LoggerFactory.getLogger(AccountService.class);
    // Stores max_failed_attempts used by this class.
    private static final int MAX_FAILED_ATTEMPTS = 5;
    // Stores lock_minutes used by this class.
    private static final int LOCK_MINUTES = 15;

    // Stores user account repository used by this class.
    private final UserAccountRepository userAccountRepository;
    // Stores password encoder used by this class.
    private final PasswordEncoder passwordEncoder;

    public AccountService(UserAccountRepository userAccountRepository, PasswordEncoder passwordEncoder) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    // Create a new user account.
    public UserAccount register(String username, String email, String plainTextPassword) {
        String normalizedUsername = username.trim();
        String normalizedEmail = email.trim().toLowerCase();

        if (userAccountRepository.existsByUsernameIgnoreCase(normalizedUsername)) {
            throw new IllegalArgumentException("That username is already registered.");
        }
        if (userAccountRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("That email address is already registered.");
        }

        // Encode into a new entity field; never mutate the user's form password.
        UserAccount account = new UserAccount(
                normalizedUsername,
                normalizedEmail,
                passwordEncoder.encode(plainTextPassword));
        UserAccount saved = userAccountRepository.save(account);
        log.info("Registered a new account with id {}", saved.getId());
        return saved;
    }

    @Transactional
    // Check submitted login credentials.
    public Optional<UserAccount> authenticate(String username, String plainTextPassword) {
        Optional<UserAccount> found = userAccountRepository.findByUsernameIgnoreCase(username.trim());
        if (found.isEmpty()) {
            // Do not distinguish unknown usernames from bad passwords to callers.
            log.warn("Login rejected for an unknown account");
            return Optional.empty();
        }

        UserAccount account = found.get();
        LocalDateTime now = LocalDateTime.now();

        if (account.getLockedUntil() != null && account.getLockedUntil().isAfter(now)) {
            log.warn("Login rejected while account id {} is locked", account.getId());
            return Optional.empty();
        }

        // When an old lock has expired, start the next attempt window cleanly.
        if (account.getLockedUntil() != null) {
            account.setLockedUntil(null);
            account.setFailedLoginAttempts(0);
        }

        if (passwordEncoder.matches(plainTextPassword, account.getPasswordHash())) {
            account.setFailedLoginAttempts(0);
            account.setLockedUntil(null);
            userAccountRepository.save(account);
            log.info("Successful login for account id {}", account.getId());
            return Optional.of(account);
        }

        int failedAttempts = account.getFailedLoginAttempts() + 1;
        account.setFailedLoginAttempts(failedAttempts);
        if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
            account.setLockedUntil(now.plusMinutes(LOCK_MINUTES));
            log.warn("Account id {} locked after repeated failed logins", account.getId());
        } else {
            log.warn("Failed login attempt {} for account id {}", failedAttempts, account.getId());
        }
        userAccountRepository.save(account);
        return Optional.empty();
    }
}
