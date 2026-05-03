package com.sems.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseUtil {

    private static final String DB_URL = "jdbc:sqlite:data/sems.db";
    private static Connection connection = null;

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
            connection.setAutoCommit(true);
            enableForeignKeys(connection);
        }
        return connection;
    }

    private static void enableForeignKeys(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT UNIQUE NOT NULL,
                    password TEXT NOT NULL,
                    full_name TEXT NOT NULL,
                    role TEXT NOT NULL CHECK(role IN ('admin', 'student', 'teacher', 'coach', 'store_manager', 'maintenance')),
                    email TEXT,
                    phone TEXT,
                    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
                    is_active INTEGER DEFAULT 1
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS equipment (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    category TEXT NOT NULL,
                    description TEXT,
                    total_quantity INTEGER DEFAULT 0,
                    available_quantity INTEGER DEFAULT 0,
                    condition TEXT DEFAULT 'good' CHECK(condition IN ('good', 'fair', 'damaged', 'under_maintenance', 'retired')),
                    location TEXT,
                    created_at TEXT DEFAULT CURRENT_TIMESTAMP
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS equipment_requests (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    equipment_id INTEGER NOT NULL,
                    quantity INTEGER NOT NULL,
                    purpose TEXT,
                    request_date TEXT DEFAULT CURRENT_TIMESTAMP,
                    return_date TEXT,
                    status TEXT DEFAULT 'pending' CHECK(status IN ('pending', 'approved', 'rejected', 'issued', 'returned')),
                    approved_by INTEGER,
                    FOREIGN KEY (user_id) REFERENCES users(id),
                    FOREIGN KEY (equipment_id) REFERENCES equipment(id),
                    FOREIGN KEY (approved_by) REFERENCES users(id)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS maintenance_records (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    equipment_id INTEGER NOT NULL,
                    reported_by INTEGER NOT NULL,
                    issue_description TEXT NOT NULL,
                    status TEXT DEFAULT 'reported' CHECK(status IN ('reported', 'in_progress', 'repaired', 'retired')),
                    reported_date TEXT DEFAULT CURRENT_TIMESTAMP,
                    completed_date TEXT,
                    cost REAL,
                    notes TEXT,
                    FOREIGN KEY (equipment_id) REFERENCES equipment(id),
                    FOREIGN KEY (reported_by) REFERENCES users(id)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS activity_logs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER,
                    action TEXT NOT NULL,
                    entity_type TEXT,
                    entity_id INTEGER,
                    details TEXT,
                    timestamp TEXT DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(id)
                )
            """);

            insertDefaultAdmin(conn);
            insertSeedData(conn);

        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
        }
    }

    private static void insertDefaultAdmin(Connection conn) throws SQLException {
        try (var stmt = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE role = 'admin'");
             var rs = stmt.executeQuery()) {
            if (rs.next() && rs.getInt(1) == 0) {
                try (var insert = conn.prepareStatement(
                        "INSERT INTO users (username, password, full_name, role, email) VALUES (?, ?, ?, ?, ?)")) {
                    insert.setString(1, "admin");
                    insert.setString(2, "admin123");
                    insert.setString(3, "System Administrator");
                    insert.setString(4, "admin");
                    insert.setString(5, "admin@sems.edu");
                    insert.executeUpdate();
                }
            }
        }
    }

    private static void insertSeedData(Connection conn) throws SQLException {
        try (var stmt = conn.prepareStatement("SELECT COUNT(*) FROM equipment")) {
            var rs = stmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) return;
        }

        try (var insert = conn.prepareStatement(
                "INSERT INTO equipment (name, category, description, total_quantity, available_quantity, condition, location) VALUES (?, ?, ?, ?, ?, ?, ?)")) {

            insertEquipment(insert, "Football", "Sports", "Size 5 official match ball", 20, 15, "good", "Store Room A");
            insertEquipment(insert, "Cricket Bat", "Sports", "English willow cricket bat", 10, 7, "good", "Store Room A");
            insertEquipment(insert, "Basketball", "Sports", "Official size basketball", 15, 12, "good", "Store Room B");
            insertEquipment(insert, "Tennis Racket", "Sports", "Professional tennis racket", 8, 5, "fair", "Store Room B");
            insertEquipment(insert, "Volleyball", "Sports", "Indoor volleyball", 12, 10, "good", "Store Room A");
        }

        insertDefaultUsers(conn);
        insertSeedRequests(conn);
    }

    private static void insertEquipment(java.sql.PreparedStatement stmt, String name, String category,
            String desc, int total, int avail, String condition, String location) throws SQLException {
        stmt.setString(1, name);
        stmt.setString(2, category);
        stmt.setString(3, desc);
        stmt.setInt(4, total);
        stmt.setInt(5, avail);
        stmt.setString(6, condition);
        stmt.setString(7, location);
        stmt.executeUpdate();
    }

    private static void insertDefaultUsers(Connection conn) throws SQLException {
        try (var stmt = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE role IN ('student', 'coach', 'store_manager')")) {
            var rs = stmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) return;
        }

        try (var insert = conn.prepareStatement(
                "INSERT INTO users (username, password, full_name, role, email, phone) VALUES (?, ?, ?, ?, ?, ?)")) {

            insertUser(insert, "ahmed", "student123", "Ahmed Ali", "student", "ahmed@student.edu", "0300-1111111");
            insertUser(insert, "sara", "student123", "Sara Khan", "student", "sara@student.edu", "0300-2222222");
            insertUser(insert, "coach_fahad", "coach123", "Fahad Malik", "coach", "fahad@sems.edu", "0300-3333333");
            insertUser(insert, "store_usman", "store123", "Usman Tariq", "store_manager", "usman@sems.edu", "0300-4444444");
        }
    }

    private static void insertUser(java.sql.PreparedStatement stmt, String username, String password,
            String fullName, String role, String email, String phone) throws SQLException {
        stmt.setString(1, username);
        stmt.setString(2, password);
        stmt.setString(3, fullName);
        stmt.setString(4, role);
        stmt.setString(5, email);
        stmt.setString(6, phone);
        stmt.executeUpdate();
    }

    private static void insertSeedRequests(Connection conn) throws SQLException {
        try (var stmt = conn.prepareStatement("SELECT COUNT(*) FROM equipment_requests")) {
            var rs = stmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) return;
        }

        try (var insert = conn.prepareStatement(
                "INSERT INTO equipment_requests (user_id, equipment_id, quantity, purpose, request_date, return_date, status, approved_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {

            insertRequest(insert, 2, 1, 3, "Inter-house football tournament", "2026-04-20", "2026-04-25", "approved", 5);
            insertRequest(insert, 2, 2, 2, "Cricket practice session", "2026-04-22", "2026-04-24", "approved", 5);
            insertRequest(insert, 3, 3, 4, "Basketball team training", "2026-04-23", "2026-04-27", "approved", 5);
            insertRequest(insert, 3, 4, 2, "Tennis club practice", "2026-04-25", "2026-04-28", "pending", null);
            insertRequest(insert, 2, 5, 3, "PE class volleyball activity", "2026-04-26", "2026-04-29", "pending", null);
            insertRequest(insert, 3, 1, 5, "Sports day football event", "2026-04-18", "2026-04-20", "rejected", 5);
        }
    }

    private static void insertRequest(java.sql.PreparedStatement stmt, int userId, int equipId,
            int qty, String purpose, String reqDate, String retDate, String status, Integer approvedBy) throws SQLException {
        stmt.setInt(1, userId);
        stmt.setInt(2, equipId);
        stmt.setInt(3, qty);
        stmt.setString(4, purpose);
        stmt.setString(5, reqDate);
        stmt.setString(6, retDate);
        stmt.setString(7, status);
        if (approvedBy != null) {
            stmt.setInt(8, approvedBy);
        } else {
            stmt.setNull(8, java.sql.Types.INTEGER);
        }
        stmt.executeUpdate();
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}
