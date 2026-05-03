package com.sems.controller;

import com.sems.dao.RequestDAO;
import com.sems.model.EquipmentRequest;
import com.sems.util.ActivityLogger;
import com.sems.util.AlertHelper;
import com.sems.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class ApprovalController {

    @FXML
    private TableView<EquipmentRequest> pendingRequestsTable;

    @FXML
    private TableColumn<EquipmentRequest, Integer> pendIdColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> pendUserColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> pendEquipColumn;

    @FXML
    private TableColumn<EquipmentRequest, Integer> pendQtyColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> pendPurposeColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> pendReqDateColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> pendReturnDateColumn;

    @FXML
    private Button approveButton;

    @FXML
    private Button rejectButton;

    private RequestDAO requestDAO;
    private ObservableList<EquipmentRequest> pendingRequestsList;

    @FXML
    public void initialize() {
        requestDAO = new RequestDAO();
        pendingRequestsList = FXCollections.observableArrayList();

        setupTableColumns();
        loadPendingRequests();
    }

    private void setupTableColumns() {
        pendIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        pendUserColumn.setCellValueFactory(new PropertyValueFactory<>("userName"));
        pendEquipColumn.setCellValueFactory(new PropertyValueFactory<>("equipmentName"));
        pendQtyColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        pendPurposeColumn.setCellValueFactory(new PropertyValueFactory<>("purpose"));
        pendReqDateColumn.setCellValueFactory(cellData -> {
            EquipmentRequest req = cellData.getValue();
            if (req.getRequestDate() != null) {
                return new javafx.beans.property.SimpleStringProperty(req.getRequestDate().toString());
            }
            return new javafx.beans.property.SimpleStringProperty("N/A");
        });
        pendReturnDateColumn.setCellValueFactory(cellData -> {
            EquipmentRequest req = cellData.getValue();
            if (req.getReturnDate() != null) {
                return new javafx.beans.property.SimpleStringProperty(req.getReturnDate().toString());
            }
            return new javafx.beans.property.SimpleStringProperty("N/A");
        });
    }

    private void loadPendingRequests() {
        try {
            List<EquipmentRequest> requests = requestDAO.findPending();
            pendingRequestsList.setAll(requests);
            pendingRequestsTable.setItems(pendingRequestsList);

            if (requests.isEmpty()) {
                AlertHelper.showInfo("Information", "No pending requests at this time.");
            }
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to load pending requests: " + e.getMessage());
        }
    }

    @FXML
    private void handleApprove() {
        EquipmentRequest selected = pendingRequestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select a request to approve.");
            return;
        }

        boolean confirmed = AlertHelper.showConfirmation(
            "Confirm Approval",
            "Are you sure you want to approve this request for " + selected.getQuantity() + " unit(s) of " + selected.getEquipmentName() + "?"
        );

        if (confirmed) {
            try {
                int approverId = SessionManager.getInstance().getCurrentUser().getId();
                boolean success = requestDAO.approve(selected.getId(), approverId);

                if (success) {
                    ActivityLogger.logApprove("Request", selected.getId(), "Approved request for " + selected.getQuantity() + "x " + selected.getEquipmentName());
                    AlertHelper.showSuccess("Success", "Request approved successfully.");
                    loadPendingRequests();
                } else {
                    AlertHelper.showError("Error", "Failed to approve request.");
                }
            } catch (Exception e) {
                AlertHelper.showError("Error", "An error occurred: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleReject() {
        EquipmentRequest selected = pendingRequestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select a request to reject.");
            return;
        }

        boolean confirmed = AlertHelper.showConfirmation(
            "Confirm Rejection",
            "Are you sure you want to reject this request for " + selected.getQuantity() + " unit(s) of " + selected.getEquipmentName() + "?"
        );

        if (confirmed) {
            try {
                boolean success = requestDAO.reject(selected.getId());

                if (success) {
                    ActivityLogger.logReject("Request", selected.getId(), "Rejected request for " + selected.getQuantity() + "x " + selected.getEquipmentName());
                    AlertHelper.showSuccess("Success", "Request rejected successfully.");
                    loadPendingRequests();
                } else {
                    AlertHelper.showError("Error", "Failed to reject request.");
                }
            } catch (Exception e) {
                AlertHelper.showError("Error", "An error occurred: " + e.getMessage());
            }
        }
    }
}
