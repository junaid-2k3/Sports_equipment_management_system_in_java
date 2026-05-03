package com.sems.controller;

import com.sems.dao.UserDAO;
import com.sems.model.User;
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

public class UserManagementController {

    @FXML
    private TableView<User> userTable;

    @FXML
    private TableColumn<User, Integer> userIdColumn;

    @FXML
    private TableColumn<User, String> usernameColumn;

    @FXML
    private TableColumn<User, String> fullNameColumn;

    @FXML
    private TableColumn<User, String> roleColumn;

    @FXML
    private TableColumn<User, String> emailColumn;

    @FXML
    private TableColumn<User, String> phoneColumn;

    @FXML
    private TableColumn<User, String> activeColumn;

    @FXML
    private TextField searchField;

    @FXML
    private Button addUserButton;

    @FXML
    private Button editButton;

    @FXML
    private Button deleteUserButton;

    @FXML
    private Button toggleActiveBtn;

    private UserDAO userDAO;
    private ObservableList<User> userList;

    @FXML
    public void initialize() {
        userDAO = new UserDAO();
        userList = FXCollections.observableArrayList();

        setupTableColumns();
        loadUsers();
    }

    private void setupTableColumns() {
        userIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        activeColumn.setCellValueFactory(cellData -> {
            User user = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(user.isActive() ? "Active" : "Inactive");
        });
    }

    @FXML
    private void loadUsers() {
        try {
            List<User> users = userDAO.findAll();
            userList.setAll(users);
            userTable.setItems(userList);
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to load users: " + e.getMessage());
        }
    }

    @FXML
    private void handleAddUser() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/UserDialogView.fxml"));
            Parent root = loader.load();

            UserDialogController dialogController = loader.getController();

            Stage dialogStage = new Stage();
            dialogController.setDialogStage(dialogStage);

            dialogStage.setTitle("Add New User");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(root));
            dialogStage.setResizable(false);
            dialogStage.showAndWait();

            if (dialogController.isSaved()) {
                loadUsers();
                AlertHelper.showSuccess("Success", "User added successfully.");
            }
        } catch (IOException e) {
            AlertHelper.showError("Error", "Failed to open user dialog: " + e.getMessage());
        }
    }

    @FXML
    private void handleEdit() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select a user to edit.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/UserDialogView.fxml"));
            Parent root = loader.load();

            UserDialogController dialogController = loader.getController();
            dialogController.setEditMode(selected);

            Stage dialogStage = new Stage();
            dialogController.setDialogStage(dialogStage);

            dialogStage.setTitle("Edit User");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(root));
            dialogStage.setResizable(false);
            dialogStage.showAndWait();

            if (dialogController.isSaved()) {
                loadUsers();
                AlertHelper.showSuccess("Success", "User updated successfully.");
            }
        } catch (IOException e) {
            AlertHelper.showError("Error", "Failed to open user dialog: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select a user to delete.");
            return;
        }

        if (selected.getId() == com.sems.util.SessionManager.getInstance().getCurrentUser().getId()) {
            AlertHelper.showWarning("Cannot Delete", "You cannot delete your own account.");
            return;
        }

        boolean confirmed = AlertHelper.showConfirmation(
            "Confirm Delete",
            "Are you sure you want to delete user '" + selected.getUsername() + "'? This action cannot be undone."
        );

        if (confirmed) {
            try {
                boolean success = userDAO.delete(selected.getId());
                if (success) {
                    loadUsers();
                    AlertHelper.showSuccess("Success", "User deleted successfully.");
                } else {
                    AlertHelper.showError("Error", "Failed to delete user.");
                }
            } catch (Exception e) {
                AlertHelper.showError("Error", "An error occurred while deleting: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleToggleActive() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select a user to toggle active status.");
            return;
        }

        if (selected.getId() == com.sems.util.SessionManager.getInstance().getCurrentUser().getId()) {
            AlertHelper.showWarning("Cannot Deactivate", "You cannot deactivate your own account.");
            return;
        }

        String action = selected.isActive() ? "deactivate" : "activate";
        boolean confirmed = AlertHelper.showConfirmation(
            "Confirm " + action.substring(0, 1).toUpperCase() + action.substring(1),
            "Are you sure you want to " + action + " user '" + selected.getUsername() + "'?"
        );

        if (confirmed) {
            try {
                boolean success = userDAO.toggleActive(selected.getId());
                if (success) {
                    loadUsers();
                    AlertHelper.showSuccess("Success", "User " + action + "d successfully.");
                } else {
                    AlertHelper.showError("Error", "Failed to toggle user status.");
                }
            } catch (Exception e) {
                AlertHelper.showError("Error", "An error occurred: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadUsers();
            return;
        }

        try {
            List<User> results = userDAO.search(keyword);
            userList.setAll(results);
            userTable.setItems(userList);

            if (results.isEmpty()) {
                AlertHelper.showInfo("Search Results", "No users found matching '" + keyword + "'");
            }
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to search users: " + e.getMessage());
        }
    }
}
