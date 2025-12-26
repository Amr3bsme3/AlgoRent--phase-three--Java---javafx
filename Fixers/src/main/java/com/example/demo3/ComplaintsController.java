package com.example.demo3;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;

public class ComplaintsController extends BaseController {

    @FXML
    private Button dashboardButton;
    @FXML
    private Button addApartmentButton;
    @FXML
    private Button showApartmentButton;
    @FXML
    private Button chatButton;
    @FXML
    private Button complaintsButton;
    @FXML
    private Button notificationsButton;
    @FXML
    private Button logoutButton;

    // Form fields
    @FXML
    private TextField titleField;
    @FXML
    private ComboBox<String> problemTypeComboBox;
    @FXML
    private ComboBox<String> priorityComboBox;
    @FXML
    private TextArea descriptionArea;
    @FXML
    private Button submitButton;
    @FXML
    private Label greetingLabel;
    @FXML
    private Label userIdLabel;

    public void initialize() {
        // Initialize navigation buttons with null checks
        if (dashboardButton != null) {
            dashboardButton.setOnAction(event -> openHomePageScene());
        } else {
            System.err.println("Error: dashboardButton is null!");
        }

        if (addApartmentButton != null) {
            addApartmentButton.setOnAction(event -> openAddApartmentScene());
        } else {
            System.err.println("Error: addApartmentButton is null!");
        }

        if (showApartmentButton != null) {
            showApartmentButton.setOnAction(event -> openShowApartmentScene());
        } else {
            System.err.println("Error: showApartmentButton is null!");
        }

        if (chatButton != null) {
            chatButton.setOnAction(event -> openChatScene());
        } else {
            System.err.println("Error: chatButton is null!");
        }

        if (complaintsButton != null) {
            complaintsButton.setOnAction(event -> openComplaintsScene());
        } else {
            System.err.println("Error: complaintsButton is null!");
        }

        if (notificationsButton != null) {
            notificationsButton.setOnAction(event -> openNotificationsScene());
        } else {
            System.err.println("Error: notificationsButton is null!");
        }

        if (logoutButton != null) {
            logoutButton.setOnAction(event -> logout());
        } else {
            System.err.println("Error: logoutButton is null!");
        }

        // Initialize form components
        initializeForm();

        // Set up submit button action
        if (submitButton != null) {
            submitButton.setOnAction(event -> submitComplaint());
        } else {
            System.err.println("Error: submitButton is null!");
        }
    }

    @Override
    protected void initializeAfterUserIdSet() {
        if (greetingLabel != null && userIdLabel != null) {
            greetingLabel.setText("Welcome! ");
            userIdLabel.setText("User ID : " + currentUserId);
        } else {
            System.err.println("Error: greetingLabel or userIdLabel is null!");
        }
    }

    private void initializeForm() {
        // Initialize problem type combo box
        if (problemTypeComboBox != null) {
            problemTypeComboBox.getItems().addAll("Apartment Not Accepted", "Delayed Acceptance", "Other");
            // Add listener to auto-set priority based on problem type
            problemTypeComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
                if (newValue != null && priorityComboBox != null) {
                    if (newValue.equals("Apartment Not Accepted")) {
                        priorityComboBox.setValue("2");
                    } else if (newValue.equals("Delayed Acceptance")) {
                        priorityComboBox.setValue("1");
                    } else if (newValue.equals("Other")) {
                        priorityComboBox.setValue("3");
                    }
                }
            });
        }

        // Initialize priority combo box (for display purposes, but disabled)
        if (priorityComboBox != null) {
            priorityComboBox.getItems().addAll("1", "2", "3");
        }
    }

    private void submitComplaint() {
        // Validate inputs
        if (titleField == null || descriptionArea == null || problemTypeComboBox == null || priorityComboBox == null) {
            showAlert("Error", "Form fields are not properly initialized", Alert.AlertType.ERROR);
            return;
        }

        if (titleField.getText().isEmpty() || descriptionArea.getText().isEmpty() ||
                problemTypeComboBox.getValue() == null) {
            showAlert("Error", "Please fill all required fields", Alert.AlertType.ERROR);
            return;
        }

        try {
            // Get current user ID
            int userId = getCurrentUserId();

            try (Connection connection = DatabaseConnection.getConnection()) {
                // Insert new complaint with correct column names based on the Complins table structure
                String sql = "INSERT INTO Complins (Priority, ProblemType, Description, users_id) " +
                        "VALUES (?, ?, ?, ?)";

                PreparedStatement statement = connection.prepareStatement(sql);
                statement.setString(1, priorityComboBox.getValue()); // Maps to Priority
                statement.setString(2, problemTypeComboBox.getValue()); // Maps to ProblemType
                statement.setString(3, descriptionArea.getText()); // Maps to Description
                statement.setInt(4, userId); // Maps to users_id

                int rowsInserted = statement.executeUpdate();
                if (rowsInserted > 0) {
                    showAlert("Success", "Complaint submitted successfully!", Alert.AlertType.INFORMATION);
                    clearForm();
                    openHomePageScene();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to submit complaint: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private int getCurrentUserId() {
        return currentUserId;
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearForm() {
        if (titleField != null) titleField.clear();
        if (descriptionArea != null) descriptionArea.clear();
        if (problemTypeComboBox != null) problemTypeComboBox.getSelectionModel().clearSelection();
        if (priorityComboBox != null) priorityComboBox.getSelectionModel().clearSelection();
    }

    void openComplaintsScene() {
        loadScene("/com/example/demo3/Complaints.fxml", "Complaints", complaintsButton);
    }

    void openAddApartmentScene() {
        loadScene("/com/example/demo3/AddApartment.fxml", "Add Apartment", addApartmentButton);
    }

    void openShowApartmentScene() {
        loadScene("/com/example/demo3/DisplayApartments.fxml", "Display Apartments", showApartmentButton);
    }

    void openHomePageScene() {
        loadScene("/com/example/demo3/HomePage.fxml", "Home Page", dashboardButton);
    }

    private void openChatScene() {
        loadScene("/com/example/demo3/Chat.fxml", "Chat", chatButton);
    }

    void openNotificationsScene() {
        loadScene("/com/example/demo3/NotificationApartment.fxml", "Notifications", notificationsButton);
    }

    void logout() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/login.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(new Scene(root, 450, 580));
            stage.setTitle("Login");
            stage.show();
            System.out.println("Logged out successfully");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load login page: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void loadScene(String fxmlPath, String title, Button sourceButton) {
        try {
            if (sourceButton == null || sourceButton.getScene() == null) {
                System.err.println("Error: Source button or its scene is null!");
                showAlert("Navigation Error", "Source button or its scene is null!", Alert.AlertType.ERROR);
                return;
            }

            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource(fxmlPath));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) sourceButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle(title);
            stage.show();
            System.out.println(title + " loaded successfully from " + fxmlPath);
        } catch (IOException e) {
            System.err.println("Failed to load " + title);
            System.err.println("Error: " + e.getMessage());
            System.err.println("Attempted to load: " + fxmlPath);
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load " + title + ": " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
}