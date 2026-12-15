package com.healthcare.healthcaremanagement.user;

import com.healthcare.healthcaremanagement.Person;

// Inheritance: User extends abstract Person superclass
public class User extends Person {

    // Encapsulation: private attributes
    private String username;
    private String email;
    private String password;
    private String role;     // ADMIN, DOCTOR, PATIENT, STAFF
    private String status;   // Active, Pending, Disabled

    // Polymorphism: constructor overloading
    public User() {}

    public User(String id, String name, String phone, String username,
                String email, String password, String role, String status) {
        super(id, name, phone); // Inheritance: invoking superclass constructor
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.status = status;
    }

    // Encapsulation: getters and setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    // Polymorphism: overriding abstract getRole() from Person superclass
    @Override
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return super.toString() + " | Username: " + username + " | Email: " + email + " | Status: " + status;
    }
}
