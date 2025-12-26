package com.example.javafxproj.controller;

import com.example.javafxproj.model.DatabaseConnection;
import com.example.javafxproj.util.MultiLayerEncryption;
import com.example.javafxproj.util.SessionManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Controller for the login screen of the Admin Subsystem.
 * Handles user authentication and navigation to the main dashboard.
 */
public class LoginController {
    /* UI field for entering username, bound to LoginView.fxml */
    @FXML private TextField usernameField;
    /* UI field for entering password securely, bound to LoginView.fxml */
    @FXML private PasswordField passwordField;
    /* Displays error messages to the user, bound to LoginView.fxml */
    @FXML private Label errorLabel;
    /* Button that triggers login when clicked, bound to LoginView.fxml */
    @FXML private Button loginButton;
    /* Shows progress during login process, bound to LoginView.fxml */
    @FXML private ProgressIndicator progressIndicator;

    // Store the admin's email to use when setting up the session
    private String adminEmail = "";

    /**
     * Initializes the controller after FXML fields are injected.
     * Called automatically by JavaFX when the view is loaded.
     */
    @FXML
    private void initialize() {
        progressIndicator.setVisible(false);
    }

    /**
     * Handles the login button click event.
     * Validates input fields and triggers the authentication process.
     * Called from LoginView.fxml when the login button is clicked.
     */
    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password");
            return;
        }

        progressIndicator.setVisible(true);
        loginButton.setDisable(true);
        
        // Store the email for later use in setting up session
        adminEmail = username;

        new Thread(() -> {
            boolean valid = validateLogin(username, password);
            Platform.runLater(() -> {
                progressIndicator.setVisible(false);
                loginButton.setDisable(false);
                if (valid) {
                    // After successful login, get admin ID and setup session
                    getAdminIdAndSetupSession();
                    navigateToDashboard();
                } else {
                    showError("Invalid username or password");
                }
            });
        }).start();
    }

    /**
     * Validates user credentials against the database.
     * Used internally by handleLogin() to check if the entered credentials are valid.
     * 
     * @param username The entered username (email)
     * @param password The entered password
     * @return true if credentials are valid, false otherwise
     */
    private boolean validateLogin(String username, String password) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // First, retrieve the stored encrypted password
            String query = "SELECT password_hash AS password FROM Admin WHERE email = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, username);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String storedPassword = rs.getString("password");
                
                // Verify password using the multi-layer encryption
                boolean passwordValid = MultiLayerEncryption.verifyPassword(password, storedPassword);
                
                return passwordValid;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Retrieves admin ID from database and sets up the session
     * Called after successful login validation
     */
    private void getAdminIdAndSetupSession() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT admin_id, name FROM Admin WHERE email = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, adminEmail);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int adminId = rs.getInt("admin_id");
                String adminName = rs.getString("name");
                
                // Set up the session with admin info
                SessionManager.setLoggedInAdmin(adminName, adminId);
                System.out.println("Admin logged in: " + adminName + ", ID: " + adminId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error retrieving admin information: " + e.getMessage());
        }
    }

    /**
     * Displays an error message to the user.
     * Used internally by handleLogin() when validation fails.
     * 
     * @param message The error message to display
     */
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setStyle("-fx-text-fill: #ff4444;");
    }

    /**
     * Navigates to the main dashboard after successful login.
     * Used internally by handleLogin() when credentials are validated.
     */
    private void navigateToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/javafxproj/view/MainView.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Student Apartment Booking - Dashboard");
            stage.setResizable(true);
            stage.setMaximized(false); // Start non-maximized by default but allow maximizing
            stage.centerOnScreen(); // Center the main window on screen after login
        } catch (Exception e) {
            e.printStackTrace();
            showError("Failed to load dashboard: " + e.getMessage());
        }
    }
} 