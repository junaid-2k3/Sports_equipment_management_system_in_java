package com.sems.controller;

import com.sems.dao.EquipmentDAO;
import com.sems.dao.MaintenanceDAO;
import com.sems.dao.RequestDAO;
import com.sems.model.Equipment;
import com.sems.model.EquipmentRequest;
import com.sems.model.MaintenanceRecord;
import com.sems.util.ActivityLogger;
import com.sems.util.AlertHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.List;

public class IssueReturnController {

    @FXML
    private TabPane tabPane;

    @FXML
    private TableView<EquipmentRequest> approvedRequestsTable;

    @FXML
    private TableColumn<EquipmentRequest, Integer> apprIdColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> apprUserColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> apprEquipColumn;

    @FXML
    private TableColumn<EquipmentRequest, Integer> apprQtyColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> apprPurposeColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> apprReturnDateColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> apprStatusColumn;

    @FXML
    private TableView<EquipmentRequest> issuedEquipmentTable;

    @FXML
    private TableColumn<EquipmentRequest, Integer> issuedIdColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> issuedUserColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> issuedEquipColumn;

    @FXML
    private TableColumn<EquipmentRequest, Integer> issuedQtyColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> issuedDateColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> issuedDueDateColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> issuedStatusColumn;

    @FXML
    private Button issueButton;

    @FXML
    private Button returnButton;

    @FXML
    private CheckBox damageCheckBox;

    @FXML
    private TextArea damageNotesArea;

    private RequestDAO requestDAO;
    private EquipmentDAO equipmentDAO;
    private ObservableList<EquipmentRequest> approvedRequestsList;
    private ObservableList<EquipmentRequest> issuedEquipmentList;

    @FXML
    public void initialize() {
        requestDAO = new RequestDAO();
        equipmentDAO = new EquipmentDAO();
        approvedRequestsList = FXCollections.observableArrayList();
        issuedEquipmentList = FXCollections.observableArrayList();

        setupApprovedTable();
        setupIssuedTable();
        loadApprovedRequests();
        loadIssuedEquipment();

        damageNotesArea.setEditable(false);
        damageCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
            damageNotesArea.setEditable(newVal);
            if (!newVal) {
                damageNotesArea.clear();
            }
        });
    }

    private void setupApprovedTable() {
        apprIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        apprUserColumn.setCellValueFactory(new PropertyValueFactory<>("userName"));
        apprEquipColumn.setCellValueFactory(new PropertyValueFactory<>("equipmentName"));
        apprQtyColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        apprPurposeColumn.setCellValueFactory(new PropertyValueFactory<>("purpose"));
        apprReturnDateColumn.setCellValueFactory(cellData -> {
            EquipmentRequest req = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(req.getReturnDate() != null ? req.getReturnDate() : "N/A");
        });
        apprStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void setupIssuedTable() {
        issuedIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        issuedUserColumn.setCellValueFactory(new PropertyValueFactory<>("userName"));
        issuedEquipColumn.setCellValueFactory(new PropertyValueFactory<>("equipmentName"));
        issuedQtyColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        issuedDateColumn.setCellValueFactory(new PropertyValueFactory<>("requestDate"));
        issuedDueDateColumn.setCellValueFactory(cellData -> {
            EquipmentRequest req = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(req.getReturnDate() != null ? req.getReturnDate() : "N/A");
        });
        issuedStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void loadApprovedRequests() {
        try {
            List<EquipmentRequest> requests = requestDAO.findApproved();
            approvedRequestsList.setAll(requests);
            approvedRequestsTable.setItems(approvedRequestsList);
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to load approved requests: " + e.getMessage());
        }
    }

    private void loadIssuedEquipment() {
        try {
            List<EquipmentRequest> requests = requestDAO.findIssued();
            issuedEquipmentList.setAll(requests);
            issuedEquipmentTable.setItems(issuedEquipmentList);
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to load issued equipment: " + e.getMessage());
        }
    }

    @FXML
    private void handleIssue() {
        EquipmentRequest selected = approvedRequestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select an approved request to issue.");
            return;
        }

        boolean confirmed = AlertHelper.showConfirmation(
            "Confirm Issue",
            "Issue " + selected.getQuantity() + " unit(s) of " + selected.getEquipmentName() + " to " + selected.getUserName() + "?"
        );

        if (confirmed) {
            try {
                selected.setStatus("issued");
                boolean requestUpdated = requestDAO.update(selected);

                if (requestUpdated) {
                    Equipment equipment = equipmentDAO.getById(selected.getEquipmentId()).orElse(null);
                    if (equipment != null) {
                        int newAvailable = equipment.getAvailableQuantity() - selected.getQuantity();
                        if (newAvailable < 0) newAvailable = 0;
                        equipmentDAO.updateAvailability(selected.getEquipmentId(), newAvailable);
                    }

                    AlertHelper.showSuccess("Success", "Equipment issued successfully.");
                    ActivityLogger.logIssue("Equipment", selected.getEquipmentId(), "Issued " + selected.getQuantity() + "x " + selected.getEquipmentName() + " to user " + selected.getUserId());
                    loadApprovedRequests();
                    loadIssuedEquipment();
                } else {
                    AlertHelper.showError("Error", "Failed to issue equipment.");
                }
            } catch (Exception e) {
                AlertHelper.showError("Error", "An error occurred: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleReturn() {
        EquipmentRequest selected = issuedEquipmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select issued equipment to return.");
            return;
        }

        boolean confirmed = AlertHelper.showConfirmation(
            "Confirm Return",
            "Return " + selected.getQuantity() + " unit(s) of " + selected.getEquipmentName() + " from " + selected.getUserName() + "?"
        );

        if (confirmed) {
            try {
                selected.setStatus("returned");
                boolean requestUpdated = requestDAO.update(selected);

                if (requestUpdated) {
                    Equipment equipment = equipmentDAO.getById(selected.getEquipmentId()).orElse(null);
                    if (equipment != null) {
                        int newAvailable = equipment.getAvailableQuantity() + selected.getQuantity();
                        equipmentDAO.updateAvailability(selected.getEquipmentId(), newAvailable);
                    }

                    if (damageCheckBox.isSelected()) {
                        String notes = damageNotesArea.getText().trim();
                        if (notes.isEmpty()) {
                            AlertHelper.showWarning("Damage Notes Required", "Please provide damage notes when reporting damage.");
                            return;
                        }

                        Equipment eq = equipmentDAO.getById(selected.getEquipmentId()).orElse(null);
                        if (eq != null) {
                            eq.setCondition("damaged");
                            equipmentDAO.update(eq);

                            MaintenanceDAO maintenanceDAO = new MaintenanceDAO();
                            MaintenanceRecord record = new MaintenanceRecord();
                            record.setEquipmentId(selected.getEquipmentId());
                            record.setReportedBy(com.sems.util.SessionManager.getInstance().getCurrentUser().getId());
                            record.setIssueDescription("Damage reported during return: " + notes);
                            maintenanceDAO.create(record);
                        }
                    }

                    AlertHelper.showSuccess("Success", "Equipment returned successfully.");
                    ActivityLogger.logReturn("Equipment", selected.getEquipmentId(), "Returned " + selected.getQuantity() + "x " + selected.getEquipmentName() + " from user " + selected.getUserId());
                    damageCheckBox.setSelected(false);
                    damageNotesArea.clear();
                    loadApprovedRequests();
                    loadIssuedEquipment();
                } else {
                    AlertHelper.showError("Error", "Failed to process return.");
                }
            } catch (Exception e) {
                AlertHelper.showError("Error", "An error occurred: " + e.getMessage());
            }
        }
    }
}
