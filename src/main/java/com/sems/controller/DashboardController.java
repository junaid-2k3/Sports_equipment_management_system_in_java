package com.sems.controller;

import com.sems.util.AlertHelper;
import com.sems.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.geometry.Pos;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class DashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Button logoutButton;

    @FXML
    private VBox contentArea;

    @FXML
    private Button navEquipmentBtn;

    @FXML
    private Button navRequestsBtn;

    @FXML
    private Button navIssueReturnBtn;

    @FXML
    private Button navMaintenanceBtn;

    @FXML
    private Button navReportsBtn;

    @FXML
    private Button navUserManagementBtn;

    @FXML
    public void initialize() {
        setupWelcomeMessage();
        setupRoleBasedVisibility();
        loadDefaultView();
    }

    private void setupWelcomeMessage() {
        if (SessionManager.getInstance().isLoggedIn()) {
            String fullName = SessionManager.getInstance().getCurrentUser().getFullName();
            String role = SessionManager.getInstance().getCurrentUser().getRole();
            welcomeLabel.setText("Welcome, " + fullName + " (" + role + ")");
        } else {
            welcomeLabel.setText("Welcome");
        }
    }

    private void setupRoleBasedVisibility() {
        String role = SessionManager.getInstance().getCurrentUserRole();

        if (role != null) {
            boolean isAdmin = role.equalsIgnoreCase("admin");
            boolean isStoreManager = role.equalsIgnoreCase("store_manager");

            navUserManagementBtn.setVisible(isAdmin);
            navUserManagementBtn.setManaged(isAdmin);

            boolean canAccessReports = isAdmin || isStoreManager;
            navReportsBtn.setVisible(canAccessReports);
            navReportsBtn.setManaged(canAccessReports);
        }
    }

    private void loadDefaultView() {
        handleNavigateToEquipment();
    }

    @FXML
    private void handleNavigateToEquipment() {
        loadView("/views/EquipmentView.fxml", "Equipment Management");
    }

    @FXML
    private void handleNavigateToRequests() {
        String role = SessionManager.getInstance().getCurrentUserRole();
        if (role != null && (role.equalsIgnoreCase("admin") || role.equalsIgnoreCase("store_manager"))) {
            loadView("/views/ApprovalView.fxml", "Request Approval");
        } else {
            loadView("/views/RequestView.fxml", "Equipment Requests");
        }
    }

    @FXML
    private void handleNavigateToIssueReturn() {
        loadView("/views/IssueReturnView.fxml", "Issue & Return Equipment");
    }

    @FXML
    private void handleNavigateToMaintenance() {
        loadView("/views/MaintenanceView.fxml", "Maintenance Management");
    }

    @FXML
    private void handleNavigateToReports() {
        loadView("/views/ReportView.fxml", "Reports");
    }

    @FXML
    private void handleNavigateToUserManagement() {
        loadView("/views/UserManagementView.fxml", "User Management");
    }

    private void loadView(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();
            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);
            VBox.setVgrow(view, Priority.ALWAYS);
        } catch (IOException e) {
            AlertHelper.showError("Navigation Error", "Failed to load " + title + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().logout();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/LoginView.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setTitle("Sports Equipment Management System - Login");
            stage.setScene(new Scene(root, 450, 350));
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            AlertHelper.showError("Logout Error", "Failed to return to login: " + e.getMessage());
        }
    }
}
