package com.example.javafxproj.controller;

import com.example.javafxproj.model.DatabaseConnection;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.paint.Color;

import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

/**
 * Controller for the dashboard view.
 * Displays statistics about users, apartments, and other system data.
 */
public class DashboardController implements Initializable {
    
    /* Displays the total number of students in the system, bound to DashboardView.fxml */
    @FXML
    private Label totalStudentsLabel;
    
    /* Displays the total number of fixers in the system, bound to DashboardView.fxml */
    @FXML
    private Label totalFixersLabel;
    
    /* Displays the total number of apartment owners in the system, bound to DashboardView.fxml */
    @FXML
    private Label totalApartmentOwnersLabel;
    
    /* Displays the total number of shop owners in the system, bound to DashboardView.fxml */
    @FXML
    private Label totalShopOwnersLabel;
    
    /* Chart showing the distribution of user types, bound to DashboardView.fxml */
    @FXML
    private PieChart userTypePieChart;
    
    /* Chart showing the distribution of fixer types, bound to DashboardView.fxml */
    @FXML
    private BarChart<String, Number> fixerTypeBarChart;
    
    /* Flag indicating if database connection is available */
    private boolean databaseConnected = false;
    
    /**
     * Initializes the controller and loads dashboard data.
     * Called automatically by JavaFX when loaded by MainController.loadDashboard()
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Set default values in case database connection fails
        setDefaultValues();
        
        // Try to load data from database
        try {
            // Test database connection
            DatabaseConnection.getConnection();
            databaseConnected = true;
            
            // Load data and update UI
            loadUserStatistics();
            loadFixerStatistics();
            
            // Apply styling to charts
            styleCharts();
        } catch (Exception e) {
            System.err.println("Error connecting to database: " + e.getMessage());
            e.printStackTrace();
            
            // Show error alert
            Platform.runLater(() -> {
                Alert alert = new Alert(AlertType.WARNING);
                alert.setTitle("Database Connection Error");
                alert.setHeaderText("Could not connect to database");
                alert.setContentText("The application will display sample data instead. Please check your database configuration.");
                alert.showAndWait();
            });
        }
    }
    
    /**
     * Sets default values for UI elements when database is not available.
     * Called by initialize() before attempting database connection and as fallback when connection fails.
     */
    private void setDefaultValues() {
        // Set default counts
        totalStudentsLabel.setText("5");
        totalFixersLabel.setText("4");
        totalApartmentOwnersLabel.setText("3");
        totalShopOwnersLabel.setText("3");
        
        // Create default pie chart data
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
            new PieChart.Data("Students", 5),
            new PieChart.Data("Fixers", 4),
            new PieChart.Data("Apartment Owners", 3),
            new PieChart.Data("Shop Owners", 3)
        );
        
        userTypePieChart.setData(pieChartData);
        
        // Create default bar chart data
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Fixer Types");
        series.getData().add(new XYChart.Data<>("Hand Man", 1));
        series.getData().add(new XYChart.Data<>("Plumber", 1));
        series.getData().add(new XYChart.Data<>("Electrician", 1));
        series.getData().add(new XYChart.Data<>("Cleaner", 1));
        
        fixerTypeBarChart.getData().clear();
        fixerTypeBarChart.getData().add(series);
        
