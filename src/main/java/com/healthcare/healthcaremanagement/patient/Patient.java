package com.healthcare.healthcaremanagement.patient;

import com.healthcare.healthcaremanagement.user.User;

// Inheritance: Patient extends User (which extends abstract Person)
public class Patient extends User {

    // Encapsulation: private specialized attributes
    private int age;
    private String gender;

    // Polymorphism: constructor overloading
    public Patient() {}

    public Patient(String id, String name, int age, String gender,
                   String phone, String password, String status) {
        // Inheritance: invoking parent constructor via super()
        super(id, name, phone, phone, phone + "@doctime.com", password, "PATIENT", status);
        this.age = age;
        this.gender = gender;
    }

    // Encapsulation: getters and setters
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    // Polymorphism: method overriding
    @Override
    public String getRole() {
        return "PATIENT";
    }

    @Override
    public String toString() {
        return super.toString() + " | Age: " + age + " | Gender: " + gender;
    }
}
