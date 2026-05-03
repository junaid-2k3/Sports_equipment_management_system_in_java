package com.sems.controller;

import com.sems.dao.UserDAO;
import com.sems.model.User;
import com.sems.util.ActivityLogger;
import com.sems.util.AlertHelper;
import com.sems.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Label errorLabel;

    private UserDAO userDAO;

    @FXML
    public void initialize() {
        userDAO = new UserDAO();
        errorLabel.setVisible(false);
        errorLabel.setText("");

        usernameField.setOnAction(event -> handleLogin());
        passwordField.setOnAction(event -> handleLogin());
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter both username and password");
            errorLabel.setVisible(true);
            return;
        }

        try {
            User user = userDAO.authenticate(username, password);

            if (user != null) {
                SessionManager.getInstance().setCurrentUser(user);
                ActivityLogger.logLogin();
                errorLabel.setVisible(false);

                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/DashboardView.fxml"));
                    Parent root = loader.load();
                    Stage stage = (Stage) loginButton.getScene().getWindow();
                    stage.setTitle("Sports Equipment Management System - Dashboard");
                    stage.setScene(new Scene(root, 1200, 800));
                    stage.setResizable(true);
                    stage.show();
                } catch (IOException e) {
                    AlertHelper.showError("Navigation Error", "Failed to load dashboard: " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                errorLabel.setText("Invalid username or password. Please try again.");
                errorLabel.setVisible(true);
                passwordField.clear();
            }
        } catch (Exception e) {
            AlertHelper.showError("Login Error", "An error occurred during login: " + e.getMessage());
            errorLabel.setText("Login failed. Please try again.");
            errorLabel.setVisible(true);
        }
    }
}
