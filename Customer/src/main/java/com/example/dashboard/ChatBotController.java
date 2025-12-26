package com.example.dashboard;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ChatBotController {

    @FXML private Label welcomeLabel;
    @FXML private Button analyticsButton;
    @FXML private Button dashboardButton;
    @FXML private Button usersButton;
    @FXML private Button historyButton;
    @FXML private Button ticketsButton;
    @FXML private Button saleListButton;
    @FXML private Button reportsButton;
    @FXML private Button settingsButton;
    @FXML private Button services_button;
    @FXML private Button toprate_button;
    @FXML private Button Complain_button;
    @FXML private Button rec_button1;
    @FXML private ComboBox<String> fixerTypeComboBox;
    @FXML private TableView<Fixer> topRatedTable;
    @FXML private TableColumn<Fixer, String> nameColumn;
    @FXML private TableColumn<Fixer, String> fixerTypeColumn;
    @FXML private TableColumn<Fixer, Double> averageRateColumn;
    @FXML private TableColumn<Fixer, Integer> totalRatingsColumn;
    @FXML private TableColumn<Fixer, String> emailColumn;
    @FXML private TableColumn<Fixer, String> govColumn;

    private ObservableList<Fixer> fixerData = FXCollections.observableArrayList();
    private ObservableList<String> fixerTypes = FXCollections.observableArrayList("All", "Hand Man", "Plumber", "Electrician", "Cleaner");
    private int userId = SessionManager.getInstance().getUserId();

    public static class Fixer {
        private final String name;
        private final String fixerType;
        private final double averageRate;
        private final int totalRatings;
        private final String email;
        private final String gov;

        public Fixer(String name, String fixerType, double averageRate, int totalRatings, String email, String gov) {
            this.name = name;
            this.fixerType = fixerType;
            this.averageRate = averageRate;
            this.totalRatings = totalRatings;
            this.email = email;
            this.gov = gov;
        }

        public String getName() { return name; }
        public String getFixerType() { return fixerType; }
        public double getAverageRate() { return averageRate; }
        public int getTotalRatings() { return totalRatings; }
        public String getEmail() { return email; }
        public String getGov() { return gov; }
    }

    @FXML
    public void initialize() {
        // Existing button event handlers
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
        Complain_button.setOnAction(event -> openComplainScene());
        rec_button1.setOnAction(event -> openRecScene());

        // Initialize ComboBox
        fixerTypeComboBox.setItems(fixerTypes);
        fixerTypeComboBox.setValue("All");
        fixerTypeComboBox.setOnAction(event -> loadFixerData());

        // Initialize Table Columns
        nameColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getName()));
        fixerTypeColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getFixerType()));
        averageRateColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getAverageRate()).asObject());
        totalRatingsColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getTotalRatings()).asObject());
        emailColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getEmail()));
        govColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getGov()));

        topRatedTable.setItems(fixerData);

        // Load initial data
        loadFixerData();
    }

    private void loadFixerData() {
        fixerData.clear();
        String selectedFixerType = fixerTypeComboBox.getValue();
        String sql = "SELECT u.user_id, u.name, u.Fixertype, u.email, u.gov, AVG(r.rate) as avg_rate, COUNT(r.rate_id) as total_ratings " +
                "FROM [dbo].[Users] u LEFT JOIN [dbo].[Rate] r ON u.user_id = r.users_id " +
                "WHERE u.usertype = 'Fixer' " +
                (selectedFixerType.equals("All") ? "" : "AND u.Fixertype = ? ") +
                "GROUP BY u.user_id, u.name, u.Fixertype, u.email, u.gov " +
                "ORDER BY avg_rate DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (!selectedFixerType.equals("All")) {
                stmt.setString(1, selectedFixerType);
            }
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String name = rs.getString("name");
                String fixerType = rs.getString("Fixertype");
                double avgRate = rs.getDouble("avg_rate");
                int totalRatings = rs.getInt("total_ratings");
                String email = rs.getString("email");
                String gov = rs.getString("gov");
                fixerData.add(new Fixer(name, fixerType, avgRate, totalRatings, email, gov));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to load top rated fixers: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Existing scene navigation methods
    void openUserScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("user-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) usersButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Apartments View " + userId);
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
            userstage.setTitle("History   " + userId);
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
            userstage.setTitle("Home Page   " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading History View");
        }
    }

    void openAnalyticsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) analyticsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Analytics  " + userId);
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
            userstage.setTitle("Ticket Page  " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Analytics View");
        }
    }

    void openSaleListScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("SaleList.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) saleListButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("SaleList Page  " + userId);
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
            userstage.setTitle("reports Page   " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading reports View");
        }
    }

    void openSettingsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Settings.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) settingsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Settings Page   " + userId);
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
            userstage.setTitle("Top Rated Fixers  " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Top Rated View");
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
            userstage.setTitle("Recommendation Page  " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Recommendation View");
        }
    }
}