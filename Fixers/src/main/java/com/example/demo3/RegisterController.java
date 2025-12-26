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
import java.time.LocalDateTime;
import java.util.regex.Pattern;

public class RegisterController {
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private ChoiceBox<String> usertypeChoice;
    @FXML private ChoiceBox<String> govChoice;
    @FXML private TextField makanField;
    @FXML private ChoiceBox<String> fixerTypeChoice;
    @FXML private Label fixerTypeLabel;
    @FXML private Label errorLabel;
    @FXML private Button registerButton;
    @FXML private Hyperlink loginLink;
    @FXML private ProgressIndicator progressIndicator;

    // Email regex pattern: requires @ and a domain with at least one dot
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // Password regex: at least 8 chars, 1 uppercase, 1 lowercase, 1 number, 1 special char
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");

    @FXML
    private void initialize() {
        usertypeChoice.getItems().addAll("ApartmentOwner", "ShopOwner", "Fixer");
        govChoice.getItems().addAll("Cairo", "Giza", "Alexandria", "Luxor", "Aswan", "Qalyubia",
                "Monufia", "Dakahlia", "Sharqia", "Beheira", "Gharbia", "Menofia", "Ismailia",
                "Suez", "Port Said", "North Sinai", "South Sinai", "Red Sea", "New Valley",
                "Matrouh", "Faiyum", "Beni Suef", "Minya", "Assiut", "Sohag", "Qena", "Aswan");
        fixerTypeChoice.getItems().addAll("Hand Man", "Plumber", "Electrician", "Cleaner");

        fixerTypeChoice.setVisible(false);
        fixerTypeLabel.setVisible(false);

        usertypeChoice.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            boolean isFixer = "Fixer".equals(newValue);
            fixerTypeChoice.setVisible(isFixer);
            fixerTypeLabel.setVisible(isFixer);
        });

        // Add real-time validation listeners
        addRealTimeValidation();
    }

    private void addRealTimeValidation() {
        // Real-time email validation
        emailField.textProperty().addListener((obs, oldValue, newValue) -> {
            if (!newValue.isEmpty() && !isValidEmail(newValue)) {
                showError("Invalid email format. Must include @ and valid domain (e.g., .com)");
            } else if (newValue.isEmpty()) {
                showError("Email is required");
            } else {
                clearError();
            }
        });

        // Real-time password validation
        passwordField.textProperty().addListener((obs, oldValue, newValue) -> {
            if (!newValue.isEmpty() && !isValidPassword(newValue)) {
                showError("Password must be 8+ characters with uppercase, lowercase, number, and special character");
            } else if (newValue.isEmpty()) {
                showError("Password is required");
            } else {
                clearError();
            }
        });

        // Real-time name validation
        nameField.textProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue.trim().isEmpty()) {
                showError("Name is required");
            } else {
                clearError();
            }
        });
    }

    @FXML
    private void handleRegister() {
        // Trim and sanitize inputs
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();
        String usertype = usertypeChoice.getValue();
        String gov = govChoice.getValue();
        String makan = makanField.getText().trim();
        String fixerType = ("Fixer".equals(usertype)) ? fixerTypeChoice.getValue() : null;

        // Comprehensive validation
        if (!validateInputs(name, email, password, usertype, gov, makan, fixerType)) {
            return;
        }

        progressIndicator.setVisible(true);
        registerButton.setDisable(true);
        clearError();

        new Thread(() -> {
            Connection conn = null;
            try {
                conn = DatabaseConnection.getConnection();
                conn.setAutoCommit(false);

                // Check if email already exists
                if (isEmailTaken(conn, email)) {
                    Platform.runLater(() -> showError("Email is already registered."));
                    return;
                }

                // Insert into Users table
                String userSql = "INSERT INTO [dbo].[Users] (name, email, password_hash, created_at, usertype, gov, makan, fixertype) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                int newUserId = -1;

                try (PreparedStatement userStmt = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS)) {
                    userStmt.setString(1, sanitizeInput(name));
                    userStmt.setString(2, email.toLowerCase());
                    userStmt.setString(3, password); // TODO: Hash password before storing
                    userStmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
                    userStmt.setString(5, usertype);
                    userStmt.setString(6, gov);
                    userStmt.setString(7, sanitizeInput(makan));
                    userStmt.setString(8, fixerType);
                    userStmt.executeUpdate();

                    try (ResultSet generatedKeys = userStmt.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            newUserId = generatedKeys.getInt(1);
                        } else {
                            throw new SQLException("Creating user failed, no ID obtained.");
                        }
                    }
                }

                // Insert into Rate table for Fixer
                if ("Fixer".equals(usertype) && newUserId != -1) {
                    String rateSql = "INSERT INTO [dbo].[Rate] (rate, sum_of_customers, apartment_id, users_id, comment) VALUES (?, ?, ?, ?, ?)";
                    try (PreparedStatement rateStmt = conn.prepareStatement(rateSql)) {
                        rateStmt.setFloat(1, 0.0f);
                        rateStmt.setInt(2, 0);
                        rateStmt.setNull(3, java.sql.Types.INTEGER);
                        rateStmt.setInt(4, newUserId);
                        rateStmt.setNull(5, java.sql.Types.VARCHAR);
                        rateStmt.executeUpdate();
                    }
                }

                conn.commit();

                Platform.runLater(() -> {
                    showSuccess("Registration successful! Please login.");
                    navigateToLogin();
                });

            } catch (SQLException e) {
                if (conn != null) {
                    try {
                        conn.rollback();
                        Platform.runLater(() -> showError("Registration failed. Database error: " + e.getMessage()));
                    } catch (SQLException ex) {
                        Platform.runLater(() -> showError("Registration failed. DB error and rollback failed: " + ex.getMessage()));
                    }
                } else {
                    Platform.runLater(() -> showError("Registration failed. DB connection error: " + e.getMessage()));
                }
                e.printStackTrace();
            } finally {
                if (conn != null) {
                    try {
                        conn.setAutoCommit(true);
                        conn.close();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
                Platform.runLater(() -> {
                    progressIndicator.setVisible(false);
                    registerButton.setDisable(false);
                });
            }
        }).start();
    }

    private boolean validateInputs(String name, String email, String password, String usertype,
                                   String gov, String makan, String fixerType) {
        if (name.isEmpty()) {
            showError("Name is required.");
            return false;
        }
        if (name.length() > 100) {
            showError("Name is too long (max 100 characters).");
            return false;
        }

        if (email.isEmpty()) {
            showError("Email is required.");
            return false;
        }
        if (!isValidEmail(email)) {
            showError("Invalid email format. Must include @ and valid domain (e.g., .com).");
            return false;
        }

        if (password.isEmpty()) {
            showError("Password is required.");
            return false;
        }
        if (!isValidPassword(password)) {
            showError("Password must be 8+ characters with uppercase, lowercase, number, and special character.");
            return false;
        }

        if (usertype == null) {
            showError("Please select a User Type.");
            return false;
        }

        if (usertype.equals("Fixer") || usertype.equals("ApartmentOwner") || usertype.equals("ShopOwner")) {
            if (gov == null) {
                showError("Governorate is required for this user type.");
                return false;
            }
            if (makan.isEmpty()) {
                showError("Location (Makan) is required for this user type.");
                return false;
            }
            if (makan.length() > 200) {
                showError("Location (Makan) is too long (max 200 characters).");
                return false;
            }
        }

        if ("Fixer".equals(usertype) && fixerType == null) {
            showError("Please select a Fixer Type for Fixer registration.");
            return false;
        }

        return true;
    }

    private boolean isValidEmail(String email) {
        return EMAIL_PATTERN.matcher(email).matches();
    }

    private boolean isValidPassword(String password) {
        return PASSWORD_PATTERN.matcher(password).matches();
    }

    private boolean isEmailTaken(Connection conn, String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM [dbo].[Users] WHERE email = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email.toLowerCase());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        }
    }

    private String sanitizeInput(String input) {
        if (input == null) return null;
        // Basic sanitization: remove potentially dangerous characters
        return input.replaceAll("[;<>\"'`]", "");
    }

    @FXML
    private void handleLoginLink() {
        navigateToLogin();
    }

    public void resetForm() {
        nameField.clear();
        emailField.clear();
        passwordField.clear();
        makanField.clear();
        usertypeChoice.getSelectionModel().clearSelection();
        govChoice.getSelectionModel().clearSelection();
        fixerTypeChoice.getSelectionModel().clearSelection();
        fixerTypeChoice.setVisible(false);
        fixerTypeLabel.setVisible(false);
        clearError();
        progressIndicator.setVisible(false);
        registerButton.setDisable(false);
    }

    private void navigateToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/demo3/login.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Login");
            stage.setScene(new Scene(root));
            stage.show();

            if (emailField != null && emailField.getScene() != null) {
                ((Stage) emailField.getScene().getWindow()).close();
            }
        } catch (IOException e) {
            showError("Failed to load login page: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setStyle("-fx-text-fill: #D32F2F; -fx-font-weight: bold; -fx-wrap-text: true;");
    }

    private void showSuccess(String message) {
        errorLabel.setText(message);
        errorLabel.setStyle("-fx-text-fill: #388E3C; -fx-font-weight: bold; -fx-wrap-text: true;");
    }

    private void clearError() {
        errorLabel.setText("");
    }
}