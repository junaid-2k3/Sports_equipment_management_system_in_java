package com.sems.model;

import java.io.Serializable;

/**
 * Represents a Coach user in the Sports Equipment Management System.
 * Extends User through an IS-A inheritance relationship, specializing the base User
 * class with the role of "coach". Coaches manage sports teams and request equipment
 * for training and competitions, forming association relationships with EquipmentRequest.
 */
public class Coach extends User implements Serializable {

    private static final long serialVersionUID = 1L;

    public Coach() {
        super();
        setRole("coach");
    }

    public Coach(String username, String password, String fullName, String email, String phone) {
        super(0, username, password, fullName, "coach", email, phone);
    }

    public Coach(int id, String username, String password, String fullName, String email, String phone) {
        super(id, username, password, fullName, "coach", email, phone);
    }

    @Override
    public String getDisplayName() {
        return "Coach: " + getFullName();
    }

    @Override
    public String toString() {
        return "Coach{" +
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
