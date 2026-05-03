package com.sems.model;

import java.io.Serializable;

public class EquipmentRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private int equipmentId;
    private int quantity;
    private String purpose;
    private String requestDate;
    private String returnDate;
    private String status;
    private Integer approvedBy;
    private String equipmentName;
    private String userName;

    public EquipmentRequest() {}

    public EquipmentRequest(int id, int userId, int equipmentId, int quantity, String purpose, String requestDate, String returnDate, String status, Integer approvedBy) {
        this.id = id;
        this.userId = userId;
        this.equipmentId = equipmentId;
        this.quantity = quantity;
        this.purpose = purpose;
        this.requestDate = requestDate;
        this.returnDate = returnDate;
        this.status = status;
        this.approvedBy = approvedBy;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getEquipmentId() { return equipmentId; }
    public void setEquipmentId(int equipmentId) { this.equipmentId = equipmentId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public String getRequestDate() { return requestDate; }
    public void setRequestDate(String requestDate) { this.requestDate = requestDate; }

    public String getReturnDate() { return returnDate; }
    public void setReturnDate(String returnDate) { this.returnDate = returnDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getApprovedBy() { return approvedBy; }
    public void setApprovedBy(Integer approvedBy) { this.approvedBy = approvedBy; }

    public String getEquipmentName() { return equipmentName; }
    public void setEquipmentName(String equipmentName) { this.equipmentName = equipmentName; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
}