        // Apply styling
        styleCharts();
    }
    
    /**
     * Applies styling to charts for better visualization.
     * Called by both setDefaultValues() and initialize() to ensure charts are styled properly.
     */
    private void styleCharts() {
        // Style pie chart
        int colorIndex = 0;
        String[] pieColors = {"#3498db", "#2ecc71", "#e74c3c", "#9b59b6", "#f1c40f", "#1abc9c"};
        
        for (PieChart.Data data : userTypePieChart.getData()) {
            String color = pieColors[colorIndex % pieColors.length];
            
            // Add tooltips to pie chart slices
            Tooltip tooltip = new Tooltip(
                data.getName() + ": " + (int)data.getPieValue()
            );
            
            Tooltip.install(data.getNode(), tooltip);
            
            // Set event handler for hover effect
            data.getNode().setOnMouseEntered(e -> {
                data.getNode().setStyle("-fx-pie-color: derive(" + color + ", -20%);");
            });
            
            data.getNode().setOnMouseExited(e -> {
                data.getNode().setStyle("-fx-pie-color: " + color + ";");
            });
            
            colorIndex++;
        }
        
        // Style bar chart
        for (XYChart.Series<String, Number> series : fixerTypeBarChart.getData()) {
            int barIndex = 0;
            for (XYChart.Data<String, Number> item : series.getData()) {
                String color = pieColors[barIndex % pieColors.length];
                
                // Add tooltips to bars
                Tooltip tooltip = new Tooltip(
                    item.getXValue() + ": " + item.getYValue()
                );
                
                Tooltip.install(item.getNode(), tooltip);
                
                // Set event handler for hover effect
                item.getNode().setStyle("-fx-bar-fill: " + color + ";");
                
                item.getNode().setOnMouseEntered(e -> {
                    item.getNode().setStyle("-fx-bar-fill: derive(" + color + ", -20%);");
                });
                
                item.getNode().setOnMouseExited(e -> {
                    item.getNode().setStyle("-fx-bar-fill: " + color + ";");
                });
                
                barIndex++;
            }
        }
    }
    
    /**
     * Loads user statistics from the database and updates UI elements.
     * Called by initialize() when database connection is available.
     */
    private void loadUserStatistics() {
        if (!databaseConnected) return;
        
        try {
            // Clear existing data
            userTypePieChart.getData().clear();
            
            // Count students
            ResultSet studentsResult = DatabaseConnection.executeQuery(
                "SELECT COUNT(*) AS count FROM Users WHERE usertype = 'Studend'");
            if (studentsResult.next()) {
                int count = studentsResult.getInt("count");
                totalStudentsLabel.setText(String.valueOf(count));
            }
            
            // Count fixers
            ResultSet fixersResult = DatabaseConnection.executeQuery(
                "SELECT COUNT(*) AS count FROM Users WHERE usertype = 'Fixer'");
            if (fixersResult.next()) {
                int count = fixersResult.getInt("count");
                totalFixersLabel.setText(String.valueOf(count));
            }
            
            // Count apartment owners
            ResultSet apartmentOwnersResult = DatabaseConnection.executeQuery(
                "SELECT COUNT(*) AS count FROM Users WHERE usertype = 'ApartmentOwner'");
            if (apartmentOwnersResult.next()) {
                int count = apartmentOwnersResult.getInt("count");
                totalApartmentOwnersLabel.setText(String.valueOf(count));
            }
            
            // Count shop owners
            ResultSet shopOwnersResult = DatabaseConnection.executeQuery(
                "SELECT COUNT(*) AS count FROM Users WHERE usertype = 'ShopOwner'");
            if (shopOwnersResult.next()) {
                int count = shopOwnersResult.getInt("count");
                totalShopOwnersLabel.setText(String.valueOf(count));
            }
            
            // Create pie chart data
            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
                new PieChart.Data("Students", Integer.parseInt(totalStudentsLabel.getText())),
                new PieChart.Data("Fixers", Integer.parseInt(totalFixersLabel.getText())),
                new PieChart.Data("Apartment Owners", Integer.parseInt(totalApartmentOwnersLabel.getText())),
                new PieChart.Data("Shop Owners", Integer.parseInt(totalShopOwnersLabel.getText()))
            );
            
            userTypePieChart.setData(pieChartData);
            
        } catch (SQLException e) {
            System.err.println("Error loading user statistics: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Loads fixer statistics from the database and updates the bar chart.
     * Called by initialize() when database connection is available.
     */
    private void loadFixerStatistics() {
        if (!databaseConnected) return;
        
        try {
            // Clear existing data
            fixerTypeBarChart.getData().clear();
            
            // Create series for the bar chart
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Fixer Types");
            
            // Count fixers by type
            ResultSet fixerTypesResult = DatabaseConnection.executeQuery(
                "SELECT Fixertype, COUNT(*) AS count FROM Users " +
                "WHERE usertype = 'Fixer' AND Fixertype IS NOT NULL " +
                "GROUP BY Fixertype ORDER BY count DESC");
            
            while (fixerTypesResult.next()) {
                String fixerType = fixerTypesResult.getString("Fixertype");
                int count = fixerTypesResult.getInt("count");
                
                // Skip empty fixer types
                if (fixerType != null && !fixerType.isEmpty()) {
                    series.getData().add(new XYChart.Data<>(fixerType, count));
                }
            }
            
            // Add data to chart
            fixerTypeBarChart.getData().add(series);
            
            // Style the chart
            styleCharts();
        } catch (SQLException e) {
            System.err.println("Error loading fixer statistics: " + e.getMessage());
            e.printStackTrace();
        }
    }
} 