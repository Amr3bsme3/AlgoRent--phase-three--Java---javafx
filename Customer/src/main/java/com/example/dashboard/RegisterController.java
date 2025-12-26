package com.example.dashboard;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RegisterController {
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField govField;
    @FXML private TextField makanField;
    @FXML private CheckBox doneCheckBox;
    @FXML private Label errorLabel;
    @FXML private Button registerButton;
    @FXML private Hyperlink loginLink;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private ComboBox<String> genderComboBox;
    @FXML
    private void initialize() {
        progressIndicator.setVisible(false);
        genderComboBox.setItems(FXCollections.observableArrayList("Male", "Female"));
    }

    @FXML
    private void handleRegister() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();
        String gov = govField.getText().trim();
        String makan = makanField.getText().trim();
        String gender = genderComboBox.getValue(); // Get selected gender
        boolean done = doneCheckBox.isSelected();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showError("Please fill in all required fields");
            return;
        }

        progressIndicator.setVisible(true);
        registerButton.setDisable(true);

        new Thread(() -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String encryptedPassword = PolynomialObfuscator.encryptObfuscated(password);

                // Update the SQL query to include gender
                String sql = "INSERT INTO AlgoRent_oop.dbo.Users (name, email, password_hash, usertype, Fixertype, gov, makan, done, gender) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, name);
                stmt.setString(2, email);
                stmt.setString(3, encryptedPassword);
                stmt.setString(4, "Studend"); // Fixed typo from "Studend"
                stmt.setNull(5, java.sql.Types.VARCHAR);
                stmt.setString(6, gov.isEmpty() ? null : gov);
                stmt.setString(7, makan.isEmpty() ? null : makan);
                stmt.setBoolean(8, done);
                stmt.setString(9, gender);

                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    Platform.runLater(() -> {
                        Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                        successAlert.setTitle("Registration Successful");
                        successAlert.setHeaderText(null);
                        successAlert.setContentText("You have successfully registered!");
                        successAlert.showAndWait();
                        navigateToLogin();
                    });
                } else {
                    Platform.runLater(() -> {
                        showError("Registration failed. Please try again.");
                    });
                }
            } catch (SQLException e) {
                Platform.runLater(() -> {
                    if (e.getErrorCode() == 2627 || e.getMessage().contains("Violation of UNIQUE KEY constraint")) {
                        showError("This email is already registered. Please use a different email.");
                    } else {
                        showError("Database error: " + e.getMessage());
                    }
                });
                e.printStackTrace();
            } catch (IllegalArgumentException e) {
                Platform.runLater(() -> {
                    showError("Encryption error: " + e.getMessage());
                });
                e.printStackTrace();
            } finally {
                Platform.runLater(() -> {
                    progressIndicator.setVisible(false);
                    registerButton.setDisable(false);
                });
            }
        }).start();
    }

    @FXML
    private void handleLoginLink() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("login.fxml"));
            Stage stage = new Stage();
            stage.initStyle(StageStyle.UNDECORATED);
            stage.setScene(new Scene(root));
            stage.show();

            // Close current window
            ((Stage) emailField.getScene().getWindow()).close();
        } catch (IOException e) {
            e.printStackTrace();
            showError("Failed to load login page: " + e.getMessage());
        }
    }

    private void showError(String message) {
        Platform.runLater(() -> {
            Alert errorAlert = new Alert(Alert.AlertType.ERROR);
            errorAlert.setTitle("Error");
            errorAlert.setHeaderText(null);
            errorAlert.setContentText(message);
            errorAlert.showAndWait();
        });
    }

    private void navigateToLogin() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("login.fxml")); // Update path if needed
            Stage stage = new Stage();
            stage.initStyle(StageStyle.UNDECORATED);
            stage.setScene(new Scene(root));
            stage.show();

            // Close current window
            ((Stage) emailField.getScene().getWindow()).close();
        } catch (IOException e) {
            e.printStackTrace();
            Platform.runLater(() -> {
                showError("Failed to load login page: " + e.getMessage());
            });
        }
    }
}