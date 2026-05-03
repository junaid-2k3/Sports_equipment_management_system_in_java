package com.sems.model;

import java.io.Serializable;

public class MaintenanceRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private int equipmentId;
    private int reportedBy;
    private String issueDescription;
    private String status;
    private String reportedDate;
    private String completedDate;
    private Double cost;
    private String notes;
    private String equipmentName;
    private String reportedByName;

    public MaintenanceRecord() {}

    public MaintenanceRecord(int id, int equipmentId, int reportedBy, String issueDescription, String status, String reportedDate, String completedDate, Double cost, String notes) {
        this.id = id;
        this.equipmentId = equipmentId;
        this.reportedBy = reportedBy;
        this.issueDescription = issueDescription;
        this.status = status;
        this.reportedDate = reportedDate;
        this.completedDate = completedDate;
        this.cost = cost;
        this.notes = notes;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEquipmentId() { return equipmentId; }
    public void setEquipmentId(int equipmentId) { this.equipmentId = equipmentId; }

    public int getReportedBy() { return reportedBy; }
    public void setReportedBy(int reportedBy) { this.reportedBy = reportedBy; }

    public String getIssueDescription() { return issueDescription; }
    public void setIssueDescription(String issueDescription) { this.issueDescription = issueDescription; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getReportedDate() { return reportedDate; }
    public void setReportedDate(String reportedDate) { this.reportedDate = reportedDate; }

    public String getCompletedDate() { return completedDate; }
    public void setCompletedDate(String completedDate) { this.completedDate = completedDate; }

    public Double getCost() { return cost; }
    public void setCost(Double cost) { this.cost = cost; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getEquipmentName() { return equipmentName; }
    public void setEquipmentName(String equipmentName) { this.equipmentName = equipmentName; }

    public String getReportedByName() { return reportedByName; }
    public void setReportedByName(String reportedByName) { this.reportedByName = reportedByName; }
}
