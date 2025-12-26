package com.example.demo3;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class FixerHomepageController extends BaseController {

    @FXML private Button dashboardButton;
    @FXML private Button acceptedRequestsButton;
    @FXML private Button requestsButton; // Renamed from scheduleButton
    @FXML private Button rateButton1;
    @FXML private Button notificationsButton;
    @FXML private Button logoutButton;
    @FXML private Label welcomeLabel;
    @FXML private Button complaintsButton;

    private static final String ACTIVE_STYLE = "-fx-background-color: #3B82F6; -fx-font-family: 'System'; -fx-font-size: 14px; -fx-padding: 0 25; -fx-text-fill: white; -fx-alignment: center-left; -fx-background-radius: 8; -fx-cursor: hand;";
    private static final String INACTIVE_STYLE = "-fx-background-color: transparent; -fx-font-family: 'System'; -fx-font-size: 14px; -fx-padding: 0 25; -fx-text-fill: #D1D5DB; -fx-alignment: center-left; -fx-background-radius: 8; -fx-cursor: hand;";

    @FXML
    public void initialize() {
        setButtonStyles(dashboardButton);

        dashboardButton.setOnAction(event -> openHomePageScene());
        acceptedRequestsButton.setOnAction(event -> openAcceptedRequestsScene());
        requestsButton.setOnAction(event -> openRequestsPageScene()); // Updated method
        rateButton1.setOnAction(event -> openratePageScene());
        notificationsButton.setOnAction(event -> openNotificationsScene());
        complaintsButton.setOnAction(event -> openComplaintsScene());
        logoutButton.setOnAction(event -> logout());
        if (currentUserId != 0) {
            updateWelcomeMessage();
        }
    }

    @Override
    protected void initializeAfterUserIdSet() {
        updateWelcomeMessage();
    }

    private void setButtonStyles(Button activeButton) {
        dashboardButton.setStyle(INACTIVE_STYLE);
        acceptedRequestsButton.setStyle(INACTIVE_STYLE);
        requestsButton.setStyle(INACTIVE_STYLE);
        logoutButton.setStyle("-fx-background-color: transparent; -fx-font-family: 'System'; -fx-font-size: 14px; -fx-padding: 0 25; -fx-text-fill: #EF4444; -fx-alignment: center-left; -fx-background-radius: 8; -fx-cursor: hand;");

        activeButton.setStyle(ACTIVE_STYLE);
    }

    private void updateWelcomeMessage() {
        String userName = getUserName(currentUserId);
        if (userName != null) {
            welcomeLabel.setText("Hello " + userName + ", User No.: " + currentUserId);
        } else {
            welcomeLabel.setText("Hello Fixer, User No.: " + currentUserId);
        }
    }

    private String getUserName(int userId) {
        String userName = null;
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT name FROM [dbo].[Users] WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                userName = rs.getString("name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return userName;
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

    void openRequestsPageScene() { // Renamed from openScheduleScene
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

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}