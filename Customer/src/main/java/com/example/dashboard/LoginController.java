package com.example.dashboard;

import javafx.application.Platform;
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
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;
    @FXML private Hyperlink registerLink;
    @FXML private ProgressIndicator progressIndicator;

    @FXML
    private void initialize() {
        progressIndicator.setVisible(false);
    }

    @FXML
    private void handleLogin() {
        String email = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Please enter both email and password");
            return;
        }

        progressIndicator.setVisible(true);
        loginButton.setDisable(true);

        new Thread(() -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "SELECT user_id, password_hash FROM AlgoRent_oop.dbo.Users WHERE email = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, email);

                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    String storedEncryptedPassword = rs.getString("password_hash");
                    int userId = rs.getInt("user_id");

                    // Encrypt the user-input password
                    String inputEncryptedPassword = PolynomialObfuscator.encryptObfuscated(password);

                    // Compare the encrypted input with the stored encrypted password
                    if (inputEncryptedPassword.equals(storedEncryptedPassword)) {
                        Platform.runLater(() -> {
                            navigateToDashboard(userId);
                        });
                    } else {
                        Platform.runLater(() -> {
                            showError("Invalid email or password");
                        });
                    }
                } else {
                    Platform.runLater(() -> {
                        showError("User not found");
                    });
                }
            } catch (SQLException e) {
                Platform.runLater(() -> {
                    showErrorPopup("Database error: " + e.getMessage());
                });
                e.printStackTrace();
            } catch (IllegalArgumentException e) {
                Platform.runLater(() -> {
                    showErrorPopup("Invalid password input: " + e.getMessage());
                });
                e.printStackTrace();
            } finally {
                Platform.runLater(() -> {
                    progressIndicator.setVisible(false);
                    loginButton.setDisable(false);
                });
            }
        }).start();
    }

    @FXML
    private void handleRegister() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("register.fxml"));
            Stage stage = new Stage();
            stage.initStyle(StageStyle.UNDECORATED);
            stage.setScene(new Scene(root));
            stage.show();

            // Close current window
            ((Stage) usernameField.getScene().getWindow()).close();
        } catch (IOException e) {
            e.printStackTrace();
            showErrorPopup("Failed to load signup page: " + e.getMessage());
        }
    }

    private void showError(String message) {
        Platform.runLater(() -> {
            errorLabel.setText(message);
            errorLabel.setStyle("-fx-text-fill: #ff4444;");
        });
    }

    private void showErrorPopup(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    private void navigateToDashboard(int userId) {
        Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
        successAlert.setTitle("Login Successful");
        successAlert.setHeaderText(null);
        successAlert.setContentText("Welcome! You have successfully logged in.");
        successAlert.showAndWait();

        Alert userIdAlert = new Alert(Alert.AlertType.INFORMATION);
        userIdAlert.setTitle("User ID");
        userIdAlert.setHeaderText(null);
        userIdAlert.setContentText("Your User ID is: " + userId);
        userIdAlert.showAndWait();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("HomePage.fxml"));
            Parent root = loader.load();

            SessionManager.getInstance().setUserId(userId);

            Stage stage = new Stage();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("AlgoRent - Student Housing");
            stage.show();

            ((Stage) usernameField.getScene().getWindow()).close();
        } catch (IOException e) {
            e.printStackTrace();
            Platform.runLater(() -> {
                showErrorPopup("Failed to load dashboard: " + e.getMessage());
            });
        }
    }
}