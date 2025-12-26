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

public class HomePageController extends BaseController {

    @FXML private Button dashboardButton;
    @FXML private Button usersButton;
    @FXML private Button showApartmentButton;
    @FXML private Button complaintsButton;
    @FXML private Button notificationsButton;
    @FXML private Button logoutButton;
    @FXML private Label welcomeLabel;
    @FXML private Text apartmentsCountText;

    @FXML
    public void initialize() {
        dashboardButton.setOnAction(event -> openHomePageScene());
        usersButton.setOnAction(event -> openAddApartmentScene());
        showApartmentButton.setOnAction(event -> openShowApartmentScene());
        complaintsButton.setOnAction(event -> openComplaintsScene());
        notificationsButton.setOnAction(event -> openNotificationsScene());
        logoutButton.setOnAction(event -> logout());
        if (currentUserId != 0) {
            updateApartmentsCount();
        }
    }

    @Override
    protected void initializeAfterUserIdSet() {
        welcomeLabel.setText("Hello, User No. : " + currentUserId);
        updateApartmentsCount();
    }

    private void updateApartmentsCount() {
        int count = getApartmentCountForUser(currentUserId);
        apartmentsCountText.setText(String.valueOf(count));
    }

    void openHomePageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/HomePage.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) dashboardButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Home Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Home Page: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openAddApartmentScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/AddApartment.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) usersButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Add Apartment");
            stage.show();
            System.out.println("Add Apartment view loaded successfully");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Add Apartment: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openShowApartmentScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/DisplayApartments.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) showApartmentButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Display Apartments");
            stage.show();
            System.out.println("Display Apartments view loaded successfully");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Display Apartments: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openComplaintsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/Complaints.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) complaintsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Complaints");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Complaints: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openNotificationsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/NotificationApartment.fxml"));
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
        } catch (NullPointerException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Logout button or its scene is null!", Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}