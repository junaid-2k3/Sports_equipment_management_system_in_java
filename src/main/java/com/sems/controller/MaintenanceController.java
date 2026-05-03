package com.sems.controller;

import com.sems.dao.EquipmentDAO;
import com.sems.dao.MaintenanceDAO;
import com.sems.model.Equipment;
import com.sems.model.MaintenanceRecord;
import com.sems.util.AlertHelper;
import com.sems.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.List;

public class MaintenanceController {

    @FXML
    private ComboBox<Equipment> equipmentCombo;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private Button reportButton;

    @FXML
    private TableView<MaintenanceRecord> maintenanceTable;

    @FXML
    private TableColumn<MaintenanceRecord, Integer> maintIdColumn;

    @FXML
    private TableColumn<MaintenanceRecord, String> maintEquipColumn;

    @FXML
    private TableColumn<MaintenanceRecord, String> maintDescColumn;

    @FXML
    private TableColumn<MaintenanceRecord, String> maintStatusColumn;

    @FXML
    private TableColumn<MaintenanceRecord, String> maintDateColumn;

    @FXML
    private TableColumn<MaintenanceRecord, String> maintNotesColumn;

    @FXML
    private ComboBox<String> statusCombo;

    @FXML
    private Button updateButton;

    private EquipmentDAO equipmentDAO;
    private MaintenanceDAO maintenanceDAO;
    private ObservableList<MaintenanceRecord> maintenanceList;

    @FXML
    public void initialize() {
        equipmentDAO = new EquipmentDAO();
        maintenanceDAO = new MaintenanceDAO();
        maintenanceList = FXCollections.observableArrayList();

        setupEquipmentCombo();
        setupMaintenanceTable();
        loadMaintenanceRecords();

        statusCombo.getItems().addAll("reported", "in_progress", "repaired", "retired");

        maintenanceTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    statusCombo.setValue(newSelection.getStatus());
                }
            }
        );
    }

    private void setupEquipmentCombo() {
        try {
            List<Equipment> equipmentList = equipmentDAO.findAll();
            equipmentCombo.getItems().setAll(equipmentList);

            equipmentCombo.setConverter(new javafx.util.StringConverter<Equipment>() {
                @Override
                public String toString(Equipment equipment) {
                    return equipment != null ? equipment.getName() + " (ID: " + equipment.getId() + ")" : "";
                }

                @Override
                public Equipment fromString(String string) {
                    return null;
                }
            });
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to load equipment: " + e.getMessage());
        }
    }

    private void setupMaintenanceTable() {
        maintIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        maintEquipColumn.setCellValueFactory(cellData -> {
            MaintenanceRecord rec = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty("Equipment #" + rec.getEquipmentId());
        });
        maintDescColumn.setCellValueFactory(new PropertyValueFactory<>("issueDescription"));
        maintStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        maintDateColumn.setCellValueFactory(cellData -> {
            MaintenanceRecord rec = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(rec.getReportedDate() != null ? rec.getReportedDate() : "N/A");
        });
        maintNotesColumn.setCellValueFactory(cellData -> {
            MaintenanceRecord rec = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(rec.getNotes() != null ? rec.getNotes() : "");
        });
    }

    private void loadMaintenanceRecords() {
        try {
            List<MaintenanceRecord> records = maintenanceDAO.findAll();
            maintenanceList.setAll(records);
            maintenanceTable.setItems(maintenanceList);
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to load maintenance records: " + e.getMessage());
        }
    }

    @FXML
    private void handleReport() {
        Equipment selectedEquipment = equipmentCombo.getValue();
        String description = descriptionArea.getText().trim();

        if (selectedEquipment == null) {
            AlertHelper.showWarning("No Selection", "Please select equipment to report an issue for.");
            return;
        }

        if (description.isEmpty()) {
            AlertHelper.showWarning("Validation Error", "Please describe the maintenance issue.");
            return;
        }

        try {
            MaintenanceRecord record = new MaintenanceRecord();
            record.setEquipmentId(selectedEquipment.getId());
            record.setReportedBy(SessionManager.getInstance().getCurrentUser().getId());
            record.setIssueDescription(description);

            int recordId = maintenanceDAO.create(record);
            boolean success = recordId > 0;

            if (success) {
                AlertHelper.showSuccess("Success", "Maintenance issue reported successfully.");
                equipmentCombo.getSelectionModel().clearSelection();
                descriptionArea.clear();
                loadMaintenanceRecords();
            } else {
                AlertHelper.showError("Error", "Failed to report maintenance issue.");
            }
        } catch (Exception e) {
            AlertHelper.showError("Error", "An error occurred: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        MaintenanceRecord selected = maintenanceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select a maintenance record to update.");
            return;
        }

        String newStatus = statusCombo.getValue();
        if (newStatus == null) {
            AlertHelper.showWarning("Validation Error", "Please select a status to update to.");
            return;
        }

        try {
            selected.setStatus(newStatus);

            if (newStatus.equalsIgnoreCase("repaired") || newStatus.equalsIgnoreCase("retired")) {
                selected.setCompletedDate(LocalDate.now().toString());
            }

            boolean success = maintenanceDAO.update(selected);

            if (success) {
                AlertHelper.showSuccess("Success", "Maintenance record updated successfully.");
                statusCombo.getSelectionModel().clearSelection();
                loadMaintenanceRecords();
            } else {
                AlertHelper.showError("Error", "Failed to update maintenance record.");
            }
        } catch (Exception e) {
            AlertHelper.showError("Error", "An error occurred: " + e.getMessage());
        }
    }
}
