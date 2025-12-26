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

public class AddShopController extends BaseController {

    @FXML private Button shopDashboardButton;
    @FXML private Button addShopButton;
    @FXML private Button addOfferButton;
    @FXML private Button scanGiftCardButton; // Renamed from addGiftCardButton
    @FXML private Button notificationsButton;
    @FXML private Button logoutButton;

    // Form fields
    @FXML private TextField shopNameField;
    @FXML private ComboBox<String> govComboBox;
    @FXML private TextField makanField;
    @FXML private Button submitButton;
    @FXML private Label greetingLabel;
    @FXML private Label userIdLabel;

    private HostServices hostServices; // HostServices for potential future use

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

        // Initialize form components
        initializeForm();

        // Set up submit button action
        if (submitButton != null) {
            submitButton.setOnAction(event -> addShop());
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

    private void initializeForm() {
        // Initialize combo box for governorates
        if (govComboBox != null) {
            govComboBox.getItems().addAll(
                    "Cairo", "Giza", "Alexandria", "Dakahlia", "Red Sea",
                    "Beheira", "Fayoum", "Gharbiya", "Ismailia", "Menofia",
                    "Minya", "Qaliubiya", "New Valley", "Suez", "Aswan",
                    "Assiut", "Beni Suef", "Port Said", "Damietta", "Sharkia",
                    "South Sinai", "Kafr Al sheikh", "Matrouh", "Luxor", "Qena", "North Sinai"
            );
        }
    }

    private void addShop() {
        // Validate inputs
        if (shopNameField == null || govComboBox == null || makanField == null) {
            showAlert("Error", "Form fields are not properly initialized", Alert.AlertType.ERROR);
            return;
        }

        if (shopNameField.getText().isEmpty() || govComboBox.getValue() == null || makanField.getText().isEmpty()) {
            showAlert("Error", "Please fill all required fields", Alert.AlertType.ERROR);
            return;
        }

        try {
            int userId = getCurrentUserId();
            try (Connection connection = DatabaseConnection.getConnection()) {
                // Insert new shop
                String sql = "INSERT INTO Shop (shopName, gov, makan, users_id) VALUES (?, ?, ?, ?)";
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                statement.setString(1, shopNameField.getText());
                statement.setString(2, govComboBox.getValue());
                statement.setString(3, makanField.getText());
                statement.setInt(4, userId);

                int rowsInserted = statement.executeUpdate();
                if (rowsInserted > 0) {
                    showAlert("Success", "Shop added successfully!", Alert.AlertType.INFORMATION);
                    clearForm();
                    openShopHomepageScene();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to save shop: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private int getCurrentUserId() {
        return currentUserId;
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearForm() {
        if (shopNameField != null) shopNameField.clear();
        if (govComboBox != null) govComboBox.getSelectionModel().clearSelection();
        if (makanField != null) makanField.clear();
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
            AddShopController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            controller.setHostServices(hostServices);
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

    void openScanGiftCardScene() { // Renamed from openAddGiftCardScene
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