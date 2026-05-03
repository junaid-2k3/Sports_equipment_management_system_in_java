package com.sems.model;

import java.io.Serializable;

/**
 * Represents an Admin user in the Sports Equipment Management System.
 * Extends User through an IS-A inheritance relationship, specializing the base User
 * class with the role of "admin". Admins have full system access and manage all aspects
 * of the system including user accounts, equipment inventory, and system configuration.
 */
public class Admin extends User implements Serializable {

    private static final long serialVersionUID = 1L;

    public Admin() {
        super();
        setRole("admin");
    }

    public Admin(String username, String password, String fullName, String email, String phone) {
        super(0, username, password, fullName, "admin", email, phone);
    }

    public Admin(int id, String username, String password, String fullName, String email, String phone) {
        super(id, username, password, fullName, "admin", email, phone);
    }

    @Override
    public String getDisplayName() {
        return "Admin: " + getFullName();
    }

    @Override
    public String toString() {
        return "Admin{" +
                "id=" + getId() +
                ", username='" + getUsername() + '\'' +
                ", fullName='" + getFullName() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", phone='" + getPhone() + '\'' +
                ", createdAt='" + getCreatedAt() + '\'' +
                ", isActive=" + isActive() +
                '}';
    }
}
