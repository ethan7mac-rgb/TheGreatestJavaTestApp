package com.example.testproject.form;

// This file belongs to the com.example.testproject.form package.

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Form-only fields stay separate from the persisted account entity.
 */
public class RegistrationForm {

    @NotBlank(message = "Enter a username.")
    @Size(min = 4, max = 32, message = "Use between 4 and 32 characters.")
    // Stores username used by this class.
    private String username;

    @NotBlank(message = "Enter an email address.")
    @Email(message = "Enter a valid email address.")
    @Size(max = 254, message = "Email address is too long.")
    // Stores email used by this class.
    private String email;

    @NotBlank(message = "Enter a password.")
    @Size(min = 8, max = 72, message = "Use a password between 8 and 72 characters.")
    // Stores password used by this class.
    private String password;

    @NotBlank(message = "Confirm your password.")
    // Stores password confirmation used by this class.
    private String passwordConfirmation;

    // Return the requested value.
    public String getUsername() {
        return username;
    }

    // Update this object's value.
    public void setUsername(String username) {
        this.username = username;
    }

    // Return the requested value.
    public String getEmail() {
        return email;
    }

    // Update this object's value.
    public void setEmail(String email) {
        this.email = email;
    }

    // Return the requested value.
    public String getPassword() {
        return password;
    }

    // Update this object's value.
    public void setPassword(String password) {
        this.password = password;
    }

    // Return the requested value.
    public String getPasswordConfirmation() {
        return passwordConfirmation;
    }

    // Update this object's value.
    public void setPasswordConfirmation(String passwordConfirmation) {
        this.passwordConfirmation = passwordConfirmation;
    }
}
