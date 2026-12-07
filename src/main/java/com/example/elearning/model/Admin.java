package com.example.elearning.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Represents an Administrator user. Demonstrates Inheritance and Polymorphism.
 */
@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends User {

    public Admin() {
    }

    public Admin(String name, String email, String password) {
        super(name, email, password);
    }

    @Override
    public String getDashboardType() {
        return "/admin/dashboard";
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
