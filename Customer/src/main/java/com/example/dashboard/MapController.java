package com.example.dashboard;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import netscape.javascript.JSObject;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class MapController {
    @FXML private WebView mapWebView;
    @FXML private ComboBox<String> startCity;
    @FXML private ComboBox<String> endCity;
    @FXML private Button findPathButton;
    @FXML private CheckBox themeToggle;
    @FXML private Button backButton;

    private WebEngine webEngine;
    private Graph graph;

    @FXML
    private void initialize() {
        webEngine = mapWebView.getEngine();
        webEngine.load(getClass().getResource("map.html").toExternalForm());

        webEngine.getLoadWorker().stateProperty().addListener((obs, old, newState) -> {
            if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) webEngine.executeScript("window");
                window.setMember("java", this);
                initializeGraph();
                initializeCities();
            } else if (newState == javafx.concurrent.Worker.State.FAILED) {
                System.out.println("WebView failed to load: " + webEngine.getLoadWorker().getException());
            }
        });

        setupThemeToggle();
    }

    private void initializeGraph() {
        graph = new Graph();
        List<String> locations = Arrays.asList(
                "Elsadaka", "Kima", "ElSeil", "ElEshara", "ElAkkad", "ElRedwan", "Koror",
                "ElMahmoudia", "ElSheikh Haroun", "ElNafak", "ElMahatta", "Aswan Gedida",
                "ElAcademia", "Aswan University", "Moderia"
        );

        // Add vertices only, no edges (OSRM will handle paths)
        for (String location : locations) {
            graph.addVertex(location);
        }
    }

    private void initializeCities() {
        List<String> locations = Arrays.asList(
                "Elsadaka", "Kima", "ElSeil", "ElEshara", "ElAkkad", "ElRedwan", "Koror",
                "ElMahmoudia", "ElSheikh Haroun", "ElNafak", "ElMahatta", "Aswan Gedida",
                "ElAcademia", "Aswan University", "Moderia"
        );
        startCity.getItems().addAll(locations);
        endCity.getItems().addAll(locations);
        startCity.setValue("ElRedwan"); // Set default to ElRedwan
        endCity.setValue("ElAcademia"); // Set default to ElAcademia
        webEngine.executeScript("initializeMap('" + String.join("','", locations) + "');");
    }

    private void setupThemeToggle() {
        themeToggle.selectedProperty().addListener((obs, old, newVal) -> {
            mapWebView.getScene().getStylesheets().clear();
            mapWebView.getScene().getStylesheets().add(
                    getClass().getResource(newVal ? "src/main/java/resources/styles.cc" : "src/main/java/resources/light-theme.css").toExternalForm()
            );
        });
    }

    @FXML
    private void findPath() {
        System.out.println("Find Path button clicked");
        String start = startCity.getValue();
        String end = endCity.getValue();
        String mode = "driving"; // Default to driving, can be changed to "walking"
        System.out.println("Start: " + start + ", End: " + end + ", Mode: " + mode);

        if (start == null || end == null) {
            System.out.println("Start or End is null. Please select both locations.");
            webEngine.executeScript("alert('Please select both start and end locations.');");
            return;
        }

        try {
            webEngine.executeScript("drawPathFromJava('" + start + "', '" + end + "', '" + mode + "');");
        } catch (Exception e) {
            System.out.println("Error executing drawPath: " + e.getMessage());
            webEngine.executeScript("alert('Error drawing path: " + e.getMessage() + "');");
        }
    }

    @FXML
    private void goBack() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("HomePage.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            System.out.println("Error loading HomePage.fxml: " + e.getMessage());
            webEngine.executeScript("alert('Error navigating back: " + e.getMessage() + "');");
        }
    }

    public void updateStatus(String message) {
        System.out.println("Status: " + message);
    }
}