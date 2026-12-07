package com.example.elearning.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Represents an Instructor user. Demonstrates Inheritance and Polymorphism.
 */
@Entity
@DiscriminatorValue("INSTRUCTOR")
public class Instructor extends User {

    public Instructor() {
    }

    public Instructor(String name, String email, String password) {
        super(name, email, password);
    }

    @Override
    public String getDashboardType() {
        return "/instructor/dashboard";
    }

    @Override
    public String getRole() {
        return "INSTRUCTOR";
    }
}
