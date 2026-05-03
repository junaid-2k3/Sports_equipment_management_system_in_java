package com.sems.controller;

import com.sems.dao.EquipmentDAO;
import com.sems.model.Equipment;
import com.sems.util.ActivityLogger;
import com.sems.util.AlertHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class EquipmentController {

    @FXML
    private TableView<Equipment> equipmentTable;

    @FXML
    private TableColumn<Equipment, Integer> idColumn;

    @FXML
    private TableColumn<Equipment, String> nameColumn;

    @FXML
    private TableColumn<Equipment, String> categoryColumn;

    @FXML
    private TableColumn<Equipment, Integer> totalQtyColumn;

    @FXML
    private TableColumn<Equipment, Integer> availableQtyColumn;

    @FXML
    private TableColumn<Equipment, String> conditionColumn;

    @FXML
    private TableColumn<Equipment, String> locationColumn;

    @FXML
    private TextField searchField;

    @FXML
    private Button searchButton;

    @FXML
    private Button addButton;

    @FXML
    private Button editButton;

    @FXML
    private Button deleteButton;

    private EquipmentDAO equipmentDAO;
    private ObservableList<Equipment> equipmentList;

    @FXML
    public void initialize() {
        equipmentDAO = new EquipmentDAO();
        equipmentList = FXCollections.observableArrayList();
        setupTableColumns();
        loadEquipment();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        totalQtyColumn.setCellValueFactory(new PropertyValueFactory<>("totalQuantity"));
        availableQtyColumn.setCellValueFactory(new PropertyValueFactory<>("availableQuantity"));
        conditionColumn.setCellValueFactory(new PropertyValueFactory<>("condition"));
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
    }

    @FXML
    private void loadEquipment() {
        try {
            List<Equipment> equipment = equipmentDAO.findAll();
            equipmentList.setAll(equipment);
            equipmentTable.setItems(equipmentList);
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to load equipment: " + e.getMessage());
        }
    }

    @FXML
    private void handleAdd() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/EquipmentDialogView.fxml"));
            Parent root = loader.load();

            EquipmentDialogController dialogController = loader.getController();

            Stage dialogStage = new Stage();
            dialogController.setDialogStage(dialogStage);

            dialogStage.setTitle("Add New Equipment");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(root));
            dialogStage.setResizable(false);
            dialogStage.showAndWait();

            if (dialogController.isSaved()) {
                loadEquipment();
                AlertHelper.showSuccess("Success", "Equipment added successfully.");
            }
        } catch (IOException e) {
            AlertHelper.showError("Error", "Failed to open equipment dialog: " + e.getMessage());
        }
    }

    @FXML
    private void handleEdit() {
        Equipment selected = equipmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select an equipment to edit.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/EquipmentDialogView.fxml"));
            Parent root = loader.load();

            EquipmentDialogController dialogController = loader.getController();
            dialogController.setEditMode(selected);

            Stage dialogStage = new Stage();
            dialogController.setDialogStage(dialogStage);

            dialogStage.setTitle("Edit Equipment");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(root));
            dialogStage.setResizable(false);
            dialogStage.showAndWait();

            if (dialogController.isSaved()) {
                loadEquipment();
                AlertHelper.showSuccess("Success", "Equipment updated successfully.");
            }
        } catch (IOException e) {
            AlertHelper.showError("Error", "Failed to open equipment dialog: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Equipment selected = equipmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select an equipment to delete.");
            return;
        }

        boolean confirmed = AlertHelper.showConfirmation(
            "Confirm Delete",
            "Are you sure you want to delete '" + selected.getName() + "'? This action cannot be undone."
        );

        if (confirmed) {
            try {
                boolean success = equipmentDAO.delete(selected.getId());
                if (success) {
                    ActivityLogger.logDelete("Equipment", selected.getId(), "Deleted equipment: " + selected.getName());
                    loadEquipment();
                    AlertHelper.showSuccess("Success", "Equipment deleted successfully.");
                } else {
                    AlertHelper.showError("Error", "Failed to delete equipment.");
                }
            } catch (Exception e) {
                AlertHelper.showError("Error", "An error occurred while deleting: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadEquipment();
            return;
        }

        try {
            List<Equipment> results = equipmentDAO.search(keyword);
            equipmentList.setAll(results);
            equipmentTable.setItems(equipmentList);

            if (results.isEmpty()) {
                AlertHelper.showInfo("Search Results", "No equipment found matching '" + keyword + "'");
            }
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to search equipment: " + e.getMessage());
        }
    }
}
