package com.example.testproject.form;

// This file belongs to the com.example.testproject.form package.

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * A small form object prevents binding a browser request directly to an entity.
 */
public class LoginForm {

    @NotBlank(message = "Enter your username.")
    @Size(max = 32, message = "Username is too long.")
    // Stores username used by this class.
    private String username;

    @NotBlank(message = "Enter your password.")
    @Size(max = 72, message = "Password is too long.")
    // Stores password used by this class.
    private String password;

    // Return the requested value.
    public String getUsername() {
        return username;
    }

    // Update this object's value.
    public void setUsername(String username) {
        this.username = username;
    }

    // Return the requested value.
    public String getPassword() {
        return password;
    }

    // Update this object's value.
    public void setPassword(String password) {
        this.password = password;
    }
}
