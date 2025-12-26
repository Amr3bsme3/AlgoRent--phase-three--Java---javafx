package com.example.javafxproj;

import com.example.javafxproj.model.DatabaseConnection;
import com.example.javafxproj.util.MultiLayerEncryption;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Main application class for the Admin Subsystem of the
 * College Student Apartment Booking System.
 */
public class AdminApplication extends Application {
    
    /**
     * Starts the JavaFX application, sets up the primary stage and loads the initial view.
     * Entry point for the JavaFX application lifecycle. Called by JavaFX runtime.
     * 
     * @param stage The primary stage for this application
     * @throws IOException if FXML or stylesheet resources cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        try {
            // Try to establish database connection, but don't let it crash the app
            try {
                DatabaseConnection.getConnection();
            } catch (Exception e) {
                System.err.println("Warning: Database connection failed - " + e.getMessage());
                // Application will continue with mock data
            }
            
            // Load the login screen instead of main view
            FXMLLoader fxmlLoader = new FXMLLoader(AdminApplication.class.getResource("/com/example/javafxproj/view/LoginView.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            
            // Apply the modern dashboard stylesheet
            scene.getStylesheets().add(getClass().getResource("/com/example/javafxproj/css/modern-dashboard.css").toExternalForm());
            
            stage.setTitle("Student Apartment Booking System - Login");
            stage.setScene(scene);
            stage.setMinWidth(500);  // Adjusted for login screen dimensions
            stage.setMinHeight(600);
            stage.centerOnScreen();  // Center the login window
            stage.setResizable(true); // Allow resizing for all windows
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Application Error", "Failed to start application", 
                    "Error details: " + e.getMessage());
        }
    }
    
    /**
     * Shows an error alert dialog to the user
     * Used internally by start() method to display application startup errors
     * 
     * @param title The title of the alert dialog
     * @param header The header text for the alert dialog
     * @param content The detailed content/message for the alert dialog
     */
    private void showErrorAlert(String title, String header, String content) {
        Platform.runLater(() -> {
            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }
    
    /**
     * Cleans up resources when the application is stopping.
     * Called by JavaFX runtime during application shutdown.
     */
    @Override
    public void stop() {
        // Close database connection when application exits
        try {
            DatabaseConnection.closeConnection();
        } catch (Exception e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }

    /**
     * Main method - entry point for the application.
     * Generates admin password hash and launches the JavaFX application.
     * 
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        // Generate password hashes
        String password1 = MultiLayerEncryption.encryptPassword("admin");
        System.out.println("Admin password hash: " + password1);

        launch();
    }
} 