package com.example.dashboard;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatBotApp extends Application {
    private VBox chatBox;
    private TextField inputField;
    private ScrollPane chatScrollPane;
    private Connection connection;
    private HBox typingIndicator;

    // Data class for apartment table rows
    public static class Apartment {
        private final int id;
        private final String location;
        private final double price;
        private final int capacity;
        private final String gender;

        public Apartment(int id, String location, double price, int capacity, String gender) {
            this.id = id;
            this.location = location;
            this.price = price;
            this.capacity = capacity;
            this.gender = gender;
        }

        public int getId() { return id; }
        public String getLocation() { return location; }
        public double getPrice() { return price; }
        public int getCapacity() { return capacity; }
        public String getGender() { return gender; }
    }

    // Data class for offer table rows
    public static class Offer {
        private final int offerId;
        private final double discount;
        private final String shopName;
        private final String startDate;
        private final String city;

        public Offer(int offerId, double discount, String shopName, String startDate, String city) {
            this.offerId = offerId;
            this.discount = discount;
            this.shopName = shopName;
            this.startDate = startDate;
            this.city = city;
        }

        public int getOfferId() { return offerId; }
        public double getDiscount() { return discount; }
        public String getShopName() { return shopName; }
        public String getStartDate() { return startDate; }
        public String getCity() { return city; }
    }

    @Override
    public void start(Stage primaryStage) {
        // Create main layout
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #E3F2FD, #BBDEFB);");

        // Chat area (center)
        chatBox = new VBox(10);
        chatBox.setPadding(new Insets(10));
        chatBox.setStyle("-fx-background-color: transparent;");
        chatScrollPane = new ScrollPane(chatBox);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        addMessage("Ja3far: Welcome to AlgoRent! How can I assist you today?", false);

        // Typing indicator
        typingIndicator = createTypingIndicator();
        typingIndicator.setVisible(false);
        chatBox.getChildren().add(0, typingIndicator);

        // Input area (bottom)
        HBox inputBox = new HBox(10);
        inputBox.setPadding(new Insets(10));
        inputBox.setStyle("-fx-background-color: #1976D2;");
        inputField = new TextField();
        inputField.setPromptText("Type your query...");
        inputField.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #000000; -fx-font-size: 14px; -fx-border-radius: 20px; -fx-background-radius: 20px;");
        Button sendButton = new Button("Send");
        sendButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-size: 14px; -fx-border-radius: 20px; -fx-background-radius: 20px;");
        sendButton.setOnAction(e -> handleUserInput());
        inputField.setOnAction(e -> handleUserInput());
        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(200), sendButton);
        scaleIn.setToX(1.1);
        scaleIn.setToY(1.1);
        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(200), sendButton);
        scaleOut.setToX(1.0);
        scaleOut.setToY(1.0);
        sendButton.setOnMouseEntered(e -> scaleIn.play());
        sendButton.setOnMouseExited(e -> scaleOut.play());
        inputBox.getChildren().addAll(inputField, sendButton);
        HBox.setHgrow(inputField, Priority.ALWAYS);

        // Set layout
        root.setCenter(chatScrollPane);
        root.setBottom(inputBox);

        // Initialize database
        initializeDatabase();

        // Scene and stage
        Scene scene = new Scene(root, 800, 600);
        primaryStage.setTitle("AlgoRent Chatbot");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private HBox createTypingIndicator() {
        HBox indicator = new HBox(5);
        indicator.setPadding(new Insets(5));
        indicator.setAlignment(Pos.CENTER_LEFT);
        for (int i = 0; i < 3; i++) {
            Circle dot = new Circle(4, Color.GRAY);
            FadeTransition fade = new FadeTransition(Duration.millis(500), dot);
            fade.setFromValue(0.3);
            fade.setToValue(1.0);
            fade.setCycleCount(Animation.INDEFINITE);
            fade.setAutoReverse(true);
            fade.setDelay(Duration.millis(i * 150));
            fade.play();
            indicator.getChildren().add(dot);
        }
        return indicator;
    }

    private void addMessage(String text, boolean isUser) {
        Label message = new Label(text);
        message.setWrapText(true);
        message.setFont(Font.font("Arial", 14));
        message.setPadding(new Insets(10));
        message.setMaxWidth(400);
        message.setStyle(isUser ?
                "-fx-background-color: #2196F3; -fx-text-fill: white; -fx-background-radius: 15px;" :
                "-fx-background-color: #FFFFFF; -fx-text-fill: #000000; -fx-background-radius: 15px;");
        message.setEffect(new DropShadow(5, Color.GRAY));
        HBox messageBox = new HBox();
        messageBox.setPadding(new Insets(5));
        messageBox.setAlignment(isUser ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        messageBox.getChildren().add(message);

        FadeTransition fade = new FadeTransition(Duration.millis(300), messageBox);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();

        chatBox.getChildren().add(messageBox);
        chatScrollPane.setVvalue(1.0);
    }

    private void addApartmentTableMessage(List<Apartment> apartments) {
        if (apartments.isEmpty()) return;

        TableView<Apartment> table = new TableView<>();
        table.setPrefWidth(380);
        table.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #2196F3; -fx-border-width: 1px; -fx-padding: 5px;");

        TableColumn<Apartment, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<Apartment, String> locationCol = new TableColumn<>("Location");
        locationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        locationCol.setPrefWidth(120);

        TableColumn<Apartment, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(80);
        priceCol.setCellFactory(column -> new TableCell<Apartment, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(String.format("%.2f", item));
            }
        });

        TableColumn<Apartment, Integer> capacityCol = new TableColumn<>("Capacity");
        capacityCol.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        capacityCol.setPrefWidth(80);

        TableColumn<Apartment, String> genderCol = new TableColumn<>("Gender");
        genderCol.setCellValueFactory(new PropertyValueFactory<>("gender"));
        genderCol.setPrefWidth(80);

        table.getColumns().addAll(idCol, locationCol, priceCol, capacityCol, genderCol);
        table.setItems(FXCollections.observableArrayList(apartments));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.setRowFactory(tv -> new TableRow<Apartment>() {
            @Override
            protected void updateItem(Apartment item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setStyle("");
                else setStyle(getIndex() % 2 == 0 ? "-fx-background-color: #F5F5F5;" : "-fx-background-color: #FFFFFF;");
            }
        });

        addMessage("Ja3far: I suggest for you these cool apartments! Check them out:", false);
        HBox messageBox = new HBox();
        messageBox.setPadding(new Insets(5));
        messageBox.setAlignment(Pos.CENTER_LEFT);
        messageBox.getChildren().add(table);

        FadeTransition fade = new FadeTransition(Duration.millis(300), messageBox);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();

        chatBox.getChildren().add(messageBox);
        chatScrollPane.setVvalue(1.0);
    }

    private void addOfferTableMessage(List<Offer> offers) {
        if (offers.isEmpty()) return;

        TableView<Offer> table = new TableView<>();
        table.setPrefWidth(380);
        table.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #2196F3; -fx-border-width: 1px; -fx-padding: 5px;");

        TableColumn<Offer, Integer> idCol = new TableColumn<>("Offer ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("offerId"));
        idCol.setPrefWidth(80);

        TableColumn<Offer, String> shopNameCol = new TableColumn<>("Shop Name");
        shopNameCol.setCellValueFactory(new PropertyValueFactory<>("shopName"));
        shopNameCol.setPrefWidth(120);

        TableColumn<Offer, Double> discountCol = new TableColumn<>("Discount %");
        discountCol.setCellValueFactory(new PropertyValueFactory<>("discount"));
        discountCol.setPrefWidth(80);

        TableColumn<Offer, String> startDateCol = new TableColumn<>("Start Date");
        startDateCol.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        startDateCol.setPrefWidth(100);

        table.getColumns().addAll(idCol, shopNameCol, discountCol, startDateCol);
        table.setItems(FXCollections.observableArrayList(offers));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.setRowFactory(tv -> new TableRow<Offer>() {
            @Override
            protected void updateItem(Offer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setStyle("");
                else setStyle(getIndex() % 2 == 0 ? "-fx-background-color: #F5F5F5;" : "-fx-background-color: #FFFFFF;");
            }
        });

        addMessage("Ja3far: I suggest for you these awesome offers! Take a look:", false);
        HBox messageBox = new HBox();
        messageBox.setPadding(new Insets(5));
        messageBox.setAlignment(Pos.CENTER_LEFT);
        messageBox.getChildren().add(table);

        FadeTransition fade = new FadeTransition(Duration.millis(300), messageBox);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();

        chatBox.getChildren().add(messageBox);
        chatScrollPane.setVvalue(1.0);
    }

    private void initializeDatabase() {
        try {
            String url = "jdbc:sqlserver://localhost:1433;databaseName=AlgoRent_oop;integratedSecurity=true;encrypt=true;trustServerCertificate=true";
            connection = DriverManager.getConnection(url);
        } catch (SQLException e) {
            addMessage("Ja3far: Oops, a database error happened: " + e.getMessage(), false);
        }
    }

    private void handleUserInput() {
        String input = inputField.getText().trim();
        if (input.isEmpty()) return;

        addMessage("You: " + input, true);
        inputField.clear();

        typingIndicator.setVisible(true);
        PauseTransition pause = new PauseTransition(Duration.millis(1000));
        pause.setOnFinished(e -> {
            typingIndicator.setVisible(false);
            processInput(input);
        });
        pause.play();
    }

    private void processInput(String input) {
        String lowerInput = input.toLowerCase();
        List<Apartment> apartmentResults = new ArrayList<>();
        List<Offer> offerResults = new ArrayList<>();
        String city = null;
        String gender = null;

        // Map for typo tolerance in city names
        Map<String, String> cityMap = new HashMap<>();
        cityMap.put("cairo", "cairo"); cityMap.put("cair", "cairo"); cityMap.put("kairo", "cairo");
        cityMap.put("alexandria", "alexandria"); cityMap.put("alex", "alexandria"); cityMap.put("alx", "alexandria");
        cityMap.put("giza", "giza"); cityMap.put("giz", "giza");
        cityMap.put("aswan", "aswan"); cityMap.put("asw", "aswan"); cityMap.put("aswak", "aswan"); cityMap.put("aswa", "aswan");
        cityMap.put("luxor", "luxor"); cityMap.put("lux", "luxor");
        cityMap.put("mansoura", "mansoura"); cityMap.put("mans", "mansoura");
        cityMap.put("qena", "qena"); cityMap.put("qen", "qena");

        // Detect city and gender with typo tolerance
        String[] keywords = lowerInput.split("\\s+");
        for (String keyword : keywords) {
            for (Map.Entry<String, String> entry : cityMap.entrySet()) {
                if (keyword.contains(entry.getKey())) {
                    city = entry.getValue();
                    break;
                }
            }
            if (keyword.matches("male|males|female|females") || keyword.contains("mal") || keyword.contains("femal")) {
                if (keyword.contains("femal")) gender = "female";
                else if (keyword.contains("mal")) gender = "male";
                else gender = keyword.equals("females") ? "female" : keyword.equals("males") ? "male" : keyword;
            }
        }

        try {
            if (connection == null) {
                addMessage("Ja3far: Database connection is not available. Please try again later.", false);
                return;
            }

            // Handle greetings
            if (lowerInput.contains("hi") || lowerInput.contains("hello")) {
                addMessage("Ja3far: Hello! I'm here to help you with AlgoRent. What would you like to know or do?", false);
            }
            // Handle self-introduction
            else if (lowerInput.contains("who are you")) {
                addMessage("Ja3far: I'm Ja3far, your assistant for AlgoRent. I can help you find apartments, shops, fixers, offers, or tell you about the system. How can I assist you today?", false);
            }
            // Handle system/AlgoRent information
            else if (lowerInput.contains("system") || lowerInput.contains("algorent") || lowerInput.contains("what does")) {
                addMessage("Ja3far: I suggest you check out AlgoRent! It's a cool platform for renting apartments, managing bookings, and connecting with shops and fixers like plumbers or electricians. You can explore apartments, bookings, offers, file complaints, or find fixers in your area!", false);
            }
            // Handle best offer in specific city
            else if ((lowerInput.contains("best offer") || lowerInput.contains("best offers")) && city != null) {
                String query = "SELECT TOP 1 o.offerID, o.Discount_percentage, s.shopName, o.start_date, s.gov " +
                        "FROM Offer o JOIN Shop s ON o.shopID = s.shopID " +
                        "WHERE s.gov LIKE ? AND o.end_date >= GETDATE() ORDER BY o.Discount_percentage DESC";
                PreparedStatement stmt = connection.prepareStatement(query);
                stmt.setString(1, "%" + city + "%");
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    offerResults.add(new Offer(rs.getInt("offerID"), rs.getDouble("Discount_percentage"), rs.getString("shopName"),
                            rs.getString("start_date"), rs.getString("gov")));
                }
                rs.close();
                stmt.close();
                displayOfferResults(offerResults, city);
            }

            else if (lowerInput.contains("best offer") || lowerInput.contains("best offers")) {
                String query = "SELECT TOP 1 o.offerID, o.Discount_percentage, s.shopName, o.start_date, s.gov " +
                        "FROM Offer o JOIN Shop s ON o.shopID = s.shopID " +
                        "WHERE o.end_date >= GETDATE() ORDER BY o.Discount_percentage DESC";
                PreparedStatement stmt = connection.prepareStatement(query);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    offerResults.add(new Offer(rs.getInt("offerID"), rs.getDouble("Discount_percentage"), rs.getString("shopName"),
                            rs.getString("start_date"), rs.getString("gov")));
                }
                rs.close();
                stmt.close();
                displayOfferResults(offerResults, null);
            }

            // Handle best apartments in specific cities
            else if (lowerInput.contains("give me best apartments") && city != null) {
                String query = "SELECT TOP 3 * FROM Apartment WHERE availability = 1 AND gov LIKE ? ";
                if (gender != null) query += "AND gender LIKE ? ";
                query += "ORDER BY price DESC";
                PreparedStatement stmt = connection.prepareStatement(query);
                stmt.setString(1, "%" + city + "%");
                if (gender != null) stmt.setString(2, "%" + gender + "%");
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    apartmentResults.add(new Apartment(rs.getInt("apartment_id"), rs.getString("gov"), rs.getDouble("price"),
                            rs.getInt("capacity"), rs.getString("gender")));
                }
                rs.close();
                stmt.close();
                displayApartmentResults(apartmentResults, city);
            }
            // Handle best offer in specific cities (legacy multi-city support)
            else if (lowerInput.contains("give me best offer") && city != null) {
                String query = "SELECT TOP 1 o.offerID, o.Discount_percentage, s.shopName, o.start_date, s.gov " +
                        "FROM Offer o JOIN Shop s ON o.shopID = s.shopID " +
                        "WHERE s.gov LIKE ? AND o.end_date >= GETDATE() ORDER BY o.Discount_percentage DESC";
                PreparedStatement stmt = connection.prepareStatement(query);
                stmt.setString(1, "%" + city + "%");
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    offerResults.add(new Offer(rs.getInt("offerID"), rs.getDouble("Discount_percentage"), rs.getString("shopName"),
                            rs.getString("start_date"), rs.getString("gov")));
                }
                rs.close();
                stmt.close();
                displayOfferResults(offerResults, city);
            }
            // Handle mixed apartments and offers in specific cities
            else if (lowerInput.contains("give me best apartments and offers") && city != null) {
                String aptQuery = "SELECT TOP 3 * FROM Apartment WHERE availability = 1 AND gov LIKE ? ";
                if (gender != null) aptQuery += "AND gender LIKE ? ";
                aptQuery += "ORDER BY price DESC";
                PreparedStatement aptStmt = connection.prepareStatement(aptQuery);
                aptStmt.setString(1, "%" + city + "%");
                if (gender != null) aptStmt.setString(2, "%" + gender + "%");
                ResultSet aptRs = aptStmt.executeQuery();
                while (aptRs.next()) {
                    apartmentResults.add(new Apartment(aptRs.getInt("apartment_id"), aptRs.getString("gov"), aptRs.getDouble("price"),
                            aptRs.getInt("capacity"), aptRs.getString("gender")));
                }
                aptRs.close();
                aptStmt.close();

                String offerQuery = "SELECT TOP 1 o.offerID, o.Discount_percentage, s.shopName, o.start_date, s.gov " +
                        "FROM Offer o JOIN Shop s ON o.shopID = s.shopID " +
                        "WHERE s.gov LIKE ? AND o.end_date >= GETDATE() ORDER BY o.Discount_percentage DESC";
                PreparedStatement offerStmt = connection.prepareStatement(offerQuery);
                offerStmt.setString(1, "%" + city + "%");
                ResultSet offerRs = offerStmt.executeQuery();
                if (offerRs.next()) {
                    offerResults.add(new Offer(offerRs.getInt("offerID"), offerRs.getDouble("Discount_percentage"), offerRs.getString("shopName"),
                            offerRs.getString("start_date"), offerRs.getString("gov")));
                }
                offerRs.close();
                offerStmt.close();

                if (!apartmentResults.isEmpty()) displayApartmentResults(apartmentResults, city);
                if (!offerResults.isEmpty()) displayOfferResults(offerResults, city);
                if (apartmentResults.isEmpty() && offerResults.isEmpty()) {
                    addMessage("Ja3far: Sorry, there are no apartments or offers available in " + city + "!", false);
                }
            }
            // Handle best apartments in all cities
            else if (lowerInput.contains("give me best apartments in all cities")) {
                String query = "SELECT TOP 3 * FROM Apartment WHERE availability = 1 ORDER BY price DESC";
                PreparedStatement stmt = connection.prepareStatement(query);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    apartmentResults.add(new Apartment(rs.getInt("apartment_id"), rs.getString("gov"), rs.getDouble("price"),
                            rs.getInt("capacity"), rs.getString("gender")));
                }
                rs.close();
                stmt.close();
                displayApartmentResults(apartmentResults, "all cities");
            }
            // Handle legacy queries (most expensive, cheapest, etc.)
            else if ((lowerInput.contains("most expensive") || lowerInput.contains("best")) && lowerInput.contains("apartment")) {
                String query = "SELECT TOP 1 * FROM Apartment WHERE availability = 1";
                if (city != null) query += " AND gov LIKE ?";
                if (gender != null) query += " AND gender LIKE ?";
                query += " ORDER BY price DESC";
                PreparedStatement stmt = connection.prepareStatement(query);
                int paramIndex = 1;
                if (city != null) stmt.setString(paramIndex++, "%" + city + "%");
                if (gender != null) stmt.setString(paramIndex, "%" + gender + "%");
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    apartmentResults.add(new Apartment(rs.getInt("apartment_id"), rs.getString("gov"), rs.getDouble("price"),
                            rs.getInt("capacity"), rs.getString("gender")));
                }
                rs.close();
                stmt.close();
                displayApartmentResults(apartmentResults, city);
            }
            else if (lowerInput.contains("cheapest") && lowerInput.contains("apartment")) {
                String query = "SELECT TOP 1 * FROM Apartment WHERE availability = 1";
                boolean hasFilters = false;
                if (city != null) {
                    query += " AND gov LIKE ?";
                    hasFilters = true;
                }
                if (gender != null) {
                    query += " AND gender LIKE ?";
                    hasFilters = true;
                }
                if (hasFilters) query += " ORDER BY price ASC";
                PreparedStatement stmt = connection.prepareStatement(query);
                int paramIndex = 1;
                if (city != null) stmt.setString(paramIndex++, "%" + city + "%");
                if (gender != null) stmt.setString(paramIndex, "%" + gender + "%");
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    apartmentResults.add(new Apartment(rs.getInt("apartment_id"), rs.getString("gov"), rs.getDouble("price"),
                            rs.getInt("capacity"), rs.getString("gender")));
                }
                rs.close();
                stmt.close();
                displayApartmentResults(apartmentResults, city);
            }
            else if (lowerInput.contains("highest capacity") && lowerInput.contains("apartment")) {
                String query = "SELECT TOP 1 * FROM Apartment WHERE availability = 1";
                if (city != null) query += " AND gov LIKE ?";
                if (gender != null) query += " AND gender LIKE ?";
                query += " ORDER BY capacity DESC";
                PreparedStatement stmt = connection.prepareStatement(query);
                int paramIndex = 1;
                if (city != null) stmt.setString(paramIndex++, "%" + city + "%");
                if (gender != null) stmt.setString(paramIndex, "%" + gender + "%");
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    apartmentResults.add(new Apartment(rs.getInt("apartment_id"), rs.getString("gov"), rs.getDouble("price"),
                            rs.getInt("capacity"), rs.getString("gender")));
                }
                rs.close();
                stmt.close();
                displayApartmentResults(apartmentResults, city);
            }
            else if (lowerInput.contains("lowest capacity") && lowerInput.contains("apartment")) {
                String query = "SELECT TOP 1 * FROM Apartment WHERE availability = 1";
                if (city != null) query += " AND gov LIKE ?";
                if (gender != null) query += " AND gender LIKE ?";
                query += " ORDER BY capacity ASC";
                PreparedStatement stmt = connection.prepareStatement(query);
                int paramIndex = 1;
                if (city != null) stmt.setString(paramIndex++, "%" + city + "%");
                if (gender != null) stmt.setString(paramIndex, "%" + gender + "%");
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    apartmentResults.add(new Apartment(rs.getInt("apartment_id"), rs.getString("gov"), rs.getDouble("price"),
                            rs.getInt("capacity"), rs.getString("gender")));
                }
                rs.close();
                stmt.close();
                displayApartmentResults(apartmentResults, city);
            }
            else if (lowerInput.contains("apartment") || lowerInput.contains("apartments") ||
                    lowerInput.contains("apartmnt") || lowerInput.contains("appart") ||
                    (lowerInput.contains("rent") && !lowerInput.contains("algorent"))) {
                String query = "SELECT * FROM Apartment WHERE availability = 1";
                if (city != null) query += " AND gov LIKE ?";
                if (gender != null) query += " AND gender LIKE ?";
                PreparedStatement stmt = connection.prepareStatement(query);
                int paramIndex = 1;
                if (city != null) stmt.setString(paramIndex++, "%" + city + "%");
                if (gender != null) stmt.setString(paramIndex, "%" + gender + "%");
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    apartmentResults.add(new Apartment(rs.getInt("apartment_id"), rs.getString("gov"), rs.getDouble("price"),
                            rs.getInt("capacity"), rs.getString("gender")));
                }
                rs.close();
                stmt.close();
                displayApartmentResults(apartmentResults, city);
            }
            else if (lowerInput.contains("shop") && lowerInput.contains("most offers")) {
                String query = "SELECT TOP 1 s.shopName, COUNT(o.offerID) as offer_count " +
                        "FROM Shop s LEFT JOIN Offer o ON s.shopID = o.shopID " +
                        "WHERE o.end_date >= GETDATE() OR o.end_date IS NULL " +
                        "GROUP BY s.shopName ORDER BY offer_count DESC";
                Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(query);
                if (rs.next()) {
                    addMessage("Ja3far: I suggest for you a shop... " + rs.getString("shopName") + " with an offer count of " + rs.getInt("offer_count") + "!", false);
                }
                rs.close();
                stmt.close();
            }
            else if (lowerInput.contains("latest offer") || lowerInput.contains("latest offers")) {
                String query = "SELECT TOP 1 o.offerID, o.Discount_percentage, s.shopName, o.start_date, s.gov " +
                        "FROM Offer o JOIN Shop s ON o.shopID = s.shopID " +
                        "WHERE o.end_date >= GETDATE() ORDER BY o.start_date DESC";
                PreparedStatement stmt = connection.prepareStatement(query);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    offerResults.add(new Offer(rs.getInt("offerID"), rs.getDouble("Discount_percentage"), rs.getString("shopName"),
                            rs.getString("start_date"), rs.getString("gov")));
                }
                rs.close();
                stmt.close();
                displayOfferResults(offerResults, null);
            }
            else {
                addMessage("Ja3far: Hmm, not sure what you mean! Try asking about apartments, shops, fixers, offers, or tell me about AlgoRent!", false);
            }
        } catch (SQLException e) {
            addMessage("Ja3far: Oops, a database error happened: " + e.getMessage(), false);
        }
    }

    private void displayApartmentResults(List<Apartment> results, String city) {
        if (results.isEmpty()) {
            addMessage("Ja3far: Sorry, there is no apartment available in " + (city != null && !city.equals("all cities") ? city : "that area") + "!", false);
            return;
        }
        addMessage("Ja3far: Here are some cool suggestions for you!", false);
        if (results.size() == 1) {
            Apartment apt = results.get(0);
            addMessage("Ja3far: I suggest for you an apartment... in " + apt.getLocation() + " with a price of " + String.format("%.2f", apt.getPrice()) +
                    ", a capacity of " + apt.getCapacity() + ", and for " + apt.getGender() + "!", false);
        } else {
            addApartmentTableMessage(results);
        }
    }

    private void displayOfferResults(List<Offer> results, String city) {
        if (results.isEmpty()) {
            addMessage("Ja3far: Sorry, there is no offer available in " + (city != null && !city.equals("all cities") ? city : "that area") + "!", false);
            return;
        }
        addMessage("Ja3far: Here are some awesome suggestions for you!", false);
        if (results.size() == 1) {
            Offer offer = results.get(0);
            addMessage("Ja3far: I suggest for you an offer... from " + offer.getShopName() + " in " + offer.getCity() +
                    " with a discount of " + String.format("%.2f", offer.getDiscount()) + "% starting on " + offer.getStartDate() + "!", false);
        } else {
            addOfferTableMessage(results);
        }
    }

    @Override
    public void stop() {
        try {
            if (connection != null) connection.close();
        } catch (SQLException e) {
            addMessage("Ja3far: Error closing database connection: " + e.getMessage(), false);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}