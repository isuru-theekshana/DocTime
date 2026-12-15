package com.healthcare.healthcaremanagement.admin;

import com.healthcare.healthcaremanagement.user.User;

// Inheritance: Admin extends User (which extends abstract Person)
public class Admin extends User {

    // Polymorphism: constructor overloading
    public Admin() {}

    public Admin(String id, String name, String phone,
                 String username, String password, String role) {
        // Inheritance: invoking parent constructor via super()
        super(id, name, phone, username, username + "@doctime.com", password, role, "Active");
    }

    // Polymorphism: method overriding
    @Override
    public String getRole() {
        return "ADMIN";
    }
}
