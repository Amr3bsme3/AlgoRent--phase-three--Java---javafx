package com.example.dashboard;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class HelloController {

    @FXML
    private TextField minPriceField;
    @FXML
    private TextField maxPriceField;
    @FXML
    private TextField capacityField;
    @FXML
    private TextField locationField;
    @FXML
    private ComboBox<String> genderCombo;
    @FXML
    private TextField governorateField;
    @FXML
    private TableView<Apartment> apartmentsTable;
    @FXML
    private TableColumn<Apartment, Integer> idColumn;
    @FXML
    private TableColumn<Apartment, String> descriptionColumn;
    @FXML
    private TableColumn<Apartment, String> locationColumn;
    @FXML
    private TableColumn<Apartment, Integer> capacityColumn;
    @FXML
    private TableColumn<Apartment, String> priceColumn;
    @FXML
    private TableColumn<Apartment, String> governorateColumn;
    @FXML
    private TableColumn<Apartment, String> genderColumn;
    @FXML
    private TableColumn<Apartment, String> availabilityColumn;
    @FXML
    private Button resetButton;

    // Sidebar Buttons
    @FXML
    private Button dashboardButton;
    @FXML
    private Button usersButton;
    @FXML
    private Button historyButton;
    @FXML
    private Button analyticsButton;
    @FXML
    private Button ticketsButton;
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
    private Button Complain_button;
    @FXML
    private Button toprate_button;
    @FXML
    private Button services_button;

    @FXML
    private Button rec_button1;

    private ObservableList<Apartment> apartmentList = FXCollections.observableArrayList();
    private PauseTransition debounceTimer;

    public void initialize() {
        // Set up table columns
        idColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getApartmentId()).asObject());
        descriptionColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDescription()));
        locationColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getLocation()));
        capacityColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getCapacity()).asObject());
        priceColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPrice()));
        governorateColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getGov()));
        genderColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getGender()));
        availabilityColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAvailability()));

        apartmentsTable.setItems(apartmentList);

        // Set ComboBox items programmatically
        genderCombo.setItems(FXCollections.observableArrayList("Male", "Female", "Any"));

        // Set up navigation
        usersButton.setOnAction(event -> openUserScene());
        historyButton.setOnAction(event -> openhistoryScene());
        dashboardButton.setOnAction(event -> openHomePageScene());
        analyticsButton.setOnAction(event -> openAnalyticsScene());
        ticketsButton.setOnAction(event -> openTicketScene());
        saleListButton.setOnAction(event -> openSaleListScene());
        reportsButton.setOnAction(event -> openReportsScene());
        settingsButton.setOnAction(event -> openSettingsScene());
        services_button.setOnAction(event -> openServicesScene());
        toprate_button.setOnAction(event -> openChatBotScene());
        Complain_button.setOnAction(actionEvent -> openComplainScene());
        rec_button1.setOnAction(actionEvent -> openRecScene());

        // Initialize debounce timer (300ms delay)
        debounceTimer = new PauseTransition(Duration.millis(300));
        debounceTimer.setOnFinished(event -> handleSearch());

        // Add listeners for real-time search
        minPriceField.textProperty().addListener((obs, oldValue, newValue) -> debounceTimer.playFromStart());
        maxPriceField.textProperty().addListener((obs, oldValue, newValue) -> debounceTimer.playFromStart());
        capacityField.textProperty().addListener((obs, oldValue, newValue) -> debounceTimer.playFromStart());
        locationField.textProperty().addListener((obs, oldValue, newValue) -> debounceTimer.playFromStart());
        governorateField.textProperty().addListener((obs, oldValue, newValue) -> debounceTimer.playFromStart());
        genderCombo.valueProperty().addListener((obs, oldValue, newValue) -> debounceTimer.playFromStart());
    }

    @FXML
    private void handleSearch() {
        apartmentList.clear();

        // Check if all fields are empty
        if (minPriceField.getText().trim().isEmpty() &&
                maxPriceField.getText().trim().isEmpty() &&
                capacityField.getText().trim().isEmpty() &&
                locationField.getText().trim().isEmpty() &&
                (genderCombo.getValue() == null || genderCombo.getValue().equals("Any")) &&
                governorateField.getText().trim().isEmpty()) {
            return; // No criteria, no need to show alert in real-time mode
        }

        String query = "SELECT apartment_id, description, location, capacity, price, gov, gender, availability " +
                "FROM [AlgoRent_oop].[dbo].[Apartment] WHERE show = 2";
        StringBuilder conditions = new StringBuilder();
        ObservableList<Object> parameters = FXCollections.observableArrayList();

        // Handle price range
        Double minPrice = null;
        Double maxPrice = null;

        if (!minPriceField.getText().trim().isEmpty()) {
            try {
                minPrice = Double.parseDouble(minPriceField.getText().trim());
                if (minPrice < 0) {
                    return; // Invalid input, skip search
                }
                conditions.append(" AND price >= ?");
                parameters.add(minPrice);
            } catch (NumberFormatException e) {
                return; // Invalid input, skip search
            }
        }

        if (!maxPriceField.getText().trim().isEmpty()) {
            try {
                maxPrice = Double.parseDouble(maxPriceField.getText().trim());
                if (maxPrice < 0) {
                    return; // Invalid input, skip search
                }
                conditions.append(" AND price <= ?");
                parameters.add(maxPrice);
            } catch (NumberFormatException e) {
                return; // Invalid input, skip search
            }
        }

        // Validate min price is not greater than max price
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            return; // Invalid range, skip search
        }

        if (!capacityField.getText().trim().isEmpty()) {
            try {
                int capacity = Integer.parseInt(capacityField.getText().trim());
                if (capacity < 0) {
                    return; // Invalid input, skip search
                }
                conditions.append(" AND capacity >= ?");
                parameters.add(capacity);
            } catch (NumberFormatException e) {
                return; // Invalid input, skip search
            }
        }

        if (!locationField.getText().trim().isEmpty()) {
            conditions.append(" AND location LIKE ?");
            parameters.add("%" + locationField.getText().trim() + "%");
        }

        if (genderCombo.getValue() != null && !genderCombo.getValue().equals("Any")) {
            conditions.append(" AND gender = ?");
            parameters.add(genderCombo.getValue());
        }

        if (!governorateField.getText().trim().isEmpty()) {
            conditions.append(" AND gov LIKE ?");
            parameters.add("%" + governorateField.getText().trim() + "%");
        }

        query += conditions.toString();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            for (int i = 0; i < parameters.size(); i++) {
                stmt.setObject(i + 1, parameters.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Apartment apartment = new Apartment(
                        rs.getInt("apartment_id"),
                        rs.getString("description"),
                        rs.getString("location"),
                        rs.getInt("capacity"),
                        rs.getString("price"),
                        rs.getString("gov"),
                        rs.getString("gender"),
                        rs.getString("availability")
                );
                apartmentList.add(apartment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // Suppress alerts in real-time mode to avoid interrupting user
        }
    }

    @FXML
    private void handleReset() {
        minPriceField.clear();
        maxPriceField.clear();
        capacityField.clear();
        locationField.clear();
        genderCombo.setValue(null);
        governorateField.clear();
        apartmentList.clear();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Apartment model class
    public static class Apartment {
        private final int apartmentId;
        private final String description;
        private final String location;
        private final int capacity;
        private final String price;
        private final String gov;
        private final String gender;
        private final String availability;

        public Apartment(int apartmentId, String description, String location, int capacity,
                         String price, String gov, String gender, String availability) {
            this.apartmentId = apartmentId;
            this.description = description;
            this.location = location;
            this.capacity = capacity;
            this.price = price;
            this.gov = gov;
            this.gender = gender;
            this.availability = availability;
        }

        public int getApartmentId() {
            return apartmentId;
        }

        public String getDescription() {
            return description;
        }

        public String getLocation() {
            return location;
        }

        public int getCapacity() {
            return capacity;
        }

        public String getPrice() {
            return price;
        }

        public String getGov() {
            return gov;
        }

        public String getGender() {
            return gender;
        }

        public String getAvailability() {
            return availability;
        }
    }
    int userId = SessionManager.getInstance().getUserId();
    // Navigation methods (unchanged)
    void openUserScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("user-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) usersButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Apartments View "+ userId );
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading User View");
        }
    }

    void openhistoryScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("History.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) historyButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("History");
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading History View");
        }
    }

    void openHomePageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("HomePage.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) dashboardButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Home Page");
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Home Page View");
        }
    }

    void openAnalyticsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) analyticsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Analytics");
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Analytics View");
        }
    }

    void openTicketScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Ticket.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) ticketsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Ticket Page");
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Ticket View");
        }
    }

    void openSaleListScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("SaleList.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) saleListButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("SaleList Page");
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading SaleList View");
        }
    }

    void openReportsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("map-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) reportsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Reports Page");
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Reports View");
        }
    }

    void openSettingsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Settings.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) settingsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Settings Page");
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Settings View");
        }
    }






    void openServicesScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("services.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) services_button.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("services Page");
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
            userstage.setTitle("services Page");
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







}