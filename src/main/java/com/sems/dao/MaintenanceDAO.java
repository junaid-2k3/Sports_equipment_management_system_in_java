package com.sems.dao;

import com.sems.model.MaintenanceRecord;
import com.sems.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MaintenanceDAO {

    public int create(MaintenanceRecord record) {
        String sql = "INSERT INTO maintenance_records (equipment_id, reported_by, issue_description, status, completed_date, cost, notes) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, record.getEquipmentId());
            stmt.setInt(2, record.getReportedBy());
            stmt.setString(3, record.getIssueDescription());
            stmt.setString(4, record.getStatus() != null ? record.getStatus() : "reported");
            stmt.setString(5, record.getCompletedDate());
            Double cost = record.getCost();
            if (cost != null) {
                stmt.setDouble(6, cost);
            } else {
                stmt.setNull(6, java.sql.Types.DOUBLE);
            }
            stmt.setString(7, record.getNotes() != null ? record.getNotes() : "");
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating maintenance record: " + e.getMessage());
        }
        return -1;
    }

    public Optional<MaintenanceRecord> getById(int id) {
        String sql = "SELECT * FROM maintenance_records WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting maintenance record by id: " + e.getMessage());
        }
        return Optional.empty();
    }

    public boolean update(MaintenanceRecord record) {
        String sql = "UPDATE maintenance_records SET equipment_id = ?, reported_by = ?, issue_description = ?, status = ?, completed_date = ?, cost = ?, notes = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, record.getEquipmentId());
            stmt.setInt(2, record.getReportedBy());
            stmt.setString(3, record.getIssueDescription());
            stmt.setString(4, record.getStatus() != null ? record.getStatus() : "reported");
            stmt.setString(5, record.getCompletedDate());
            Double cost = record.getCost();
            if (cost != null) {
                stmt.setDouble(6, cost);
            } else {
                stmt.setNull(6, java.sql.Types.DOUBLE);
            }
            stmt.setString(7, record.getNotes() != null ? record.getNotes() : "");
            stmt.setInt(8, record.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating maintenance record: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM maintenance_records WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting maintenance record: " + e.getMessage());
        }
        return false;
    }

    public List<MaintenanceRecord> findAll() {
        String sql = "SELECT * FROM maintenance_records ORDER BY reported_date DESC";
        List<MaintenanceRecord> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all maintenance records: " + e.getMessage());
        }
        return list;
    }

    public List<MaintenanceRecord> findByEquipmentId(int equipmentId) {
        String sql = "SELECT * FROM maintenance_records WHERE equipment_id = ? ORDER BY reported_date DESC";
        List<MaintenanceRecord> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, equipmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding maintenance records by equipment id: " + e.getMessage());
        }
        return list;
    }

    public List<MaintenanceRecord> findByStatus(String status) {
        String sql = "SELECT * FROM maintenance_records WHERE status = ? ORDER BY reported_date DESC";
        List<MaintenanceRecord> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding maintenance records by status: " + e.getMessage());
        }
        return list;
    }

    public List<MaintenanceRecord> findByReportedBy(int userId) {
        String sql = "SELECT * FROM maintenance_records WHERE reported_by = ? ORDER BY reported_date DESC";
        List<MaintenanceRecord> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding maintenance records by reported_by: " + e.getMessage());
        }
        return list;
    }

    MaintenanceRecord mapResultSet(ResultSet rs) throws SQLException {
        MaintenanceRecord record = new MaintenanceRecord();
        record.setId(rs.getInt("id"));
        record.setEquipmentId(rs.getInt("equipment_id"));
        record.setReportedBy(rs.getInt("reported_by"));
        record.setIssueDescription(rs.getString("issue_description"));
        record.setStatus(rs.getString("status"));
        record.setReportedDate(rs.getString("reported_date"));
        record.setCompletedDate(rs.getString("completed_date"));
        record.setCost(rs.getDouble("cost"));
        record.setNotes(rs.getString("notes"));
        return record;
    }
}
