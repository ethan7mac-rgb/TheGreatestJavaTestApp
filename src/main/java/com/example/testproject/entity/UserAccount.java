package com.example.testproject.entity;

// This file belongs to the com.example.testproject.entity package.

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * A registered ticket buyer. The password column stores only a BCrypt hash.
 */
@Entity
@Table(name = "user_account")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Stores id used by this class.
    private Long id;

    @Column(nullable = false, unique = true, length = 32)
    // Stores username used by this class.
    private String username;

    @Column(nullable = false, unique = true, length = 254)
    // Stores email used by this class.
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    // Stores password hash used by this class.
    private String passwordHash;

    // Persisting failed attempts makes a simple lockout survive application restarts.
    @Column(name = "failed_login_attempts", nullable = false)
    // Stores failed login attempts used by this class.
    private int failedLoginAttempts;

    @Column(name = "locked_until")
    // Stores locked until used by this class.
    private LocalDateTime lockedUntil;

    protected UserAccount() {
        // JPA constructor.
    }

    public UserAccount(String username, String email, String passwordHash) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    // Return the requested value.
    public Long getId() {
        return id;
    }

    // Return the requested value.
    public String getUsername() {
        return username;
    }

    // Return the requested value.
    public String getEmail() {
        return email;
    }

    // Return the requested value.
    public String getPasswordHash() {
        return passwordHash;
    }

    // Return the requested value.
    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    // Update this object's value.
    public void setFailedLoginAttempts(int failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }

    // Return the requested value.
    public LocalDateTime getLockedUntil() {
        return lockedUntil;
    }

    // Update this object's value.
    public void setLockedUntil(LocalDateTime lockedUntil) {
        this.lockedUntil = lockedUntil;
    }
}
