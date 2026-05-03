package com.sems.model;

import java.io.Serializable;

/**
 * Represents a Student user in the Sports Equipment Management System.
 * Extends User through an IS-A inheritance relationship, specializing the base User
 * class with the role of "student". Students are the primary consumers of equipment
 * through the EquipmentRequest association relationship.
 */
public class Student extends User implements Serializable {

    private static final long serialVersionUID = 1L;

    public Student() {
        super();
        setRole("student");
    }

    public Student(String username, String password, String fullName, String email, String phone) {
        super(0, username, password, fullName, "student", email, phone);
    }

    public Student(int id, String username, String password, String fullName, String email, String phone) {
        super(id, username, password, fullName, "student", email, phone);
    }

    @Override
    public String getDisplayName() {
        return "Student: " + getFullName();
    }

    @Override
    public String toString() {
        return "Student{" +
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
