package com.example.demo3;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DisplayApartmentsController extends BaseController {

    @FXML
    private Button dashboardButton;
    @FXML
    private Button addApartmentButton;
    @FXML
    private Button displayApartmentsButton;
    @FXML
    private Button chatButton;
    @FXML
    private Button complaintsButton;
    @FXML
    private Button notificationsButton;
    @FXML
    private Button logoutButton;
    @FXML
    private Button showAcceptedButton;
    @FXML
    private Button showPendingButton;
    @FXML
    private VBox apartmentsContainer;
    @FXML
    private TextField searchField;

    @FXML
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

        if (displayApartmentsButton != null) {
            displayApartmentsButton.setOnAction(event -> openDisplayApartmentsScene());
        } else {
            System.err.println("Error: displayApartmentsButton is null!");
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

        // Initialize filter buttons
        if (showAcceptedButton != null) {
            showAcceptedButton.setOnAction(event -> showApartments(2, "Accepted Apartments"));
        }

        if (showPendingButton != null) {
            showPendingButton.setOnAction(event -> showApartments(1, "Pending Apartments"));
        }

        // Load pending apartments by default
        if (currentUserId != 0) {
            showApartments(1, "Pending Apartments");
        }
    }

    @Override
    protected void initializeAfterUserIdSet() {
        // Load pending apartments when user ID is set
        showApartments(1, "Pending Apartments");
    }

    private void showApartments(int showStatus, String sectionTitle) {
        // Clear the container
        apartmentsContainer.getChildren().clear();

        // Add the section title
        Text titleText = new Text(sectionTitle);
        titleText.setStyle("-fx-fill: #2C3E50; -fx-font-size: 20px; -fx-font-weight: bold;");

        // Add spacing below the title
        Region spacing = new Region();
        spacing.setPrefHeight(10.0);

        // Create a container for the apartments
        VBox sectionContainer = new VBox();
        sectionContainer.setSpacing(10.0);
        sectionContainer.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2); -fx-padding: 20;");

        // Load apartments into the section container
        loadApartmentsByStatus(showStatus, sectionContainer);

        // Add the title, spacing, and container to the main container
        apartmentsContainer.getChildren().addAll(titleText, spacing, sectionContainer);
    }

    private void loadApartmentsByStatus(int showStatus, VBox targetContainer) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM Apartment WHERE users_id = ? AND show = ?";
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setInt(1, currentUserId);
            statement.setInt(2, showStatus);

            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                int apartmentId;
                try {
                    apartmentId = resultSet.getInt("apartment_id");
                } catch (SQLException e) {
                    System.err.println("Column 'apartment_id' not found. Trying 'id' as a fallback...");
                    apartmentId = resultSet.getInt("id");
                }

                String description = resultSet.getString("description");
                String location = resultSet.getString("location");
                int capacity = resultSet.getInt("capacity");
                float price = resultSet.getFloat("price");
                String gov = resultSet.getString("gov");
                String makan = resultSet.getString("makan");
                String gender = resultSet.getString("gender");
                String availability = resultSet.getString("time_of_availability");

                HBox apartmentBox = createApartmentBox(apartmentId, description, location, capacity, price, gov, makan, gender, availability, showStatus);
                targetContainer.getChildren().add(apartmentBox);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to load apartments: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private HBox createApartmentBox(int apartmentId, String description, String location, int capacity, float price, String gov, String makan, String gender, String availability, int showStatus) {
        HBox hbox = new HBox(10);
        hbox.setStyle("-fx-background-color: #FFFFFF; -fx-padding: 10; -fx-border-color: #E0E0E0; -fx-border-width: 1; -fx-border-radius: 5;");

        // Details on the left
        VBox details = new VBox(5);
        details.getChildren().addAll(
                new Label("Description: " + description),
                new Label("Location: " + location),
                new Label("Capacity: " + capacity),
                new Label("Price: $" + price),
                new Label("Governorate: " + gov),
                new Label("Makan: " + makan),
                new Label("Gender: " + gender),
                new Label("Availability: " + availability)
        );

        // Spacer to push buttons to the right (if buttons are added)
        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        // Only add buttons for Pending apartments (show = 1)
        if (showStatus == 1) {
            HBox buttons = new HBox(5);
            Button editButton = new Button("Edit");
            editButton.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-pref-width: 80px;");
            editButton.setOnAction(event -> editApartment(apartmentId, description, location, capacity, price, gov, makan, gender, availability));

            Button deleteButton = new Button("Delete");
            deleteButton.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-pref-width: 80px;");
            deleteButton.setOnAction(event -> deleteApartment(apartmentId));

            buttons.getChildren().addAll(editButton, deleteButton);
            hbox.getChildren().addAll(details, spacer, buttons);
        } else {
            // For Accepted apartments (show = 2), only add the details without buttons
            hbox.getChildren().add(details);
        }

        return hbox;
    }

    private void deleteApartment(int apartmentId) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            String sql = "DELETE FROM Apartment WHERE id = ? AND users_id = ?";
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setInt(1, apartmentId);
            statement.setInt(2, currentUserId);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                showAlert("Success", "Apartment deleted successfully!", Alert.AlertType.INFORMATION);
                showApartments(1, "Pending Apartments"); // Refresh the pending apartments
            } else {
                showAlert("Error", "Failed to delete apartment.", Alert.AlertType.ERROR);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to delete apartment: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void editApartment(int apartmentId, String description, String location, int capacity, float price, String gov, String makan, String gender, String availability) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/example/demo3/AddApartment.fxml"));
            Parent root = fxmlLoader.load();

            AddApartmentController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            controller.preFillForm(description, location, capacity, price, gov, makan, gender, availability, apartmentId);

            Stage stage = (Stage) dashboardButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Edit Apartment");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load edit form: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void openHomePageScene() {
        loadScene("/com/example/demo3/HomePage.fxml", "Home Page", dashboardButton);
    }

    private void openAddApartmentScene() {
        loadScene("/com/example/demo3/AddApartment.fxml", "Add Apartment", addApartmentButton);
    }

    private void openDisplayApartmentsScene() {
        loadScene("/com/example/demo3/DisplayApartments.fxml", "Display Apartments", displayApartmentsButton);
    }

    private void openChatScene() {
        loadScene("/com/example/demo3/Chat.fxml", "Chat", chatButton);
    }

    void openComplaintsScene() {
        loadScene("/com/example/demo3/Complaints.fxml", "Complaints", complaintsButton);
    }

    void openNotificationsScene() {
        loadScene("/com/example/demo3/NotificationApartment.fxml", "Notifications", notificationsButton);
    }

    void logout() {
        try {
            URL resource = HelloApplication.class.getResource("/com/example/demo3/login.fxml");
            if (resource == null) {
                throw new IOException("Cannot find login.fxml in resources");
            }
            FXMLLoader fxmlLoader = new FXMLLoader(resource);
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

            URL resource = HelloApplication.class.getResource(fxmlPath);
            if (resource == null) {
                throw new IOException("Resource not found: " + fxmlPath);
            }

            FXMLLoader fxmlLoader = new FXMLLoader(resource);
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            if (controller != null) {
                controller.setUserId(currentUserId);
            }
            Stage currentStage = (Stage) sourceButton.getScene().getWindow();
            currentStage.setScene(new Scene(root, 1200, 750));
            currentStage.setTitle(title);
            currentStage.show();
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