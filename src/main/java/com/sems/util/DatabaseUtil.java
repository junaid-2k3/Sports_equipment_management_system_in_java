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
