package com.sems.dao;

import com.sems.model.Equipment;
import com.sems.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EquipmentDAO {

    public int create(Equipment equipment) {
        String sql = "INSERT INTO equipment (name, category, description, total_quantity, available_quantity, condition, location) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, equipment.getName());
            stmt.setString(2, equipment.getCategory());
            stmt.setString(3, equipment.getDescription() != null ? equipment.getDescription() : "");
            stmt.setInt(4, equipment.getTotalQuantity());
            stmt.setInt(5, equipment.getAvailableQuantity());
            stmt.setString(6, equipment.getCondition() != null ? equipment.getCondition() : "good");
            stmt.setString(7, equipment.getLocation() != null ? equipment.getLocation() : "");
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating equipment: " + e.getMessage());
        }
        return -1;
    }

    public Optional<Equipment> getById(int id) {
        String sql = "SELECT * FROM equipment WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Equipment equipment = mapResultSet(rs);
                    populateMaintenanceHistory(equipment);
                    return Optional.of(equipment);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting equipment by id: " + e.getMessage());
        }
        return Optional.empty();
    }

    public boolean update(Equipment equipment) {
        String sql = "UPDATE equipment SET name = ?, category = ?, description = ?, total_quantity = ?, available_quantity = ?, condition = ?, location = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, equipment.getName());
            stmt.setString(2, equipment.getCategory());
            stmt.setString(3, equipment.getDescription() != null ? equipment.getDescription() : "");
            stmt.setInt(4, equipment.getTotalQuantity());
            stmt.setInt(5, equipment.getAvailableQuantity());
            stmt.setString(6, equipment.getCondition() != null ? equipment.getCondition() : "good");
            stmt.setString(7, equipment.getLocation() != null ? equipment.getLocation() : "");
            stmt.setInt(8, equipment.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating equipment: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM equipment WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting equipment: " + e.getMessage());
        }
        return false;
    }

    public List<Equipment> findAll() {
        String sql = "SELECT * FROM equipment ORDER BY name";
        List<Equipment> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Equipment equipment = mapResultSet(rs);
                list.add(equipment);
            }
        } catch (SQLException e) {
            System.err.println("Error finding all equipment: " + e.getMessage());
        }
        for (Equipment eq : list) {
            populateMaintenanceHistory(eq);
        }
        return list;
    }

    public List<Equipment> findByCategory(String category) {
        String sql = "SELECT * FROM equipment WHERE category = ? ORDER BY name";
        List<Equipment> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, category);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Equipment equipment = mapResultSet(rs);
                    list.add(equipment);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding equipment by category: " + e.getMessage());
        }
        for (Equipment eq : list) {
            populateMaintenanceHistory(eq);
        }
        return list;
    }

    public List<Equipment> findByCondition(String condition) {
        String sql = "SELECT * FROM equipment WHERE condition = ? ORDER BY name";
        List<Equipment> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, condition);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Equipment equipment = mapResultSet(rs);
                    list.add(equipment);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding equipment by condition: " + e.getMessage());
        }
        for (Equipment eq : list) {
            populateMaintenanceHistory(eq);
        }
        return list;
    }

    public List<Equipment> findAvailable() {
        String sql = "SELECT * FROM equipment WHERE available_quantity > 0 ORDER BY name";
        List<Equipment> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Equipment equipment = mapResultSet(rs);
                    list.add(equipment);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding available equipment: " + e.getMessage());
        }
        for (Equipment eq : list) {
            populateMaintenanceHistory(eq);
        }
        return list;
    }

    public List<Equipment> search(String keyword) {
        String sql = "SELECT * FROM equipment WHERE name LIKE ? OR category LIKE ? OR location LIKE ? OR description LIKE ? ORDER BY name";
        List<Equipment> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);
            stmt.setString(4, pattern);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Equipment equipment = mapResultSet(rs);
                    list.add(equipment);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching equipment: " + e.getMessage());
        }
        for (Equipment eq : list) {
            populateMaintenanceHistory(eq);
        }
        return list;
    }

    public boolean updateAvailability(int id, int newQuantity) {
        String sql = "UPDATE equipment SET available_quantity = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, newQuantity);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating equipment availability: " + e.getMessage());
        }
        return false;
    }

    private void populateMaintenanceHistory(Equipment equipment) {
        String sql = "SELECT * FROM maintenance_records WHERE equipment_id = ? ORDER BY reported_date DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, equipment.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                MaintenanceDAO maintenanceDAO = new MaintenanceDAO();
                while (rs.next()) {
                    equipment.addMaintenanceRecord(maintenanceDAO.mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading maintenance history for equipment " + equipment.getId() + ": " + e.getMessage());
        }
    }

    Equipment mapResultSet(ResultSet rs) throws SQLException {
        Equipment equipment = new Equipment();
        equipment.setId(rs.getInt("id"));
        equipment.setName(rs.getString("name"));
        equipment.setCategory(rs.getString("category"));
        equipment.setDescription(rs.getString("description"));
        equipment.setTotalQuantity(rs.getInt("total_quantity"));
        equipment.setAvailableQuantity(rs.getInt("available_quantity"));
        equipment.setCondition(rs.getString("condition"));
        equipment.setLocation(rs.getString("location"));
        equipment.setCreatedAt(rs.getString("created_at"));
        return equipment;
    }
}
