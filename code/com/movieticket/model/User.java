package com.movieticket.model;

import com.movieticket.interfaces.Displayable;

/**
 * Abstract class representing a generic user in the system.
 * Demonstrates Abstraction, Encapsulation, and Polymorphism.
 */
public abstract class User implements Displayable {
    private String userId;
    private String name;
    private String email;
    private String phoneNumber;

    // Default Constructor
    public User() {
        this.userId = "USR-000";
        this.name = "Guest";
        this.email = "guest@example.com";
        this.phoneNumber = "0000000000";
    }

    // Parameterized Constructor
    public User(String userId, String name, String email, String phoneNumber) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    // Abstract method to be overridden by derived classes (Dynamic Polymorphism)
    public abstract void displayProfile();

    @Override
    public void displayDetails() {
        displayProfile();
    }

    // Encapsulation: Getters and Setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name.trim();
        }
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email != null && email.contains("@")) {
            this.email = email;
        }
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber != null && phoneNumber.matches("\\d{10}")) {
            this.phoneNumber = phoneNumber;
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | %s", userId, name, email, phoneNumber);
    }
}
