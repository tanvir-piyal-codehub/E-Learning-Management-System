package com.example.elearning.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Represents a Student user. Demonstrates Inheritance and Polymorphism.
 */
@Entity
@DiscriminatorValue("STUDENT")
public class Student extends User {

    public Student() {
    }

    public Student(String name, String email, String password) {
        super(name, email, password);
    }

    @Override
    public String getDashboardType() {
        return "/student/dashboard";
    }

    @Override
    public String getRole() {
        return "STUDENT";
    }
}
