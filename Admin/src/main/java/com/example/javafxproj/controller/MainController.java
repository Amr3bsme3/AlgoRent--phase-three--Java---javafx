package com.example.javafxproj.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controller for the main application view.
 * Manages navigation between different sections of the Admin Subsystem.
 */
public class MainController implements Initializable {
    
    @FXML
    private BorderPane mainPane;
    
    @FXML
    private Button dashboardButton;
    
    @FXML
    private Button userManagementButton;
    
    @FXML
    private Button apartmentRequestsButton;
    
    @FXML
    private Button apartmentFinalizationButton;
    
    @FXML
    private Button notificationsButton;
    
    @FXML
    private Button complaintsButton;
    
    @FXML
    private Button giftCardsButton;
    
    @FXML
    private Button reportsButton;
    
    @FXML
    private Button logoutButton;
    
    @FXML 
    private VBox sidebarVBox;
    
    private List<Button> sidebarButtons;
    
    static {
        System.out.println("MainController loaded!");
    }
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize sidebar buttons list
        sidebarButtons = Arrays.asList(
            dashboardButton,
            userManagementButton,
            apartmentRequestsButton,
            apartmentFinalizationButton,
            notificationsButton,
            complaintsButton,
            giftCardsButton,
            reportsButton
        );
        
        // Apply styles directly to buttons
        for (Button button : sidebarButtons) {
            button.setStyle(
                "-fx-background-color: #3F51B5; " +  // Complementary indigo color
                "-fx-text-fill: white; " +
                "-fx-border-width: 0 0 0 4px; " +
                "-fx-border-color: #5C6BC0; " +      // Lighter indigo for border
                "-fx-font-weight: bold; " +
                "-fx-font-size: 14px;"
            );
            
            // Set up hover style with listeners
            button.setOnMouseEntered(e -> 
                button.setStyle(
                    "-fx-background-color: #5C6BC0; " +  // Lighter indigo for hover
                    "-fx-text-fill: white; " +
                    "-fx-border-width: 0 0 0 4px; " +
                    "-fx-border-color: #90CAF9; " +      // Light blue accent for hover
                    "-fx-font-weight: bold; " +
                    "-fx-font-size: 14px;"
                )
            );
            
            button.setOnMouseExited(e -> {
                if (!button.getStyleClass().contains("active")) {
                    button.setStyle(
                        "-fx-background-color: #3F51B5; " +  // Back to normal indigo
                        "-fx-text-fill: white; " +
                        "-fx-border-width: 0 0 0 4px; " +
                        "-fx-border-color: #5C6BC0; " +      // Lighter indigo for border
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 14px;"
                    );
                }
            });
        }
        
        // Style the logout button differently
        logoutButton.setStyle(
            "-fx-background-color: #E53935; " +  // Red color for logout
            "-fx-text-fill: white; " +
            "-fx-border-width: 0 0 0 4px; " +
            "-fx-border-color: #FF5252; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 14px;"
        );
        
        logoutButton.setOnMouseEntered(e -> 
            logoutButton.setStyle(
                "-fx-background-color: #F44336; " +  // Lighter red for hover
                "-fx-text-fill: white; " +
                "-fx-border-width: 0 0 0 4px; " +
                "-fx-border-color: #FFCDD2; " +
                "-fx-font-weight: bold; " +
                "-fx-font-size: 14px;"
            )
        );
        
        logoutButton.setOnMouseExited(e -> 
            logoutButton.setStyle(
                "-fx-background-color: #E53935; " +  // Back to normal red
                "-fx-text-fill: white; " +
                "-fx-border-width: 0 0 0 4px; " +
                "-fx-border-color: #FF5252; " +
                "-fx-font-weight: bold; " +
                "-fx-font-size: 14px;"
            )
        );
        
        // Load the CSS files programmatically
        String dashboardCssPath = getClass().getResource("/com/example/javafxproj/css/modern-dashboard.css").toExternalForm();
        String tablesCssPath = getClass().getResource("/com/example/javafxproj/css/tables.css").toExternalForm();
        String buttonsCssPath = getClass().getResource("/com/example/javafxproj/css/buttons.css").toExternalForm();
        String formControlsCssPath = getClass().getResource("/com/example/javafxproj/css/form-controls.css").toExternalForm();
        
        mainPane.getStylesheets().add(dashboardCssPath);
        mainPane.getStylesheets().add(tablesCssPath);
        mainPane.getStylesheets().add(buttonsCssPath);
        mainPane.getStylesheets().add(formControlsCssPath);
        
        // Configure mainPane to handle window resizing properly - needs to be done after scene is attached
        javafx.application.Platform.runLater(() -> {
            if (mainPane.getScene() != null && mainPane.getScene().getWindow() != null) {
                mainPane.prefWidthProperty().bind(mainPane.getScene().getWindow().widthProperty());
                mainPane.prefHeightProperty().bind(mainPane.getScene().getWindow().heightProperty());
            }
        });
        
        System.out.println("Added CSS: " + dashboardCssPath);
        System.out.println("Added tables CSS: " + tablesCssPath);
        System.out.println("Added buttons CSS: " + buttonsCssPath);
        System.out.println("Added form controls CSS: " + formControlsCssPath);
        
