package com.healthcare.healthcaremanagement;

// Abstraction: abstract base class representing common attributes across all roles
public abstract class Person {

    // Encapsulation: private attributes prevent direct external modification
    private String id;
    private String name;
    private String phone;

    // Polymorphism: constructor overloading (default constructor)
    public Person() {}

    // Polymorphism: constructor overloading (parameterized constructor)
    public Person(String id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    // Encapsulation: public getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    // Abstraction & Polymorphism: abstract method contract overridden by subclasses
    public abstract String getRole();

    // Polymorphism: method overriding from Object class
    @Override
    public String toString() {
        return "ID: " + id + " | Name: " + name + " | Phone: " + phone + " | Role: " + getRole();
    }
}
