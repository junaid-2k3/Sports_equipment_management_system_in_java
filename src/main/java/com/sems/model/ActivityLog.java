package com.sems.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents an activity log entry in the Sports Equipment Management System.
 * This class has an ASSOCIATION relationship with User, where each ActivityLog entry
 * is linked to the User who performed the action. The transient user field holds the
 * resolved User object for runtime navigation, while userId persists the foreign key
 * reference to the SQLite database. ActivityLog forms a one-to-many association with
 * User, as a single User can generate many ActivityLog entries over time.
 */
public class ActivityLog implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private String action;
    private String entityType;
    private int entityId;
    private String details;
    private String timestamp;

    private transient User user;

    public ActivityLog() {
        this.timestamp = LocalDateTime.now().toString();
    }

    public ActivityLog(int id, int userId, String action, String entityType, int entityId, String details) {
        this.id = id;
        this.userId = userId;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.details = details;
        this.timestamp = LocalDateTime.now().toString();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public int getEntityId() {
        return entityId;
    }

    public void setEntityId(int entityId) {
        this.entityId = entityId;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    @Override
    public String toString() {
        return "ActivityLog{" +
                "id=" + id +
                ", userId=" + userId +
                ", action='" + action + '\'' +
                ", entityType='" + entityType + '\'' +
                ", entityId=" + entityId +
                ", details='" + details + '\'' +
                ", timestamp='" + timestamp + '\'' +
                ", user=" + (user != null ? user.getFullName() : "null") +
                '}';
    }
}
