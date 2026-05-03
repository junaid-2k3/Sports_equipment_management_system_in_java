package com.sems.model;

import java.io.Serializable;

/**
 * Represents a Teacher user in the Sports Equipment Management System.
 * Extends User through an IS-A inheritance relationship, specializing the base User
 * class with the role of "teacher". Teachers may request equipment for instructional
 * purposes and can approve student equipment requests through association relationships.
 */
public class Teacher extends User implements Serializable {

    private static final long serialVersionUID = 1L;

    public Teacher() {
        super();
        setRole("teacher");
    }

    public Teacher(String username, String password, String fullName, String email, String phone) {
        super(0, username, password, fullName, "teacher", email, phone);
    }

    public Teacher(int id, String username, String password, String fullName, String email, String phone) {
        super(id, username, password, fullName, "teacher", email, phone);
    }

    @Override
    public String getDisplayName() {
        return "Teacher: " + getFullName();
    }

    @Override
    public String toString() {
        return "Teacher{" +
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