        // Set the dashboard as the default view
        try {
            loadDashboard();
        } catch (Exception e) {
            System.err.println("Error initializing dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Handles logout button click
     */
    @FXML
    private void handleLogout() {
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Logout Confirmation");
        confirmDialog.setHeaderText("You're about to logout");
        confirmDialog.setContentText("Are you sure you want to logout?");
        
        Optional<ButtonType> result = confirmDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                // Load the login view
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/javafxproj/view/LoginView.fxml"));
                Parent root = loader.load();
                Stage stage = (Stage) logoutButton.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Student Apartment Booking - Login");
                stage.setResizable(true); // Ensure the login window is also resizable
                stage.centerOnScreen(); // Center the login window after logout
            } catch (IOException e) {
                e.printStackTrace();
                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Logout Error");
                errorAlert.setHeaderText("Failed to logout");
                errorAlert.setContentText("An error occurred while trying to logout: " + e.getMessage());
                errorAlert.showAndWait();
            }
        }
    }
    
    /**
     * Sets the active state for the selected button and removes it from others
     */
    private void setActiveButton(Button button) {
        // Remove active class from all buttons
        sidebarButtons.forEach(btn -> {
            btn.getStyleClass().remove("active");
            btn.setStyle(
                "-fx-background-color: #3F51B5; " +  // Normal indigo
                "-fx-text-fill: white; " +
                "-fx-border-width: 0 0 0 4px; " +
                "-fx-border-color: #5C6BC0; " +      // Lighter indigo border
                "-fx-font-weight: bold; " +
                "-fx-font-size: 14px;"
            );
        });
        
        // Add active class to the selected button
        button.getStyleClass().add("active");
        button.setStyle(
            "-fx-background-color: #303F9F; " +      // Deeper indigo for active
            "-fx-text-fill: white; " +
            "-fx-border-width: 0 0 0 4px; " +
            "-fx-border-color: #448AFF; " +          // Bright blue accent for active
            "-fx-font-weight: bold; " +
            "-fx-font-size: 14px;"
        );
    }
    
    /**
     * Loads the dashboard view
     */
    @FXML
    private void loadDashboard() {
        setActiveButton(dashboardButton);
        loadView("/com/example/javafxproj/view/DashboardView.fxml");
    }
    
    /**
     * Loads the user management view
     */
    @FXML
    private void loadUserManagement() {
        setActiveButton(userManagementButton);
        loadView("/com/example/javafxproj/view/UserManagementView.fxml");
    }
    
    /**
     * Loads the apartment requests view
     */
    @FXML
    private void loadApartmentRequests() {
        setActiveButton(apartmentRequestsButton);
        System.out.println("==== LOADING APARTMENT REQUESTS VIEW ====");
        String fxmlPath = "/com/example/javafxproj/view/ApartmentRequestView.fxml";
        System.out.println("Looking for FXML at path: " + fxmlPath);
        
        // Check if resource exists
        URL resourceUrl = getClass().getResource(fxmlPath);
        if (resourceUrl != null) {
            System.out.println("Resource found at: " + resourceUrl);
        } else {
            System.err.println("RESOURCE NOT FOUND: " + fxmlPath);
        }
        
        loadView(fxmlPath);
    }
    
    /**
     * Loads the notifications view
     */
    @FXML
    private void loadNotifications() {
        setActiveButton(notificationsButton);
        System.out.println("==== LOADING NOTIFICATIONS VIEW ====");
        String fxmlPath = "/com/example/javafxproj/view/NotificationsView.fxml";
        System.out.println("Looking for FXML at path: " + fxmlPath);
        
        // Check if resource exists
        URL resourceUrl = getClass().getResource(fxmlPath);
        if (resourceUrl != null) {
            System.out.println("Resource found at: " + resourceUrl);
        } else {
            System.err.println("RESOURCE NOT FOUND: " + fxmlPath);
        }
        
        loadView(fxmlPath);
    }
    
    /**
     * Loads the complaints view
     */
    @FXML
    private void loadComplaints() {
        setActiveButton(complaintsButton);
        loadView("/com/example/javafxproj/view/ComplaintsView.fxml");
    }
    
    /**
     * Loads the gift cards view
     */
    @FXML
    private void loadGiftCards() {
        setActiveButton(giftCardsButton);
        System.out.println("==== LOADING GIFT CARDS VIEW ====");
        String fxmlPath = "/com/example/javafxproj/view/GiftCardView.fxml";
        System.out.println("Looking for FXML at path: " + fxmlPath);
        
        // Check if resource exists
        URL resourceUrl = getClass().getResource(fxmlPath);
        if (resourceUrl != null) {
            System.out.println("Resource found at: " + resourceUrl);
        } else {
            System.err.println("RESOURCE NOT FOUND: " + fxmlPath);
        }
        
        loadView(fxmlPath);
    }
    
    /**
     * Loads the reports view
     */
    @FXML
    private void loadReports() {
        setActiveButton(reportsButton);
        loadView("/com/example/javafxproj/view/ReportsView.fxml");
    }
    
    /**
     * Loads the apartment finalization view
     */
    @FXML
    private void loadApartmentFinalization() {
        setActiveButton(apartmentFinalizationButton);
        loadView("/com/example/javafxproj/view/ApartmentFinalizationView.fxml");
    }
    
    /**
     * Helper method to load a view into the main content area
     */
    private void loadView(String fxmlPath) {
        System.out.println("Attempting to load view: " + fxmlPath);
        try {
            URL resourceUrl = getClass().getResource(fxmlPath);
            if (resourceUrl == null) {
                throw new IOException("Resource not found: " + fxmlPath);
            }
            FXMLLoader loader = new FXMLLoader(resourceUrl);
            Pane view = loader.load();
            mainPane.setCenter(view);
            System.out.println("View set to center of mainPane for: " + fxmlPath);
        } catch (IOException e) {
            System.err.println("Error loading view: " + e.getMessage());
            e.printStackTrace();
        }
    }
} 