package com.sems.controller;

import com.sems.dao.UserDAO;
import com.sems.model.Admin;
import com.sems.model.Coach;
import com.sems.model.StoreManager;
import com.sems.model.Student;
import com.sems.model.Teacher;
import com.sems.model.User;
import com.sems.util.AlertHelper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class UserDialogController {

    @FXML
    private TextField usernameField;

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField phoneField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private ComboBox<String> roleCombo;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    private static User userToEdit;
    private static Stage dialogStage;
    private static boolean saved;

    private UserDAO userDAO;
    private boolean isEditMode;

    @FXML
    public void initialize() {
        userDAO = new UserDAO();
        saved = false;
        isEditMode = false;

        roleCombo.getItems().addAll(
            "admin",
            "student",
            "teacher",
            "coach",
            "store_manager",
            "maintenance"
        );
    }

    public void setEditMode(User user) {
        isEditMode = true;
        userToEdit = user;

        usernameField.setText(user.getUsername());
        fullNameField.setText(user.getFullName());
        emailField.setText(user.getEmail());
        phoneField.setText(user.getPhone());
        passwordField.setText(user.getPassword());
        roleCombo.setValue(user.getRole());
    }

    public void setDialogStage(Stage stage) {
        dialogStage = stage;
    }

    public boolean isSaved() {
        return saved;
    }

    @FXML
    private void handleSave() {
        String username = usernameField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = passwordField.getText().trim();
        String role = roleCombo.getValue();

        if (username.isEmpty()) {
            AlertHelper.showWarning("Validation Error", "Username is required.");
            return;
        }

        if (fullName.isEmpty()) {
            AlertHelper.showWarning("Validation Error", "Full name is required.");
            return;
        }

        if (!isEditMode && password.isEmpty()) {
            AlertHelper.showWarning("Validation Error", "Password is required for new users.");
            return;
        }

        if (role == null) {
            AlertHelper.showWarning("Validation Error", "Please select a role.");
            return;
        }

        if (!email.isEmpty() && !isValidEmail(email)) {
            AlertHelper.showWarning("Validation Error", "Please enter a valid email address.");
            return;
        }

        try {
            User user;
            if (isEditMode) {
                user = userToEdit;
                user.setUsername(username);
                user.setFullName(fullName);
                user.setEmail(email);
                user.setPhone(phone);
                user.setRole(role);
                if (password.isEmpty()) {
                    user.setPassword(userToEdit.getPassword());
                } else {
                    user.setPassword(password);
                }
            } else {
                switch (role) {
                    case "student": user = new Student(username, password, fullName, email, phone); break;
                    case "teacher": user = new Teacher(username, password, fullName, email, phone); break;
                    case "coach": user = new Coach(username, password, fullName, email, phone); break;
                    case "store_manager": user = new StoreManager(username, password, fullName, email, phone); break;
                    case "maintenance": user = new Admin(username, password, fullName, email, phone); break;
                    default: user = new Admin(username, password, fullName, email, phone); break;
                }
                user.setRole(role);
            }

            boolean success;
            if (isEditMode) {
                success = userDAO.update(user);
            } else {
                success = userDAO.create(user);
            }

            if (success) {
                saved = true;
                if (dialogStage != null) {
                    dialogStage.close();
                }
            } else {
                AlertHelper.showError("Error", "Failed to save user. Username may already exist.");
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

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return email.matches(emailRegex);
    }
}
