package com.sems.util;

import com.sems.dao.LogDAO;
import com.sems.model.ActivityLog;

public class ActivityLogger {

    private static final LogDAO logDAO = new LogDAO();

    public static void log(String action, String entityType, int entityId, String details) {
        try {
            ActivityLog log = new ActivityLog();
            if (SessionManager.getInstance().isLoggedIn()) {
                log.setUserId(SessionManager.getInstance().getCurrentUser().getId());
            }
            log.setAction(action);
            log.setEntityType(entityType);
            log.setEntityId(entityId);
            log.setDetails(details);
            logDAO.create(log);
        } catch (Exception e) {
            System.err.println("Failed to log activity: " + e.getMessage());
        }
    }

    public static void logLogin() {
        log("LOGIN", "User", SessionManager.getInstance().getCurrentUser().getId(), "User logged in");
    }

    public static void logLogout() {
        log("LOGOUT", "User", SessionManager.getInstance().getCurrentUser().getId(), "User logged out");
    }

    public static void logCreate(String entityType, int entityId, String details) {
        log("CREATE", entityType, entityId, details);
    }

    public static void logUpdate(String entityType, int entityId, String details) {
        log("UPDATE", entityType, entityId, details);
    }

    public static void logDelete(String entityType, int entityId, String details) {
        log("DELETE", entityType, entityId, details);
    }

    public static void logApprove(String entityType, int entityId, String details) {
        log("APPROVE", entityType, entityId, details);
    }

    public static void logReject(String entityType, int entityId, String details) {
        log("REJECT", entityType, entityId, details);
    }

    public static void logIssue(String entityType, int entityId, String details) {
        log("ISSUE", entityType, entityId, details);
    }

    public static void logReturn(String entityType, int entityId, String details) {
        log("RETURN", entityType, entityId, details);
    }
}
