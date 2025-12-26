package com.example.dashboard;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class ComplainController {

    @FXML
    private Label welcomeLabel;
    @FXML
    private Button analyticsButton;
    @FXML
    private Button dashboardButton;
    @FXML
    private Button usersButton;
    @FXML
    private Button historyButton;
    @FXML
    private Button ticketsButton;
    @FXML
    private Button saleListButton;
    @FXML
    private Button reportsButton;
    @FXML
    private Button settingsButton;
    @FXML
    private Button services_button;
    @FXML
    private Button toprate_button;
    @FXML
    private Button Complain_button;
    @FXML
    private ComboBox<String> problemTypeComboBox;
    @FXML
    private TextArea descriptionTextArea;
    @FXML
    private Button submitButton;
    @FXML
    private Button viewStatusButton;

    @FXML
    private Button rec_button1;

    private int userId = SessionManager.getInstance().getUserId();

    public void initialize() {
        // Populate ComboBox with problem types
        problemTypeComboBox.setItems(FXCollections.observableArrayList(
                "Booking Failed",
                "Booking Confirmation Delay",
                "Unable to Cancel Booking",
                "Gift Card Not Working"
        ));

        // Set button actions
        usersButton.setOnAction(event -> openUserScene());
        historyButton.setOnAction(event -> openHistoryScene());
        dashboardButton.setOnAction(event -> openHomePageScene());
        analyticsButton.setOnAction(event -> openAnalyticsScene());
        ticketsButton.setOnAction(event -> openTicketScene());
        saleListButton.setOnAction(event -> openSaleListScene());
        reportsButton.setOnAction(event -> openReportsScene());
        settingsButton.setOnAction(event -> openSettingsScene());
        services_button.setOnAction(event -> openServicesScene());
        toprate_button.setOnAction(event -> openChatBotScene());
        Complain_button.setOnAction(event -> openComplainScene());
        submitButton.setOnAction(event -> handleSubmitComplaint());
        viewStatusButton.setOnAction(event -> handleViewComplaintStatus());
        rec_button1.setOnAction(actionEvent -> openRecScene());
    }

    private void handleSubmitComplaint() {
        String problemType = problemTypeComboBox.getValue();
        String description = descriptionTextArea.getText().trim();

        // Validate input
        if (problemType == null) {
            showAlert(Alert.AlertType.ERROR, "Error", "Please select a problem type.");
            return;
        }
        if (description.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Error", "Please enter a description.");
            return;
        }

        // Determine priority based on problem type
        int priority;
        switch (problemType) {
            case "Booking Failed":
                priority = 3;
                break;
            case "Booking Confirmation Delay":
            case "Unable to Cancel Booking":
                priority = 2;
                break;
            case "Gift Card Not Working":
                priority = 1;
                break;
            default:
                priority = 1; // Fallback
        }

        // Insert complaint into database
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO Complins (Priority, ProblemType, Description, users_id, created_at, status) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, priority);
            stmt.setString(2, problemType);
            stmt.setString(3, description);
            stmt.setInt(4, userId);
            stmt.setTimestamp(5, java.sql.Timestamp.valueOf(LocalDateTime.now()));
            stmt.setString(6, "In Progress"); // Set status to 'In Progress'

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Complaint submitted successfully.");
                // Clear form
                problemTypeComboBox.setValue(null);
                descriptionTextArea.clear();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to submit complaint.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Error submitting complaint: " + e.getMessage());
        }
    }

    private void handleViewComplaintStatus() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT complinsID, ProblemType, Description, status, created_at FROM Complins WHERE users_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            StringBuilder statusMessage = new StringBuilder();
            boolean hasComplaints = false;

            while (rs.next()) {
                hasComplaints = true;
                int complaintId = rs.getInt("complinsID");
                String problemType = rs.getString("ProblemType");
                String description = rs.getString("Description");
                String status = rs.getString("status");
                String createdAt = rs.getTimestamp("created_at").toString();

                statusMessage.append(String.format(
                        "Complaint ID: %d\nProblem Type: %s\nDescription: %s\nStatus: %s\nCreated At: %s\n\n",
                        complaintId, problemType, description, status, createdAt
                ));
            }

            if (hasComplaints) {
                showAlert(Alert.AlertType.INFORMATION, "Complaint Status", statusMessage.toString());
            } else {
                showAlert(Alert.AlertType.INFORMATION, "Complaint Status", "No complaints found for your account.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Error retrieving complaint status: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().setMinHeight(100); // Ensure popup is large enough for content
        alert.getDialogPane().setMinWidth(400); // Ensure popup is wide enough
        alert.showAndWait();
    }

    void openUserScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("user-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userStage = (Stage) usersButton.getScene().getWindow();
            userStage.setScene(new Scene(root, 1200, 750));
            userStage.setTitle("Apartments View " + userId);
            userStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading User View");
        }
    }

    void openHistoryScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("History.fxml"));
            Parent root = fxmlLoader.load();
            Stage userStage = (Stage) historyButton.getScene().getWindow();
            userStage.setScene(new Scene(root, 1200, 750));
            userStage.setTitle("History " + userId);
            userStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading History View");
        }
    }

    void openHomePageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("HomePage.fxml"));
            Parent root = fxmlLoader.load();
            Stage userStage = (Stage) dashboardButton.getScene().getWindow();
            userStage.setScene(new Scene(root, 1200, 750));
            userStage.setTitle("Home Page " + userId);
            userStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Home Page View");
        }
    }

    void openAnalyticsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userStage = (Stage) analyticsButton.getScene().getWindow();
            userStage.setScene(new Scene(root, 1200, 750));
            userStage.setTitle("Analytics " + userId);
            userStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Analytics View");
        }
    }

    void openTicketScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Ticket.fxml"));
            Parent root = fxmlLoader.load();
            Stage userStage = (Stage) ticketsButton.getScene().getWindow();
            userStage.setScene(new Scene(root, 1200, 750));
            userStage.setTitle("Ticket Page " + userId);
            userStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Ticket View");
        }
    }

    void openSaleListScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("SaleList.fxml"));
            Parent root = fxmlLoader.load();
            Stage userStage = (Stage) saleListButton.getScene().getWindow();
            userStage.setScene(new Scene(root, 1200, 750));
            userStage.setTitle("SaleList Page " + userId);
            userStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading SaleList View");
        }
    }

    void openReportsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("map-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userStage = (Stage) reportsButton.getScene().getWindow();
            userStage.setScene(new Scene(root, 1200, 750));
            userStage.setTitle("Reports Page " + userId);
            userStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Reports View");
        }
    }

    void openSettingsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Settings.fxml"));
            Parent root = fxmlLoader.load();
            Stage userStage = (Stage) settingsButton.getScene().getWindow();
            userStage.setScene(new Scene(root, 1200, 750));
            userStage.setTitle("Settings Page " + userId);
            userStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Settings View");
        }
    }

    void openServicesScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("services.fxml"));
            Parent root = fxmlLoader.load();
            Stage userStage = (Stage) services_button.getScene().getWindow();
            userStage.setScene(new Scene(root, 1200, 750));
            userStage.setTitle("Services Page " + userId);
            userStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Services View");
        }
    }

    void openChatBotScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("ChatBot.fxml"));
            Parent root = fxmlLoader.load();
            Stage userStage = (Stage) toprate_button.getScene().getWindow();
            userStage.setScene(new Scene(root, 1200, 750));
            userStage.setTitle("Chat Bot Page " + userId);
            userStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Chat Bot View");
        }
    }

    void openComplainScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Complain.fxml"));
            Parent root = fxmlLoader.load();
            Stage userStage = (Stage) Complain_button.getScene().getWindow();
            userStage.setScene(new Scene(root, 1200, 750));
            userStage.setTitle("Complain Page " + userId);
            userStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Complain View");
        }
    }


    void openRecScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Recomendation.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) rec_button1.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Complain Page  " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Complain View");
        }
    }




}