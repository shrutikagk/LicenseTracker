package com.prodapt.License_Tracker.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UserRequestDTO {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
    private String password;

    @NotBlank(message = "Role is required")
    private String role;

    // -----------------------------
    // Getters and Setters
    // -----------------------------

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    // Password will be encrypted in Service layer
    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    // Expected values: ADMIN / USER / AUDITOR
    public void setRole(String role) {
        this.role = role;
    }
}

