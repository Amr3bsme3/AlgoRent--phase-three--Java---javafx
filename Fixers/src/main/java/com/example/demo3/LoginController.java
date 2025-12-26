package com.example.demo3;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.application.Platform;
import java.sql.*;
import java.io.IOException;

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
                String sql = "SELECT user_id, password_hash, usertype FROM [dbo].[Users] WHERE email = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, email);

                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    String storedPassword = rs.getString("password_hash");
                    String userType = rs.getString("usertype");
                    int userId = rs.getInt("user_id");

                    if (password.equals(storedPassword)) { // Direct comparison (no hashing for now)
                        Platform.runLater(() -> {
                            navigateBasedOnUserType(userId, userType);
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
                    showError("Database error: " + e.getMessage());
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

    private void navigateBasedOnUserType(int userId, String userType) {
        switch (userType.toLowerCase()) {
            case "owner":
                navigateToOwnerHomepage(userId);
                break;
            case "shopowner":
                navigateToShopOwnerHomepage(userId);
                break;
            case "apartmentowner":
                navigateToApartmentOwnerHomepage(userId);
                break;
            case "fixer":
                navigateToFixerHomepage(userId);
                break;
            default:
                showError("Unsupported user type: " + userType);
                break;
        }
    }

    private void navigateToApartmentOwnerHomepage(int userId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/demo3/HomePage.fxml"));
            Parent root = loader.load();
            HomePageController controller = loader.getController();
            controller.setUserId(userId);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("AlgoRent - Apartment Owner Homepage");
            stage.show();

            ((Stage) usernameField.getScene().getWindow()).close();
        } catch (IOException e) {
            showError("Failed to load apartment owner homepage: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void navigateToFixerHomepage(int userId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/demo3/FixerHomepage.fxml"));
            Parent root = loader.load();
            FixerHomepageController controller = loader.getController();
            controller.setUserId(userId);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("AlgoRent - Fixer Homepage");
            stage.show();

            ((Stage) usernameField.getScene().getWindow()).close();
        } catch (IOException e) {
            showError("Failed to load fixer homepage: " + e.getMessage());
            e.printStackTrace();
            System.err.println("Resource path checked: " + getClass().getResource("/com/example/demo3/FixerHomepage.fxml"));
        }
    }

    @FXML
    private void handleRegister() {
        navigateToRegister();
    }

    private void navigateToRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/demo3/register.fxml"));
            Parent root = loader.load();

            RegisterController controller = loader.getController();
            controller.resetForm();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Register - AlgoRent");
            stage.show();

            ((Stage) usernameField.getScene().getWindow()).close();
        } catch (IOException e) {
            showError("Failed to load registration page: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-wrap-text: true;");
    }

    private void navigateToOwnerHomepage(int userId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/demo3/Homepage.fxml"));
            Parent root = loader.load();
            HomePageController controller = loader.getController();
            controller.setUserId(userId);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("AlgoRent - Owner Homepage");
            stage.show();

            ((Stage) usernameField.getScene().getWindow()).close();
        } catch (IOException e) {
            showError("Failed to load owner homepage: " + e.getMessage());
            e.printStackTrace();
            System.err.println("Resource path checked: " + getClass().getResource("/com/example/demo3/Homepage.fxml"));
        }
    }

    private void navigateToShopOwnerHomepage(int userId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/demo3/ShopOwnerHomepage.fxml"));
            Parent root = loader.load();
            ShopOwnerHomepageController controller = loader.getController();
            controller.setUserId(userId);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("AlgoRent - Shop Owner Homepage");
            stage.show();

            ((Stage) usernameField.getScene().getWindow()).close();
        } catch (IOException e) {
            showError("Failed to load shop owner homepage: " + e.getMessage());
            e.printStackTrace();
            System.err.println("Resource path checked: " + getClass().getResource("/com/example/demo3/ShopOwnerHomepage.fxml"));
        }
    }
}