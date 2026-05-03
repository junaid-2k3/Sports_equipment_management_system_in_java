package com.sems;

import com.sems.dao.*;
import com.sems.model.*;
import com.sems.util.DatabaseUtil;

public class ModuleTester {

    private static int passCount = 0;
    private static int failCount = 0;

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  MODULE TEST SUITE");
        System.out.println("========================================\n");

        try {
            DatabaseUtil.initializeDatabase();
            testUserDAO();
            testEquipmentDAO();
            testRequestDAO();
            testMaintenanceDAO();
            testLogDAO();
            testOOPRelationships();
        } catch (Exception e) {
            System.err.println("Test suite failed: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("\n========================================");
        System.out.println("  RESULTS: " + passCount + " PASSED, " + failCount + " FAILED");
        System.out.println("========================================");
        DatabaseUtil.closeConnection();
    }

    private static void testUserDAO() {
        System.out.println("--- Testing UserDAO ---");
        UserDAO dao = new UserDAO();

        assertTest("Authenticate admin", dao.authenticate("admin", "admin123") != null);
        assertTest("Reject bad password", dao.authenticate("admin", "wrong") == null);
        assertTest("Find all users", dao.findAll().size() >= 1);
        assertTest("Find admin by id", dao.findById(1) != null);
        assertTest("Search users", !dao.search("admin").isEmpty());

        User student = new Student("john", "pass123", "John Doe", "john@edu.com", "555-0001");
        int newId = dao.create(student) ? -1 : -1;

        UserDAO dao2 = new UserDAO();
        java.util.List<User> all = dao2.findAll();
        boolean found = false;
        for (User u : all) {
            if ("john".equals(u.getUsername())) {
                newId = u.getId();
                found = true;
                break;
            }
        }
        assertTest("Create student user", found);

        if (newId > 0) {
            User fetched = dao2.findById(newId);
            assertTest("Student role correct", fetched != null && "student".equals(fetched.getRole()));

            fetched.setFullName("John Updated");
            assertTest("Update user", dao2.update(fetched));

            assertTest("Delete user", dao2.delete(newId));
            assertTest("Deleted user gone", dao2.findById(newId) == null);
        }

        System.out.println();
    }

    private static void testEquipmentDAO() {
        System.out.println("--- Testing EquipmentDAO ---");
        EquipmentDAO dao = new EquipmentDAO();

        Equipment eq = new Equipment();
        eq.setName("Basketball");
        eq.setCategory("Ball");
        eq.setDescription("Official basketball");
        eq.setTotalQuantity(20);
        eq.setAvailableQuantity(20);
        eq.setCondition("good");
        eq.setLocation("Main Gym");

        int eqId = dao.create(eq);
        assertTest("Create equipment", eqId > 0);

        Equipment fetched = dao.getById(eqId).orElse(null);
        assertTest("Get equipment by id", fetched != null && "Basketball".equals(fetched.getName()));
        assertTest("Equipment is available", fetched != null && fetched.isAvailable());

        java.util.List<Equipment> available = dao.findAvailable();
        assertTest("Find available equipment", !available.isEmpty());

        java.util.List<Equipment> searched = dao.search("basket");
        assertTest("Search equipment", !searched.isEmpty());

        fetched.setCondition("fair");
        assertTest("Update equipment", dao.update(fetched));

        dao.updateAvailability(eqId, 15);
        Equipment updated = dao.getById(eqId).orElse(null);
        assertTest("Update availability", updated != null && updated.getAvailableQuantity() == 15);

        assertTest("Delete equipment", dao.delete(eqId));
        assertTest("Deleted equipment gone", dao.getById(eqId).isEmpty());

        System.out.println();
    }

    private static void testRequestDAO() {
        System.out.println("--- Testing RequestDAO ---");
        EquipmentDAO eqDAO = new EquipmentDAO();
        RequestDAO dao = new RequestDAO();

        Equipment eq = new Equipment();
        eq.setName("Football");
        eq.setCategory("Ball");
        eq.setTotalQuantity(10);
        eq.setAvailableQuantity(10);
        eq.setCondition("good");
        eq.setLocation("Field");
        int eqId = eqDAO.create(eq);

        UserDAO userDAO = new UserDAO();
        int userId = 1;

        EquipmentRequest req = new EquipmentRequest();
        req.setUserId(userId);
        req.setEquipmentId(eqId);
        req.setQuantity(3);
        req.setPurpose("Practice session");
        req.setReturnDate("2026-06-01");
        req.setStatus("pending");

        int reqId = dao.create(req);
        assertTest("Create request", reqId > 0);

        java.util.List<EquipmentRequest> pending = dao.findPending();
        assertTest("Find pending requests", !pending.isEmpty());

        assertTest("Approve request", dao.approve(reqId, 1));

        EquipmentRequest approved = dao.getById(reqId).orElse(null);
        assertTest("Request status updated", approved != null && "approved".equals(approved.getStatus()));

        java.util.List<EquipmentRequest> approvedList = dao.findApproved();
        assertTest("Find approved requests", !approvedList.isEmpty());

        java.util.List<EquipmentRequest> byUser = dao.findByUserId(userId);
        assertTest("Find by user id", !byUser.isEmpty());

        assertTest("Reject request", dao.reject(reqId));
        EquipmentRequest rejected = dao.getById(reqId).orElse(null);
        assertTest("Request rejected", rejected != null && "rejected".equals(rejected.getStatus()));

        eqDAO.delete(eqId);
        dao.delete(reqId);

        System.out.println();
    }

    private static void testMaintenanceDAO() {
        System.out.println("--- Testing MaintenanceDAO ---");
        EquipmentDAO eqDAO = new EquipmentDAO();
        MaintenanceDAO dao = new MaintenanceDAO();

        Equipment eq = new Equipment();
        eq.setName("Volleyball Net");
        eq.setCategory("Net");
        eq.setTotalQuantity(2);
        eq.setAvailableQuantity(2);
        eq.setCondition("good");
        eq.setLocation("Court 1");
        int eqId = eqDAO.create(eq);

        MaintenanceRecord rec = new MaintenanceRecord();
        rec.setEquipmentId(eqId);
        rec.setReportedBy(1);
        rec.setIssueDescription("Net is torn");
        rec.setStatus("reported");

        int recId = dao.create(rec);
        assertTest("Create maintenance record", recId > 0);

        java.util.List<MaintenanceRecord> records = dao.findByEquipmentId(eqId);
        assertTest("Find by equipment id", !records.isEmpty());

        java.util.List<MaintenanceRecord> byStatus = dao.findByStatus("reported");
        assertTest("Find by status", !byStatus.isEmpty());

        MaintenanceRecord fetched = dao.getById(recId).orElse(null);
        assertTest("Get by id", fetched != null);

        if (fetched != null) {
            fetched.setStatus("in_progress");
            assertTest("Update record", dao.update(fetched));
        }

        dao.delete(recId);
        eqDAO.delete(eqId);

        System.out.println();
    }

    private static void testLogDAO() {
        System.out.println("--- Testing LogDAO ---");
        LogDAO dao = new LogDAO();

        ActivityLog log = new ActivityLog();
        log.setUserId(1);
        log.setAction("LOGIN");
        log.setEntityType("User");
        log.setEntityId(1);
        log.setDetails("Admin logged in");

        int logId = dao.create(log);
        assertTest("Create activity log", logId > 0);

        java.util.List<ActivityLog> logs = dao.findByUserId(1);
        assertTest("Find by user id", !logs.isEmpty());

        java.util.List<ActivityLog> byType = dao.findByEntityType("User");
        assertTest("Find by entity type", !byType.isEmpty());

        assertTest("Count by action", dao.countByAction("LOGIN") > 0);

        java.util.List<ActivityLog> all = dao.findAll();
        assertTest("Find all logs", !all.isEmpty());

        System.out.println();
    }

    private static void testOOPRelationships() {
        System.out.println("--- Testing OOP Relationships ---");

        User student = new Student("test", "test", "Test Student", "test@edu.com", "555-0001");
        assertTest("Inheritance - Student is User", student instanceof User);
        assertTest("Inheritance - Student role", "student".equals(student.getRole()));
        assertTest("Inheritance - getDisplayName", student.getDisplayName().startsWith("Student:"));

        User teacher = new Teacher("t", "t", "Test Teacher", "t@edu.com", "555-0002");
        assertTest("Inheritance - Teacher is User", teacher instanceof User);
        assertTest("Inheritance - Teacher role", "teacher".equals(teacher.getRole()));

        User coach = new Coach("c", "c", "Test Coach", "c@edu.com", "555-0003");
        assertTest("Inheritance - Coach is User", coach instanceof User);
        assertTest("Inheritance - Coach role", "coach".equals(coach.getRole()));

        User manager = new StoreManager("m", "m", "Test Manager", "m@edu.com", "555-0004");
        assertTest("Inheritance - StoreManager is User", manager instanceof User);
        assertTest("Inheritance - StoreManager role", "store_manager".equals(manager.getRole()));

        User admin = new Admin("a", "a", "Test Admin", "a@edu.com", "555-0005");
        assertTest("Inheritance - Admin is User", admin instanceof User);
        assertTest("Inheritance - Admin role", "admin".equals(admin.getRole()));

        Equipment eq = new Equipment();
        eq.setName("Tennis Racket");
        eq.setCategory("Racket");
        eq.setTotalQuantity(5);
        eq.setAvailableQuantity(5);
        eq.setCondition("good");

        MaintenanceRecord rec = new MaintenanceRecord();
        rec.setEquipmentId(1);
        rec.setIssueDescription("String broken");
        rec.setStatus("reported");

        eq.addMaintenanceRecord(rec);
        assertTest("Composition - Equipment has maintenance records", eq.getMaintenanceHistory().size() == 1);

        EquipmentRequest req = new EquipmentRequest();
        req.setUserId(1);
        req.setEquipmentId(1);
        req.setQuantity(1);
        req.setStatus("pending");
        assertTest("Association - Request has userId and equipmentId", req.getUserId() == 1 && req.getEquipmentId() == 1);

        ActivityLog log = new ActivityLog();
        log.setUserId(1);
        log.setAction("TEST");
        assertTest("Association - Log has userId", log.getUserId() == 1);

        System.out.println();
    }

    private static void assertTest(String name, boolean condition) {
        if (condition) {
            System.out.println("  [PASS] " + name);
            passCount++;
        } else {
            System.out.println("  [FAIL] " + name);
            failCount++;
        }
    }
}
