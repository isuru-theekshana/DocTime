package com.healthcare.healthcaremanagement.doctor;

import com.healthcare.healthcaremanagement.user.User;

// Inheritance: Doctor extends User (which extends abstract Person)
public class Doctor extends User {

    // Encapsulation: private specialized fields
    private String specialization;
    private String availability;

    // Polymorphism: constructor overloading
    public Doctor() {}

    public Doctor(String id, String name, String phone, String specialization,
                  String availability, String password, String status) {
        // Inheritance: invoking parent constructor via super()
        super(id, name, phone, name.toLowerCase().replace(" ", "."),
              name.toLowerCase().replace(" ", ".") + "@hospital.com", password, "DOCTOR", status);
        this.specialization = specialization;
        this.availability = availability;
    }

    // Encapsulation: getters and setters
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }

    // Polymorphism: method overriding
    @Override
    public String getRole() {
        return "DOCTOR";
    }

    @Override
    public String toString() {
        return super.toString() + " | Specialization: " + specialization + " | Availability: " + availability;
    }
}
