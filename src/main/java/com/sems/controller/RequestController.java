package com.sems.controller;

import com.sems.dao.EquipmentDAO;
import com.sems.dao.RequestDAO;
import com.sems.model.Equipment;
import com.sems.model.EquipmentRequest;
import com.sems.util.AlertHelper;
import com.sems.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.List;

public class RequestController {

    @FXML
    private TableView<Equipment> availableEquipmentTable;

    @FXML
    private TableColumn<Equipment, Integer> availIdColumn;

    @FXML
    private TableColumn<Equipment, String> availNameColumn;

    @FXML
    private TableColumn<Equipment, String> availCategoryColumn;

    @FXML
    private TableColumn<Equipment, Integer> availQtyColumn;

    @FXML
    private TableColumn<Equipment, String> availConditionColumn;

    @FXML
    private TableView<EquipmentRequest> myRequestsTable;

    @FXML
    private TableColumn<EquipmentRequest, Integer> reqIdColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> reqEquipColumn;

    @FXML
    private TableColumn<EquipmentRequest, Integer> reqQtyColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> reqPurposeColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> reqDateColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> reqReturnDateColumn;

    @FXML
    private TableColumn<EquipmentRequest, String> reqStatusColumn;

    @FXML
    private TextField quantityField;

    @FXML
    private TextField purposeField;

    @FXML
    private DatePicker returnDatePicker;

    @FXML
    private Button submitButton;

    private EquipmentDAO equipmentDAO;
    private RequestDAO requestDAO;
    private ObservableList<Equipment> availableEquipmentList;
    private ObservableList<EquipmentRequest> myRequestsList;
    private Equipment selectedEquipment;

    @FXML
    public void initialize() {
        equipmentDAO = new EquipmentDAO();
        requestDAO = new RequestDAO();
        availableEquipmentList = FXCollections.observableArrayList();
        myRequestsList = FXCollections.observableArrayList();

        setupAvailableEquipmentTable();
        setupMyRequestsTable();
        loadAvailableEquipment();
        loadMyRequests();

        availableEquipmentTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                selectedEquipment = newSelection;
            }
        );
    }

    private void setupAvailableEquipmentTable() {
        availIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        availNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        availCategoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        availQtyColumn.setCellValueFactory(new PropertyValueFactory<>("availableQuantity"));
        availConditionColumn.setCellValueFactory(new PropertyValueFactory<>("condition"));
    }

    private void setupMyRequestsTable() {
        reqIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        reqEquipColumn.setCellValueFactory(new PropertyValueFactory<>("equipmentName"));
        reqQtyColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        reqPurposeColumn.setCellValueFactory(new PropertyValueFactory<>("purpose"));
        reqDateColumn.setCellValueFactory(new PropertyValueFactory<>("requestDate"));
        reqReturnDateColumn.setCellValueFactory(cellData -> {
            EquipmentRequest req = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(req.getReturnDate() != null ? req.getReturnDate() : "N/A");
        });
        reqStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void loadAvailableEquipment() {
        try {
            List<Equipment> equipment = equipmentDAO.findAll();
            availableEquipmentList.clear();
            for (Equipment eq : equipment) {
                if (eq.getAvailableQuantity() > 0) {
                    availableEquipmentList.add(eq);
                }
            }
            availableEquipmentTable.setItems(availableEquipmentList);
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to load available equipment: " + e.getMessage());
        }
    }

    private void loadMyRequests() {
        if (!SessionManager.getInstance().isLoggedIn()) return;

        try {
            int userId = SessionManager.getInstance().getCurrentUser().getId();
            List<EquipmentRequest> requests = requestDAO.findByUserId(userId);
            myRequestsList.setAll(requests);
            myRequestsTable.setItems(myRequestsList);
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to load your requests: " + e.getMessage());
        }
    }

    @FXML
    private void handleSubmitRequest() {
        if (selectedEquipment == null) {
            AlertHelper.showWarning("No Selection", "Please select equipment from the available list.");
            return;
        }

        String quantityStr = quantityField.getText().trim();
        String purpose = purposeField.getText().trim();
        LocalDate returnDate = returnDatePicker.getValue();

        if (quantityStr.isEmpty()) {
            AlertHelper.showWarning("Validation Error", "Please enter the quantity requested.");
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityStr);
            if (quantity <= 0) {
                AlertHelper.showWarning("Validation Error", "Quantity must be greater than zero.");
                return;
            }
        } catch (NumberFormatException e) {
            AlertHelper.showWarning("Validation Error", "Quantity must be a valid number.");
            return;
        }

        if (quantity > selectedEquipment.getAvailableQuantity()) {
            AlertHelper.showWarning(
                "Insufficient Quantity",
                "Only " + selectedEquipment.getAvailableQuantity() + " units available. You requested " + quantity + "."
            );
            return;
        }

        if (purpose.isEmpty()) {
            AlertHelper.showWarning("Validation Error", "Please enter the purpose of the request.");
            return;
        }

        try {
            EquipmentRequest request = new EquipmentRequest();
            request.setUserId(SessionManager.getInstance().getCurrentUser().getId());
            request.setEquipmentId(selectedEquipment.getId());
            request.setQuantity(quantity);
            request.setPurpose(purpose);
            if (returnDate != null) {
                request.setReturnDate(returnDate.toString());
            }

            int requestId = requestDAO.create(request);
            boolean success = requestId > 0;

            if (success) {
                AlertHelper.showSuccess("Success", "Equipment request submitted successfully.");
                quantityField.clear();
                purposeField.clear();
                returnDatePicker.setValue(null);
                selectedEquipment = null;
                availableEquipmentTable.getSelectionModel().clearSelection();
                loadMyRequests();
                loadAvailableEquipment();
            } else {
                AlertHelper.showError("Error", "Failed to submit request. Please try again.");
            }
        } catch (Exception e) {
            AlertHelper.showError("Error", "An error occurred: " + e.getMessage());
        }
    }
}
