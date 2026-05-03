package com.sems.dao;

import com.sems.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    public List<Object[]> getEquipmentReport() {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT e.id, e.name, e.category, e.total_quantity, e.available_quantity, e.condition, e.location FROM equipment e ORDER BY e.id";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getInt("total_quantity"),
                    rs.getInt("available_quantity"),
                    rs.getString("condition"),
                    rs.getString("location")
                });
            }
        } catch (SQLException e) {
            System.err.println("Failed to generate equipment report: " + e.getMessage());
        }
        return rows;
    }

    public List<Object[]> getRequestReport(String startDate, String endDate) {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT er.id, u.full_name, e.name, er.quantity, er.purpose, er.request_date, er.return_date, er.status FROM equipment_requests er JOIN users u ON er.user_id = u.id JOIN equipment e ON er.equipment_id = e.id WHERE er.request_date BETWEEN ? AND ? ORDER BY er.request_date DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, startDate);
            stmt.setString(2, endDate);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getString("purpose"),
                        rs.getString("request_date"),
                        rs.getString("return_date"),
                        rs.getString("status")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to generate request report: " + e.getMessage());
        }
        return rows;
    }

    public List<Object[]> getMaintenanceReport(String startDate, String endDate) {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT m.id, e.name, m.issue_description, m.status, m.reported_date, m.completed_date, m.cost, m.notes FROM maintenance_records m JOIN equipment e ON m.equipment_id = e.id WHERE m.reported_date BETWEEN ? AND ? ORDER BY m.reported_date DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, startDate);
            stmt.setString(2, endDate);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("issue_description"),
                        rs.getString("status"),
                        rs.getString("reported_date"),
                        rs.getString("completed_date"),
                        rs.getDouble("cost"),
                        rs.getString("notes")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to generate maintenance report: " + e.getMessage());
        }
        return rows;
    }

    public List<Object[]> getUserActivityReport(String startDate, String endDate) {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT a.id, u.full_name, a.action, a.entity_type, a.details, a.timestamp FROM activity_logs a LEFT JOIN users u ON a.user_id = u.id WHERE a.timestamp BETWEEN ? AND ? ORDER BY a.timestamp DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, startDate);
            stmt.setString(2, endDate);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("action"),
                        rs.getString("entity_type"),
                        rs.getString("details"),
                        rs.getString("timestamp")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to generate user activity report: " + e.getMessage());
        }
        return rows;
    }

    public List<Object[]> getLowStockReport(int threshold) {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT id, name, category, available_quantity, total_quantity, condition, location FROM equipment WHERE available_quantity <= ? ORDER BY available_quantity ASC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, threshold);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getInt("available_quantity"),
                        rs.getInt("total_quantity"),
                        rs.getString("condition"),
                        rs.getString("location")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to generate low stock report: " + e.getMessage());
        }
        return rows;
    }
}
