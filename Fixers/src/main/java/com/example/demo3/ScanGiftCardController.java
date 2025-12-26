package com.example.demo3;

import javafx.application.HostServices;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;

public class ScanGiftCardController extends BaseController {

    @FXML private Button shopDashboardButton;
    @FXML private Button addShopButton;
    @FXML private Button addOfferButton;
    @FXML private Button scanGiftCardButton;
    @FXML private Button notificationsButton;
    @FXML private Button logoutButton;

    // Form fields
    @FXML private PasswordField giftCardIdField; // Changed from TextField
    @FXML private TextField withdrawalAmountField;
    @FXML private Button submitButton;
    @FXML private Label greetingLabel;
    @FXML private Label userIdLabel;

    private HostServices hostServices;

    // Setter for HostServices
    public void setHostServices(HostServices hostServices) {
        this.hostServices = hostServices;
    }

    public void initialize() {
        // Initialize navigation buttons with null checks
        if (shopDashboardButton != null) {
            shopDashboardButton.setOnAction(event -> openShopHomepageScene());
        } else {
            System.err.println("Error: shopDashboardButton is null!");
        }

        if (addShopButton != null) {
            addShopButton.setOnAction(event -> openAddShopScene());
        } else {
            System.err.println("Error: addShopButton is null!");
        }

        if (addOfferButton != null) {
            addOfferButton.setOnAction(event -> openAddOfferScene());
        } else {
            System.err.println("Error: addOfferButton is null!");
        }

        if (scanGiftCardButton != null) {
            scanGiftCardButton.setOnAction(event -> openScanGiftCardScene());
        } else {
            System.err.println("Error: scanGiftCardButton is null!");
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

        // Set up submit button action
        if (submitButton != null) {
            submitButton.setOnAction(event -> scanAndWithdraw());
        }
    }

    @Override
    protected void initializeAfterUserIdSet() {
        if (greetingLabel != null && userIdLabel != null) {
            greetingLabel.setText("Welcome! ");
            userIdLabel.setText("User ID : " + currentUserId);
        } else {
            System.err.println("Error: greetingLabel or userIdLabel is null!");
        }
    }

    private void scanAndWithdraw() {
        // Validate inputs
        if (giftCardIdField == null || withdrawalAmountField == null) {
            showAlert("Error", "Form fields are not properly initialized", Alert.AlertType.ERROR);
            return;
        }

        if (giftCardIdField.getText().isEmpty() || withdrawalAmountField.getText().isEmpty()) {
            showAlert("Error", "Please fill all required fields", Alert.AlertType.ERROR);
            return;
        }

        try {
            int giftCardId = Integer.parseInt(giftCardIdField.getText());
            int withdrawalAmount = Integer.parseInt(withdrawalAmountField.getText());

            if (withdrawalAmount <= 0) {
                showAlert("Error", "Withdrawal amount must be a positive number", Alert.AlertType.ERROR);
                return;
            }

            // Perform withdrawal
            boolean success = withdrawFromGiftCard(giftCardId, withdrawalAmount, currentUserId);
            if (success) {
                showAlert("Success", "Withdrawal successful! Amount deducted: " + withdrawalAmount, Alert.AlertType.INFORMATION);
                clearForm();
            } else {
                showAlert("Error", "Withdrawal failed. Check gift card ID, balance, or validity.", Alert.AlertType.ERROR);
            }
        } catch (NumberFormatException e) {
            showAlert("Error", "Invalid input format. Please enter valid numbers.", Alert.AlertType.ERROR);
        }
    }

    // Method to handle gift card withdrawal
    public boolean withdrawFromGiftCard(int giftCardId, int withdrawalAmount, int userId) {
        if (withdrawalAmount <= 0) {
            System.err.println("Error: Withdrawal amount must be positive");
            return false;
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            // Get current balance and validate gift card
            String selectSql = "SELECT balance, users_id, is_used, start_date, end_date FROM GiftCard WHERE GiftCardId = ?";
            PreparedStatement selectStatement = connection.prepareStatement(selectSql);
            selectStatement.setInt(1, giftCardId);
            ResultSet resultSet = selectStatement.executeQuery();

            if (resultSet.next()) {
                int currentBalance = resultSet.getInt("balance");
                int dbUserId = resultSet.getInt("users_id");
                boolean isUsed = resultSet.getBoolean("is_used");
                Date startDate = resultSet.getDate("start_date");
                Date endDate = resultSet.getDate("end_date");
                LocalDate currentDate = LocalDate.now();

                // Check if gift card is used
                if (isUsed) {
                    System.err.println("Error: Gift card is already used");
                    return false;
                }

                // Check if gift card is within valid date range
                if (startDate != null && endDate != null) {
                    LocalDate start = startDate.toLocalDate();
                    LocalDate end = endDate.toLocalDate();
                    if (currentDate.isBefore(start) || currentDate.isAfter(end)) {
                        System.err.println("Error: Gift card is not valid for use (outside valid date range)");
                        return false;
                    }
                }

                // Check if balance is sufficient
                if (currentBalance >= withdrawalAmount) {
                    // Update balance
                    String updateSql = "UPDATE GiftCard SET balance = ? WHERE GiftCardId = ?";
                    PreparedStatement updateStatement = connection.prepareStatement(updateSql);
                    updateStatement.setInt(1, currentBalance - withdrawalAmount);
                    updateStatement.setInt(2, giftCardId);

                    int rowsUpdated = updateStatement.executeUpdate();
                    if (rowsUpdated > 0) {
                        System.out.println("Withdrawal successful by user ID " + userId + ". New balance: " + (currentBalance - withdrawalAmount));
                        return true;
                    } else {
                        System.err.println("Error: Failed to update gift card balance");
                        return false;
                    }
                } else {
                    System.err.println("Error: Insufficient balance. Current: " + currentBalance + ", Requested: " + withdrawalAmount);
                    return false;
                }
            } else {
                System.err.println("Error: Gift card not found");
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Database Error: Failed to process withdrawal: " + e.getMessage());
            return false;
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearForm() {
        if (giftCardIdField != null) giftCardIdField.clear();
        if (withdrawalAmountField != null) withdrawalAmountField.clear();
    }

    void openShopHomepageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/ShopOwnerHomepage.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) shopDashboardButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Shop Owner Homepage");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Shop Owner Homepage: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openAddShopScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/AddShop.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) addShopButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Add Shop");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Add Shop: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openAddOfferScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/AddOffer.fxml"));
            Parent root = fxmlLoader.load();
            AddOfferController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            controller.setHostServices(hostServices);
            Stage stage = (Stage) addOfferButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Add Offer");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Add Offer: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openScanGiftCardScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/ScanGiftCard.fxml"));
            Parent root = fxmlLoader.load();
            ScanGiftCardController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            controller.setHostServices(hostServices);
            Stage stage = (Stage) scanGiftCardButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Scan Gift Card");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Scan Gift Card: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openNotificationsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/notifications_offers.fxml"));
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
        }
    }
}