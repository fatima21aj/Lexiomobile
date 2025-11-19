package com.app.lexio.models;

public class LoginResponse {
    private boolean success;
    private User user;
    private String message;

    private String role; // Add this field

    // Getters and setters
    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isSuccess() { return success; }
    public User getUser() { return user; }
    public String getMessage() { return message; }
}