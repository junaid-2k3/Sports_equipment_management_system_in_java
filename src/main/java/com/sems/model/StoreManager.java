package com.sems.model;

import java.io.Serializable;

/**
 * Represents a StoreManager user in the Sports Equipment Management System.
 * Extends User through an IS-A inheritance relationship, specializing the base User
 * class with the role of "store_manager". StoreManagers oversee equipment inventory,
 * approve or reject equipment requests, and manage maintenance records through
 * composition and association relationships with Equipment and MaintenanceRecord.
 */
public class StoreManager extends User implements Serializable {

    private static final long serialVersionUID = 1L;

    public StoreManager() {
        super();
        setRole("store_manager");
    }

    public StoreManager(String username, String password, String fullName, String email, String phone) {
        super(0, username, password, fullName, "store_manager", email, phone);
    }

    public StoreManager(int id, String username, String password, String fullName, String email, String phone) {
        super(id, username, password, fullName, "store_manager", email, phone);
    }

    @Override
    public String getDisplayName() {
        return "Store Manager: " + getFullName();
    }

    @Override
    public String toString() {
        return "StoreManager{" +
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
