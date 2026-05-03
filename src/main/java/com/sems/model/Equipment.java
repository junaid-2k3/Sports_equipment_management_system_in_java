package com.sems.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Equipment implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String category;
    private String description;
    private int totalQuantity;
    private int availableQuantity;
    private String condition;
    private String location;
    private String createdAt;
    private List<MaintenanceRecord> maintenanceHistory;

    public Equipment() {
        this.maintenanceHistory = new ArrayList<>();
    }

    public Equipment(int id, String name, String category, String description, int totalQuantity,
                     int availableQuantity, String condition, String location) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = availableQuantity;
        this.condition = condition;
        this.location = location;
        this.createdAt = java.time.LocalDateTime.now().toString();
        this.maintenanceHistory = new ArrayList<>();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getTotalQuantity() { return totalQuantity; }
    public void setTotalQuantity(int totalQuantity) { this.totalQuantity = totalQuantity; }

    public int getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(int availableQuantity) { this.availableQuantity = availableQuantity; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public List<MaintenanceRecord> getMaintenanceHistory() { return maintenanceHistory; }
    public void setMaintenanceHistory(List<MaintenanceRecord> maintenanceHistory) { this.maintenanceHistory = maintenanceHistory; }

    public void addMaintenanceRecord(MaintenanceRecord record) { this.maintenanceHistory.add(record); }

    public boolean isAvailable() { return availableQuantity > 0 && !"retired".equals(condition); }
}
