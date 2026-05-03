package com.sems.controller;

import com.sems.dao.EquipmentDAO;
import com.sems.model.Equipment;
import com.sems.util.ActivityLogger;
import com.sems.util.AlertHelper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class EquipmentDialogController {

    @FXML
    private TextField nameField;

    @FXML
    private TextField totalQtyField;

    @FXML
    private TextField locationField;

    @FXML
    private ComboBox<String> categoryCombo;

    @FXML
    private ComboBox<String> conditionCombo;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    private static Equipment equipmentToEdit;
    private static Stage dialogStage;
    private static boolean saved;

    private EquipmentDAO equipmentDAO;
    private boolean isEditMode;

    @FXML
    public void initialize() {
        equipmentDAO = new EquipmentDAO();
        saved = false;
        isEditMode = false;

        categoryCombo.getItems().addAll(
            "Ball",
            "Racket",
            "Bat",
            "Protective Gear",
            "Footwear",
            "Uniform",
            "Training Equipment",
            "Fitness Equipment",
            "Net",
            "Other"
        );

        conditionCombo.getItems().addAll(
            "good",
            "fair",
            "damaged",
            "under_maintenance",
            "retired"
        );
    }

    public void setEditMode(Equipment equipment) {
        isEditMode = true;
        equipmentToEdit = equipment;

        nameField.setText(equipment.getName());
        totalQtyField.setText(String.valueOf(equipment.getTotalQuantity()));
        locationField.setText(equipment.getLocation());
        categoryCombo.setValue(equipment.getCategory());
        conditionCombo.setValue(equipment.getCondition());
        descriptionArea.setText(equipment.getDescription());
    }

    public void setDialogStage(Stage stage) {
        dialogStage = stage;
    }

    public boolean isSaved() {
        return saved;
    }

    @FXML
    private void handleSave() {
        String name = nameField.getText().trim();
        String totalQtyStr = totalQtyField.getText().trim();
        String location = locationField.getText().trim();
        String category = categoryCombo.getValue();
        String condition = conditionCombo.getValue();
        String description = descriptionArea.getText().trim();

        if (name.isEmpty()) {
            AlertHelper.showWarning("Validation Error", "Equipment name is required.");
            return;
        }

        if (totalQtyStr.isEmpty()) {
            AlertHelper.showWarning("Validation Error", "Total quantity is required.");
            return;
        }

        int totalQty;
        try {
            totalQty = Integer.parseInt(totalQtyStr);
            if (totalQty < 0) {
                AlertHelper.showWarning("Validation Error", "Total quantity cannot be negative.");
                return;
            }
        } catch (NumberFormatException e) {
            AlertHelper.showWarning("Validation Error", "Total quantity must be a valid number.");
            return;
        }

        if (category == null) {
            AlertHelper.showWarning("Validation Error", "Please select a category.");
            return;
        }

        if (condition == null) {
            AlertHelper.showWarning("Validation Error", "Please select a condition.");
            return;
        }

        try {
            Equipment equipment = new Equipment();

            if (isEditMode) {
                equipment.setId(equipmentToEdit.getId());
                equipment.setAvailableQuantity(equipmentToEdit.getAvailableQuantity() + (totalQty - equipmentToEdit.getTotalQuantity()));
                if (equipment.getAvailableQuantity() < 0) {
                    equipment.setAvailableQuantity(0);
                }
            } else {
                equipment.setAvailableQuantity(totalQty);
            }

            equipment.setName(name);
            equipment.setCategory(category);
            equipment.setDescription(description);
            equipment.setTotalQuantity(totalQty);
            equipment.setCondition(condition);
            equipment.setLocation(location);

            boolean success;
            if (isEditMode) {
                success = equipmentDAO.update(equipment);
            } else {
                success = equipmentDAO.create(equipment) > 0;
            }

            if (success) {
                saved = true;
                if (isEditMode) {
                    ActivityLogger.logUpdate("Equipment", equipment.getId(), "Updated equipment: " + name);
                } else {
                    ActivityLogger.logCreate("Equipment", equipment.getId(), "Created equipment: " + name);
                }
                if (dialogStage != null) {
                    dialogStage.close();
                }
            } else {
                AlertHelper.showError("Error", "Failed to save equipment. Please try again.");
            }
        } catch (Exception e) {
            AlertHelper.showError("Error", "An error occurred: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        saved = false;
        if (dialogStage != null) {
            dialogStage.close();
        }
    }
}
