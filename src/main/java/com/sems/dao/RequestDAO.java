package com.sems.dao;

import com.sems.model.EquipmentRequest;
import com.sems.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RequestDAO {

    public int create(EquipmentRequest request) {
        String sql = "INSERT INTO equipment_requests (user_id, equipment_id, quantity, purpose, return_date, status, approved_by) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, request.getUserId());
            stmt.setInt(2, request.getEquipmentId());
            stmt.setInt(3, request.getQuantity());
            stmt.setString(4, request.getPurpose() != null ? request.getPurpose() : "");
            stmt.setString(5, request.getReturnDate());
            stmt.setString(6, request.getStatus() != null ? request.getStatus() : "pending");
            Integer approvedBy = request.getApprovedBy();
            if (approvedBy != null && approvedBy > 0) {
                stmt.setInt(7, approvedBy);
            } else {
                stmt.setNull(7, java.sql.Types.INTEGER);
            }
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating equipment request: " + e.getMessage());
        }
        return -1;
    }

    public Optional<EquipmentRequest> getById(int id) {
        String sql = "SELECT * FROM equipment_requests WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting request by id: " + e.getMessage());
        }
        return Optional.empty();
    }

    public boolean update(EquipmentRequest request) {
        String sql = "UPDATE equipment_requests SET user_id = ?, equipment_id = ?, quantity = ?, purpose = ?, return_date = ?, status = ?, approved_by = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, request.getUserId());
            stmt.setInt(2, request.getEquipmentId());
            stmt.setInt(3, request.getQuantity());
            stmt.setString(4, request.getPurpose() != null ? request.getPurpose() : "");
            stmt.setString(5, request.getReturnDate());
            stmt.setString(6, request.getStatus() != null ? request.getStatus() : "pending");
            Integer approvedBy = request.getApprovedBy();
            if (approvedBy != null && approvedBy > 0) {
                stmt.setInt(7, approvedBy);
            } else {
                stmt.setNull(7, java.sql.Types.INTEGER);
            }
            stmt.setInt(8, request.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating request: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM equipment_requests WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting request: " + e.getMessage());
        }
        return false;
    }

    public List<EquipmentRequest> findAll() {
        String sql = "SELECT * FROM equipment_requests ORDER BY request_date DESC";
        List<EquipmentRequest> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all requests: " + e.getMessage());
        }
        return list;
    }

    public List<EquipmentRequest> findByUserId(int userId) {
        String sql = "SELECT * FROM equipment_requests WHERE user_id = ? ORDER BY request_date DESC";
        List<EquipmentRequest> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding requests by user id: " + e.getMessage());
        }
        return list;
    }

    public List<EquipmentRequest> findByStatus(String status) {
        String sql = "SELECT * FROM equipment_requests WHERE status = ? ORDER BY request_date DESC";
        List<EquipmentRequest> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding requests by status: " + e.getMessage());
        }
        return list;
    }

    public List<EquipmentRequest> findPending() {
        String sql = "SELECT * FROM equipment_requests WHERE status = 'pending' ORDER BY request_date ASC";
        List<EquipmentRequest> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding pending requests: " + e.getMessage());
        }
        return list;
    }

    public List<EquipmentRequest> findApproved() {
        String sql = "SELECT * FROM equipment_requests WHERE status = 'approved' ORDER BY request_date DESC";
        List<EquipmentRequest> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding approved requests: " + e.getMessage());
        }
        return list;
    }

    public List<EquipmentRequest> findIssued() {
        String sql = "SELECT * FROM equipment_requests WHERE status = 'issued' ORDER BY return_date ASC";
        List<EquipmentRequest> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding issued requests: " + e.getMessage());
        }
        return list;
    }

    public List<EquipmentRequest> findOverdue() {
        String sql = "SELECT * FROM equipment_requests WHERE status = 'issued' AND return_date < CURRENT_TIMESTAMP ORDER BY return_date ASC";
        List<EquipmentRequest> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding overdue requests: " + e.getMessage());
        }
        return list;
    }

    public boolean approve(int requestId, int approvedById) {
        String sql = "UPDATE equipment_requests SET status = 'approved', approved_by = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, approvedById);
            stmt.setInt(2, requestId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error approving request: " + e.getMessage());
        }
        return false;
    }

    public boolean reject(int requestId) {
        String sql = "UPDATE equipment_requests SET status = 'rejected' WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, requestId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error rejecting request: " + e.getMessage());
        }
        return false;
    }

    private EquipmentRequest mapResultSet(ResultSet rs) throws SQLException {
        EquipmentRequest request = new EquipmentRequest();
        request.setId(rs.getInt("id"));
        request.setUserId(rs.getInt("user_id"));
        request.setEquipmentId(rs.getInt("equipment_id"));
        request.setQuantity(rs.getInt("quantity"));
        request.setPurpose(rs.getString("purpose"));
        request.setRequestDate(rs.getString("request_date"));
        request.setReturnDate(rs.getString("return_date"));
        request.setStatus(rs.getString("status"));
        int approvedBy = rs.getInt("approved_by");
        if (!rs.wasNull()) {
            request.setApprovedBy(approvedBy);
        }
        return request;
    }
}
