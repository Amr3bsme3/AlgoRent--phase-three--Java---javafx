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

public class ShopOwnerComplaintsController extends BaseController {

    @FXML private Button shopDashboardButton;
    @FXML private Button addShopButton;
    @FXML private Button addOfferButton;
    @FXML private Button scanGiftCardButton;
    @FXML private Button complaintsButton;
    @FXML private Button notificationsButton;
    @FXML private Button logoutButton;

    // Form fields
    @FXML private TextField titleField;
    @FXML private ComboBox<String> problemTypeComboBox;
    @FXML private TextArea descriptionArea;
    @FXML private Button submitButton;
    @FXML private Label greetingLabel;
    @FXML private Label userIdLabel;

    public void initialize() {
        // Initialize navigation buttons with null checks
        if (shopDashboardButton != null) {
            shopDashboardButton.setOnAction(event -> openShopHomepageScene());
        } else {
            System.err.println("Error: shopDashboardButton is null!");
        }

        if (addShopButton != null) {
            addShopButton.setOnAction(event -> openAddShopScene());
        } else {
            System.err.println("Error: addShopButton is null!");
        }

        if (addOfferButton != null) {
            addOfferButton.setOnAction(event -> openAddOfferScene());
        } else {
            System.err.println("Error: addOfferButton is null!");
        }

        if (scanGiftCardButton != null) {
            scanGiftCardButton.setOnAction(event -> openScanGiftCardScene());
        } else {
            System.err.println("Error: scanGiftCardButton is null!");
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
            userIdLabel.setText("User ID: " + currentUserId);
        } else {
            System.err.println("Error: greetingLabel or userIdLabel is null!");
        }
    }

    private void initializeForm() {
        // Initialize problem type combo box for ShopOwner
        if (problemTypeComboBox != null) {
            problemTypeComboBox.getItems().addAll("Shop Not Accepted", "Rental Delay", "Other");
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
        if ("Shop Not Accepted".equals(problemType)) {
            priority = "2";
        } else if ("Rental Delay".equals(problemType)) {
            priority = "1";
        }

        try {
            // Get current user ID
            int userId = getCurrentUserId();

            try (Connection connection = DatabaseConnection.getConnection()) {
                // Insert new complaint without userType
                String sql = "INSERT INTO Complins (Priority, ProblemType, Description, users_id, created_at, status) " +
                        "VALUES (?, ?, ?, ?, GETDATE(), 'Open')";

                PreparedStatement statement = connection.prepareStatement(sql);
                statement.setString(1, priority); // Maps to Priority
                statement.setString(2, problemType); // Maps to ProblemType
                statement.setString(3, descriptionArea.getText()); // Maps to Description
                statement.setInt(4, userId); // Maps to users_id

                int rowsInserted = statement.executeUpdate();
                if (rowsInserted > 0) {
                    showAlert("Success", "Complaint submitted successfully!", Alert.AlertType.INFORMATION);
                    clearForm();
                    openShopHomepageScene();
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

    void openShopHomepageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/ShopOwnerHomepage.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) shopDashboardButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Shop Owner Homepage");
            stage.show();
            System.out.println("Shop Owner Homepage loaded successfully");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Shop Owner Homepage: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openAddShopScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/AddShop.fxml"));
            Parent root = fxmlLoader.load();
            AddShopController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            controller.setHostServices(null);
            Stage stage = (Stage) addShopButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Add Shop");
            stage.show();
            System.out.println("Add Shop loaded successfully");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Add Shop: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openAddOfferScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/AddOffer.fxml"));
            Parent root = fxmlLoader.load();
            AddOfferController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            controller.setHostServices(null);
            Stage stage = (Stage) addOfferButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Add Offer");
            stage.show();
            System.out.println("Add Offer loaded successfully");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Add Offer: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openScanGiftCardScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/ScanGiftCard.fxml"));
            Parent root = fxmlLoader.load();
            ScanGiftCardController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            controller.setHostServices(null);
            Stage stage = (Stage) scanGiftCardButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Scan Gift Card");
            stage.show();
            System.out.println("Scan Gift Card loaded successfully");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Scan Gift Card: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openComplaintsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/ShopOwnerComplaints.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) complaintsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Complaints");
            stage.show();
            System.out.println("Complaints loaded successfully");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Complaints: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openNotificationsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/notifications_offers.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) notificationsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Notifications");
            stage.show();
            System.out.println("Notifications loaded successfully");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Notifications: " + e.getMessage(), Alert.AlertType.ERROR);
        }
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
            showAlert("Navigation Error", "Failed to load login page: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
}