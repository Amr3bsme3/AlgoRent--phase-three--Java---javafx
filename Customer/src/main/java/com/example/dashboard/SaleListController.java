package com.example.dashboard;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.*;

public class SaleListController {

    @FXML
    private Button analyticsButton;
    @FXML
    private Button ticketsButton;
    @FXML
    private Button dashboardButton;
    @FXML
    private Button usersButton;
    @FXML
    private Button historyButton;
    @FXML
    private Button saleListButton;
    @FXML
    private Button reportsButton;
    @FXML
    private Button settingsButton;
    @FXML
    private Button newLoginButton;
    @FXML
    private Button logoutButton;

    @FXML
    private ComboBox<String> combo_2;
    @FXML
    private Button button_2;

    @FXML
    private Button services_button;

    @FXML
    private Button Complain_button;
    @FXML
    private Label label_2;
    @FXML
    private TableView<FacilityResult> table_2;
    @FXML
    private TableColumn<FacilityResult, String> facilityColumn;
    @FXML
    private TableColumn<FacilityResult, Number> levelColumn;

    @FXML
    private Button toprate_button;

    @FXML
    private Button rec_button1;

    private HealthFacilityFinder healthFacilityFinder;
    private ObservableList<FacilityResult> tableData;
    private int userId = SessionManager.getInstance().getUserId();

    // Data model for table rows
    public static class FacilityResult {
        private final SimpleStringProperty facility;
        private final SimpleIntegerProperty level;

        public FacilityResult(String facility, int level) {
            this.facility = new SimpleStringProperty(facility);
            this.level = new SimpleIntegerProperty(level);
        }

        public String getFacility() {
            return facility.get();
        }

        public SimpleStringProperty facilityProperty() {
            return facility;
        }

        public Number getLevel() {
            return level.get();
        }

        public SimpleIntegerProperty levelProperty() {
            return level;
        }
    }

    public void initialize() {
        // Initialize HealthFacilityFinder and populate areas
        healthFacilityFinder = new HealthFacilityFinder();
        populateComboBox();

        // Set up table columns
        facilityColumn.setCellValueFactory(cellData -> cellData.getValue().facilityProperty());
        levelColumn.setCellValueFactory(cellData -> cellData.getValue().levelProperty());
        tableData = FXCollections.observableArrayList();
        table_2.setItems(tableData);

        // Set button action
        button_2.setOnAction(event -> handleFindFacilities());

        // Navigation button actions
        dashboardButton.setOnAction(event -> openHomePageScene());
        usersButton.setOnAction(event -> openUserScene());
        historyButton.setOnAction(event -> openHistoryScene());
        analyticsButton.setOnAction(event -> openAnalyticsScene());
        ticketsButton.setOnAction(event -> openTicketScene());
        saleListButton.setOnAction(event -> openSaleListScene());
        reportsButton.setOnAction(event -> openReportsScene());
        settingsButton.setOnAction(event -> openSettingsScene());
        services_button.setOnAction(event -> openServicesScene());
        toprate_button.setOnAction(event -> openChatBotScene());
        Complain_button.setOnAction(event -> openComplainScene());
        rec_button1.setOnAction(actionEvent -> openRecScene());

        // Check if newLoginButton exists before setting action
        if (newLoginButton != null) {
            newLoginButton.setOnAction(event -> openNewLoginScene());
        }
        logoutButton.setOnAction(event -> openLogoutScene());
    }

    private void populateComboBox() {
        ObservableList<String> areas = FXCollections.observableArrayList(healthFacilityFinder.getGraph().keySet());
        combo_2.setItems(areas);
        combo_2.setPromptText("Choose an area");
    }

    private void handleFindFacilities() {
        String selectedArea = combo_2.getSelectionModel().getSelectedItem();
        if (selectedArea == null) {
            showAlert("No Area Selected", "Please select an area from the dropdown.");
            return;
        }

        tableData.clear();
        Map<Integer, List<String>> levelFacilities = healthFacilityFinder.findFacilities(selectedArea);

        if (!levelFacilities.isEmpty()) {
            for (Map.Entry<Integer, List<String>> entry : levelFacilities.entrySet()) {
                int level = entry.getKey();
                for (String facility : entry.getValue()) {
                    tableData.add(new FacilityResult(facility, level));
                }
            }
        } else {
            showAlert("No Facilities Found", "No health facilities found reachable from \"" + selectedArea + "\".");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Navigation methods
    void openHomePageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("HomePage.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) dashboardButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Home Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Home Page");
        }
    }

    void openUserScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("user-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) usersButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Apartments View");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading User View");
        }
    }

    void openHistoryScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("History.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) historyButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("History");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading History View");
        }
    }

    void openAnalyticsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("hello-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) analyticsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Analytics");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Analytics View");
        }
    }

    void openTicketScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("Ticket.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) ticketsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Ticket Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Ticket View");
        }
    }

    void openSaleListScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("SaleList.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) saleListButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Sale List Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Sale List View");
        }
    }

    void openReportsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("map-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) reportsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Reports Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Reports View");
        }
    }

    void openSettingsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("Settings.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) settingsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Settings Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Settings View");
        }
    }

    void openNewLoginScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("NewLogin.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) newLoginButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("New Login Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading New Login View");
        }
    }

    void openLogoutScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("Logout.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Logout Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Logout View");
        }
    }

    void openServicesScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("services.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) services_button.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("services Page  " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading services View");
        }
    }



    void openChatBotScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("ChatBot.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) toprate_button.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("services Page  " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading services View");
        }
    }





    void openComplainScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Complain.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) Complain_button.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Complain Page  " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Complain View");
        }
    }





    void openRecScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Recomendation.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) rec_button1.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Complain Page  " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Complain View");
        }
    }









    public void setUserId(int userId) {
        this.userId = userId;
    }
}
