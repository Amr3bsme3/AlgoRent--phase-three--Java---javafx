package com.example.demo3;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class FixerComplaintsController extends BaseController {

    @FXML private Button dashboardButton;
    @FXML private Button acceptedRequestsButton;
    @FXML private Button requestsButton;
    @FXML private Button complaintsButton;
    @FXML private Button notificationsButton;
//    @FXML private Button topRatedButton;
    @FXML private Button logoutButton;

    @FXML private Button rateButton1;

    // Form fields
    @FXML private TextField titleField;
    @FXML private ComboBox<String> problemTypeComboBox;
    @FXML private TextArea descriptionArea;
    @FXML private Button submitButton;
    @FXML private Label greetingLabel;
    @FXML private Label userIdLabel;

    private static final String ACTIVE_STYLE = "-fx-background-color: #3B82F6; -fx-font-family: 'System'; -fx-font-size: 14px; -fx-padding: 0 25; -fx-text-fill: white; -fx-alignment: center-left; -fx-background-radius: 8; -fx-cursor: hand;";
    private static final String INACTIVE_STYLE = "-fx-background-color: transparent; -fx-font-family: 'System'; -fx-font-size: 14px; -fx-padding: 0 25; -fx-text-fill: #D1D5DB; -fx-alignment: center-left; -fx-background-radius: 8; -fx-cursor: hand;";

    public void initialize() {
        // Set button styles
        setButtonStyles(complaintsButton);

        // Initialize navigation buttons
        dashboardButton.setOnAction(event -> openHomePageScene());
        acceptedRequestsButton.setOnAction(event -> openAcceptedRequestsScene());
        requestsButton.setOnAction(event -> openRequestsPageScene());
        complaintsButton.setOnAction(event -> openComplaintsScene());
        notificationsButton.setOnAction(event -> openNotificationsScene());
//        topRatedButton.setOnAction(event -> openTopRatedScene());
        rateButton1.setOnAction(event -> openratePageScene());
        logoutButton.setOnAction(event -> logout());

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
            userIdLabel.setText("User ID: " + currentUserId);
        } else {
            System.err.println("Error: greetingLabel or userIdLabel is null!");
        }
    }

    private void setButtonStyles(Button activeButton) {
        dashboardButton.setStyle(INACTIVE_STYLE);
        acceptedRequestsButton.setStyle(INACTIVE_STYLE);
        requestsButton.setStyle(INACTIVE_STYLE);
        complaintsButton.setStyle(INACTIVE_STYLE);
        notificationsButton.setStyle(INACTIVE_STYLE);
//        topRatedButton.setStyle(INACTIVE_STYLE);
        logoutButton.setStyle("-fx-background-color: transparent; -fx-font-family: 'System'; -fx-font-size: 14px; -fx-padding: 0 25; -fx-text-fill: #EF4444; -fx-alignment: center-left; -fx-background-radius: 8; -fx-cursor: hand;");

        activeButton.setStyle(ACTIVE_STYLE);
    }

    private void initializeForm() {
        // Initialize problem type combo box for Fixer
        if (problemTypeComboBox != null) {
            problemTypeComboBox.getItems().addAll("Repair Delay", "Tool Unavailable", "Other");
        }
    }

    private void submitComplaint() {
        // Validate inputs
        if (titleField == null || descriptionArea == null || problemTypeComboBox == null) {
            showAlert("Error", "Form fields are not properly initialized", Alert.AlertType.ERROR);
            return;
        }

        if (titleField.getText().isEmpty() || descriptionArea.getText().isEmpty() ||
                problemTypeComboBox.getValue() == null) {
            showAlert("Error", "Please fill all required fields", Alert.AlertType.ERROR);
            return;
        }

        // Determine priority automatically based on problem type
        String priority = "3"; // Default priority
        String problemType = problemTypeComboBox.getValue();
        if ("Repair Delay".equals(problemType)) {
            priority = "2";
        } else if ("Tool Unavailable".equals(problemType)) {
            priority = "1";
        }

        try {
            // Get current user ID
            int userId = getCurrentUserId();

            try (Connection connection = DatabaseConnection.getConnection()) {
                // Insert new complaint without userType
                String sql = "INSERT INTO Complins (Priority, ProblemType, Description, users_id, created_at, status) " +
                        "VALUES (?, ?, ?, ?, GETDATE(), 'In Progress')";

                PreparedStatement statement = connection.prepareStatement(sql);
                statement.setString(1, priority); // Maps to Priority
                statement.setString(2, problemType); // Maps to ProblemType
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
    }

    void openHomePageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/FixerHomepage.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) dashboardButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Fixer Homepage");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Fixer Homepage: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openAcceptedRequestsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/AcceptedRequests.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) acceptedRequestsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Accepted Requests");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Accepted Requests: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openRequestsPageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/RequestsPage.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) requestsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Requests");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Requests Page: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openComplaintsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/FixerComplaints.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) complaintsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Complaints");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Complaints: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openNotificationsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/NotificationFixer.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) notificationsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Notifications");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Notifications: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }


    void openratePageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/FixerRatingView.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) rateButton1.getScene().getWindow();
            stage.setScene(new Scene(root, 400, 500));
            stage.setTitle("Requests");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Requests Page: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }


//    void openTopRatedScene() {
//        try {
//            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/TopRated.fxml"));
//            Parent root = fxmlLoader.load();
//            BaseController controller = fxmlLoader.getController();
//            controller.setUserId(currentUserId);
//            Stage stage = (Stage) topRatedButton.getScene().getWindow();
//            stage.setScene(new Scene(root, 1200, 750));
//            stage.setTitle("Top Rated Fixers");
//            stage.show();
//        } catch (IOException e) {
//            e.printStackTrace();
//            showAlert("Navigation Error", "Failed to load Top Rated Fixers: " + e.getMessage(), Alert.AlertType.ERROR);
//        }
//    }






    void logout() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/login.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(new Scene(root, 450, 580));
            stage.setTitle("Login");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Login: " + e.getMessage(), Alert.AlertType.ERROR);
        } catch (NullPointerException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Logout button or its scene is null!", Alert.AlertType.ERROR);
        }
    }
}