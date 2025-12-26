package com.example.demo3;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ShopOwnerHomepageController extends BaseController {

    @FXML private Button shopDashboardButton;
    @FXML private Button addShopButton;
    @FXML private Button addOfferButton;
    @FXML private Button scanGiftCardButton;
    @FXML private Button notificationsButton;
    @FXML private Button logoutButton;
    @FXML private Label welcomeLabel;
    @FXML private Text shopsCountText;
    @FXML private Text offersCountText;

    @FXML
    public void initialize() {
        System.out.println("Initializing ShopOwnerHomepageController");
        setupButtonActions();
        checkUserIdAndUpdateCounts();
    }

    private void setupButtonActions() {
        if (shopDashboardButton != null) {
            System.out.println("shopDashboardButton initialized");
            shopDashboardButton.setOnAction(event -> {
                System.out.println("Navigating to Shop Homepage");
                openShopHomepageScene();
            });
        } else {
            System.err.println("Error: shopDashboardButton is null!");
        }

        if (addShopButton != null) {
            System.out.println("addShopButton initialized");
            addShopButton.setOnAction(event -> {
                System.out.println("Navigating to Add Shop");
                openAddShopScene();
            });
        } else {
            System.err.println("Error: addShopButton is null!");
        }

        if (addOfferButton != null) {
            System.out.println("addOfferButton initialized");
            addOfferButton.setOnAction(event -> {
                System.out.println("Navigating to Add Offer");
                openAddOfferScene();
            });
        } else {
            System.err.println("Error: addOfferButton is null!");
        }

        if (scanGiftCardButton != null) {
            System.out.println("scanGiftCardButton initialized");
            scanGiftCardButton.setOnAction(event -> {
                System.out.println("Navigating to Scan Gift Card");
                openScanGiftCardScene();
            });
        } else {
            System.err.println("Error: scanGiftCardButton is null!");
        }

        if (notificationsButton != null) {
            System.out.println("notificationsButton initialized");
            notificationsButton.setOnAction(event -> {
                System.out.println("Navigating to Notifications");
                openNotificationsScene();
            });
        } else {
            System.err.println("Error: notificationsButton is null!");
        }

        if (logoutButton != null) {
            System.out.println("logoutButton initialized");
            logoutButton.setOnAction(event -> {
                System.out.println("Navigating to Logout");
                logout();
            });
        } else {
            System.err.println("Error: logoutButton is null!");
        }
    }

    private void checkUserIdAndUpdateCounts() {
        if (currentUserId != 0) {
            System.out.println("User ID set, updating counts: " + currentUserId);
            updateCounts();
        } else {
            System.out.println("User ID not set");
        }
    }

    @Override
    protected void initializeAfterUserIdSet() {
        System.out.println("initializeAfterUserIdSet called with userId: " + currentUserId);
        if (welcomeLabel != null) {
            welcomeLabel.setText("Hello, Shop Owner No. : " + currentUserId);
        } else {
            System.err.println("Error: welcomeLabel is null!");
        }
        updateCounts();
    }

    private void updateCounts() {
        if (currentUserId == 0) {
            System.out.println("Cannot update counts: User ID is not set");
            return;
        }

        if (shopsCountText != null) {
            int shopCount = getShopCountForShopOwner(currentUserId);
            shopsCountText.setText(String.valueOf(shopCount));
            System.out.println("Shop count updated: " + shopCount);
        } else {
            System.err.println("Error: shopsCountText is null!");
        }

        if (offersCountText != null) {
            int offerCount = getOfferCountForShopOwner(currentUserId);
            offersCountText.setText(String.valueOf(offerCount));
            System.out.println("Offer count updated: " + offerCount);
        } else {
            System.err.println("Error: offersCountText is null!");
        }
    }

    private int getShopCountForShopOwner(int userId) {
        int count = 0;
        try (Connection connection = DatabaseConnection.getConnection()) {
            String sql = "SELECT COUNT(*) FROM Shop WHERE users_id = ?";
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setInt(1, userId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                count = resultSet.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to fetch shop count: " + e.getMessage(), Alert.AlertType.ERROR);
        }
        return count;
    }

    private int getOfferCountForShopOwner(int userId) {
        int count = 0;
        try (Connection connection = DatabaseConnection.getConnection()) {
            String sql = "SELECT COUNT(*) FROM Offer o JOIN Shop s ON o.shopID = s.shopID WHERE s.users_id = ?";
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setInt(1, userId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                count = resultSet.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to fetch offer count: " + e.getMessage(), Alert.AlertType.ERROR);
        }
        return count;
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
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
            System.out.println("Shop Owner Homepage loaded successfully");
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
            controller.setHostServices(null);
            Stage stage = (Stage) addShopButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Add Shop");
            stage.show();
            System.out.println("Add Shop loaded successfully");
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
            controller.setHostServices(null);
            Stage stage = (Stage) addOfferButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Add Offer");
            stage.show();
            System.out.println("Add Offer loaded successfully");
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
            controller.setHostServices(null);
            Stage stage = (Stage) scanGiftCardButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Scan Gift Card");
            stage.show();
            System.out.println("Scan Gift Card loaded successfully");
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
            System.out.println("Notifications loaded successfully");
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
            System.out.println("Logout and Login page loaded successfully");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Login: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
}