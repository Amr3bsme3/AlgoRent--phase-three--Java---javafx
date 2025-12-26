package com.example.javafxproj.controller;

import com.example.javafxproj.model.*;
import com.example.javafxproj.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.net.URL;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

/**
 * Controller for the Gift Card Generator view.
 * Handles generating gift cards based on user recommendations and displaying existing gift cards.
 */
public class GiftCardController implements Initializable {

    @FXML
    private ComboBox<User> userComboBox;
    
    @FXML
    private Label userRecommendationsLabel;
    
    @FXML
    private TableView<Recommendation> recommendationTable;
    
    @FXML
    private TableColumn<Recommendation, String> recShopColumn;
    
    @FXML
    private ComboBox<Shop> shopComboBox;
    
    @FXML
    private DatePicker startDatePicker;
    
    @FXML
    private DatePicker endDatePicker;
    
    @FXML
    private TextField balanceField;
    
    @FXML
    private Button clearButton;
    
    @FXML
    private Button generateButton;
    
    @FXML
    private ComboBox<String> filterComboBox;
    
    @FXML
    private TableView<GiftCard> giftCardTable;
    
    @FXML
    private TableColumn<GiftCard, Integer> idColumn;
    
    @FXML
    private TableColumn<GiftCard, String> userColumn;
    
    @FXML
    private TableColumn<GiftCard, String> shopColumn;
    
    @FXML
    private TableColumn<GiftCard, Integer> balanceColumn;
    
    @FXML
    private TableColumn<GiftCard, String> validFromColumn;
    
    @FXML
    private TableColumn<GiftCard, String> validToColumn;
    
    @FXML
    private TableColumn<GiftCard, String> statusColumn;
    
    private UserRepository userRepository;
    private ShopRepository shopRepository;
    private RecommendationRepository recommendationRepository;
    private GiftCardRepository giftCardRepository;
    private DateTimeFormatter dateFormatter;
    private NumberFormat currencyFormatter;
    
    private ObservableList<User> users;
    private ObservableList<Shop> shops;
    private ObservableList<Recommendation> recommendations;
    private ObservableList<GiftCard> giftCards;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        userRepository = new UserRepository();
        shopRepository = new ShopRepository();
        recommendationRepository = new RecommendationRepository();
        giftCardRepository = new GiftCardRepository();
        
        dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US);
        
        users = FXCollections.observableArrayList();
        shops = FXCollections.observableArrayList();
        recommendations = FXCollections.observableArrayList();
        giftCards = FXCollections.observableArrayList();
        
        // Configure combo boxes
        setupComboBoxes();
        
        // Configure recommendation table
        setupRecommendationTable();
        
        // Configure gift card table
        setupGiftCardTable();
        
        // Load data
        loadUsers();
        loadGiftCards();
        
        // Configure date pickers
        setupDatePickers();
        
        // Set default state
        generateButton.setDisable(true);
        
        // Set up filter options
        filterComboBox.setItems(FXCollections.observableArrayList("All", "Active", "Used"));
        filterComboBox.setValue("All");
        filterComboBox.setOnAction(e -> applyGiftCardFilter(filterComboBox.getValue()));
    }
    
    /**
     * Set up the ComboBoxes
     */
    private void setupComboBoxes() {
        // Configure user combo box
        userComboBox.setConverter(new StringConverter<User>() {
            @Override
            public String toString(User user) {
                return user == null ? "" : user.getName() + " (ID: " + user.getUserId() + ")";
            }
            
            @Override
            public User fromString(String string) {
                return null;
            }
        });
        
        userComboBox.valueProperty().addListener((obs, _, newVal) -> {
            if (newVal != null) {
                loadUserRecommendations(newVal.getUserId());
                validateForm();
            } else {
                recommendations.clear();
                shopComboBox.getItems().clear();
                userRecommendationsLabel.setText("No user selected");
            }
        });
        
        // Configure shop combo box
        shopComboBox.setConverter(new StringConverter<Shop>() {
            @Override
            public String toString(Shop shop) {
                return shop == null ? "" : shop.getShopName() + " (" + shop.getMakan() + ", " + shop.getGov() + ")";
            }
            
            @Override
            public Shop fromString(String string) {
                return null;
            }
        });
        
        shopComboBox.valueProperty().addListener((obs, _, newVal) -> validateForm());
        
        // Configure filter combo box
        filterComboBox.getItems().addAll("All", "Active Only", "Expired", "Used");
        filterComboBox.setValue("All");
    }
    
    /**
     * Set up the recommendation table
     */
    private void setupRecommendationTable() {
        recShopColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getShopName()));
        recommendationTable.setItems(recommendations);
        
        // When a recommendation is selected, populate the shop combo box
        recommendationTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    Shop selectedShop = null;
                    for (Shop shop : shops) {
                        if (shop.getShopId() == newVal.getShopId()) {
                            selectedShop = shop;
                            break;
                        }
                    }
                    if (selectedShop != null) {
                        shopComboBox.setValue(selectedShop);
                    }
                }
            }
        );
    }
    
    /**
     * Set up the gift card table
     */
    private void setupGiftCardTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("giftCardId"));
        userColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getUserName()));
        shopColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getShopName()));
        balanceColumn.setCellValueFactory(new PropertyValueFactory<>("balance"));
        
        validFromColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getStartDate().format(dateFormatter)));
        
        validToColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getEndDate().format(dateFormatter)));
        
        statusColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus()));
        
        // Add custom styling for status column
        statusColumn.setCellFactory(column -> new TableCell<GiftCard, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : item);
                
                if (item == null || empty) {
                    setStyle("");
                } else {
                    switch (item) {
                        case "Valid":
                            setStyle("-fx-text-fill: green;");
                            break;
                        case "Used":
                            setStyle("-fx-text-fill: blue;");
                            break;
                        case "Expired":
                            setStyle("-fx-text-fill: red;");
                            break;
                        case "Not Active Yet":
                            setStyle("-fx-text-fill: gray;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });
        
        giftCardTable.setItems(giftCards);
    }
    
    /**
     * Set up date pickers with default values
     */
    private void setupDatePickers() {
        startDatePicker.setValue(LocalDate.now());
        endDatePicker.setValue(LocalDate.now().plusMonths(6));
        
        startDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> validateForm());
        endDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> validateForm());
    }
    
    /**
     * Load users into the user combo box
     */
    private void loadUsers() {
        try {
            users.clear();
            // Only load users with usertype = "Studend"
            users.addAll(userRepository.findByUserType("Studend"));
            userComboBox.setItems(users);
        } catch (Exception e) {
            System.err.println("Error loading users: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", 
                    "Could not load users", 
                    "An error occurred while loading users from the database.");
        }
    }
    
    /**
     * Load recommendations for a specific user
     */
    private void loadUserRecommendations(int userId) {
        try {
            recommendations.clear();
            List<Recommendation> userRecommendations = recommendationRepository.findByUserId(userId);
            recommendations.addAll(userRecommendations);
            
            // Load all shops for the combo box
            shops.clear();
            shops.addAll(shopRepository.findAll());
            shopComboBox.setItems(shops);
            
            // Update recommendation label
            userRecommendationsLabel.setText("Recommendations for " + findUserById(userId).getName());
            
            // If there are no recommendations, show a message
            if (userRecommendations.isEmpty()) {
                userRecommendationsLabel.setText("No recommendations found for this user");
            }
        } catch (Exception e) {
            System.err.println("Error loading recommendations: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", 
                    "Could not load recommendations", 
                    "An error occurred while loading user recommendations.");
        }
    }
    
    /**
     * Load all gift cards and send notifications for expired cards
     */
    private void loadGiftCards() {
        try {
            giftCards.clear();
            giftCards.addAll(giftCardRepository.findAll());
            
            // Check for cards that have just expired and notify users
            notifyNewlyExpiredCards();
            
            // Check for cards that are about to expire in a week
            checkAndNotifyExpiringCards();
            
            applyGiftCardFilter(filterComboBox.getValue());
        } catch (Exception e) {
            System.err.println("Error loading gift cards: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", 
                    "Could not load gift cards", 
                    "An error occurred while loading gift cards from the database.");
        }
    }
    
    /**
     * Find a user by ID
     */
    private User findUserById(int userId) {
        for (User user : users) {
            if (user.getUserId() == userId) {
                return user;
            }
        }
        return null;
    }
    
    /**
     * Validate the form and enable/disable the generate button
     */
    private void validateForm() {
        boolean valid = userComboBox.getValue() != null &&
                        shopComboBox.getValue() != null &&
                        startDatePicker.getValue() != null &&
                        endDatePicker.getValue() != null &&
                        isValidBalance();
        
        generateButton.setDisable(!valid);
    }
    
    /**
     * Check if the balance field contains a valid integer
     */
    private boolean isValidBalance() {
        try {
            if (balanceField.getText() == null || balanceField.getText().trim().isEmpty()) {
                return false;
            }
            int balance = Integer.parseInt(balanceField.getText().trim());
            return balance > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Handle clear button click
     */
    @FXML
    private void handleClear() {
        userComboBox.setValue(null);
        shopComboBox.setValue(null);
        startDatePicker.setValue(LocalDate.now());
        endDatePicker.setValue(LocalDate.now().plusMonths(6));
        balanceField.clear();
        recommendations.clear();
        userRecommendationsLabel.setText("User Recommendations");
    }
    
    /**
     * Handle generate button click
     */
    @FXML
    private void handleGenerate() {
        if (!validateData()) {
            return;
        }
        
        try {
            User selectedUser = userComboBox.getValue();
            Shop selectedShop = shopComboBox.getValue();
            
            // Check if user already has an active gift card for this shop
            if (giftCardRepository.hasActiveGiftCard(selectedUser.getUserId(), selectedShop.getShopId())) {
                showAlert(Alert.AlertType.WARNING, "Warning", 
                        "Duplicate Gift Card", 
                        "This user already has an active gift card for this shop. Please wait until the existing card is used or expired.");
                return;
            }
            
            // Ensure a recommendation exists for this user and shop
            Recommendation existingRecommendation = recommendationRepository.findByUserAndShop(
                selectedUser.getUserId(), selectedShop.getShopId());
            
            if (existingRecommendation == null) {
                // Create a new recommendation if one doesn't exist
                recommendationRepository.create(selectedUser.getUserId(), selectedShop.getShopId());
            }
            
            // Create gift card object
            GiftCard giftCard = new GiftCard();
            giftCard.setUserId(selectedUser.getUserId());
            giftCard.setShopId(selectedShop.getShopId());
            giftCard.setStartDate(startDatePicker.getValue());
            giftCard.setEndDate(endDatePicker.getValue());
            giftCard.setBalance(Integer.parseInt(balanceField.getText().trim()));
            giftCard.setUsed(false);
            
            // Save to database
            GiftCard createdGiftCard = giftCardRepository.create(giftCard);
            
            if (createdGiftCard != null) {
                // Create notification for user
                NotificationUserRepository notificationUserRepo = new NotificationUserRepository();
                Notification notification = new Notification();
                notification.setAdminId(SessionManager.getCurrentAdminId());
                notification.setUserId(selectedUser.getUserId());
                notification.setPriority(1);
                notification.setMessage("You have received a gift card for " + selectedShop.getShopName() + 
                                      " with balance " + currencyFormatter.format(giftCard.getBalance()) +
                                      ". Valid until: " + giftCard.getEndDate().format(dateFormatter));
                notification.setCreatedAt(LocalDateTime.now());
                
                notificationUserRepo.create(notification);
                
                // Also create system notification
                NotificationRepository notificationRepo = new NotificationRepository();
                Notification sysNotification = new Notification();
                sysNotification.setAdminId(SessionManager.getCurrentAdminId());
                sysNotification.setUserType("Studend");
                sysNotification.setPriority(1);
                sysNotification.setMessage("Student " + selectedUser.getName() + 
                                         " received a gift card for " + selectedShop.getShopName() + 
                                         " with balance " + currencyFormatter.format(giftCard.getBalance()));
                sysNotification.setCreatedAt(LocalDateTime.now());
                
                notificationRepo.create(sysNotification);
                
                // Show success message
                showAlert(Alert.AlertType.INFORMATION, "Success", 
                        "Gift Card Generated", 
                        "Gift card has been successfully generated and notification sent to user.");
                
                // Reload gift cards
                loadGiftCards();
                
                // Reload recommendations to reflect the new entry
                loadUserRecommendations(selectedUser.getUserId());
                
                // Clear form
                handleClear();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", 
                        "Failed to generate gift card", 
                        "An error occurred while generating the gift card.");
            }
        } catch (Exception e) {
            System.err.println("Error generating gift card: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", 
                    "Failed to generate gift card", 
                    "An error occurred while generating the gift card: " + e.getMessage());
        }
    }
    
    /**
     * Validate the data entered in the form
     */
    private boolean validateData() {
        // Check if all required fields are filled
        if (userComboBox.getValue() == null || 
            shopComboBox.getValue() == null || 
            startDatePicker.getValue() == null || 
            endDatePicker.getValue() == null || 
            balanceField.getText() == null || 
            balanceField.getText().trim().isEmpty()) {
            
            showAlert(Alert.AlertType.WARNING, "Validation Error", 
                    "Missing Fields", 
                    "Please fill in all required fields.");
            return false;
        }
        
        // Validate balance
        try {
            int balance = Integer.parseInt(balanceField.getText().trim());
            if (balance <= 0) {
                showAlert(Alert.AlertType.WARNING, "Validation Error", 
                        "Invalid Balance", 
                        "Balance must be a positive number.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", 
                    "Invalid Balance", 
                    "Balance must be a valid number.");
            return false;
        }
        
        // Validate dates
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();
        
        if (startDate.isAfter(endDate)) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", 
                    "Invalid Date Range", 
                    "Start date cannot be after end date.");
            return false;
        }
        
        // Check if end date is too close to start date (at least one day apart)
        if (startDate.plusDays(1).isAfter(endDate)) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", 
                    "Invalid Date Range", 
                    "Gift card must be valid for at least one day.");
            return false;
        }
        
        return true;
    }
    
    /**
     * Handle filter button click, finalize booking(later),add user from excel sheet the password is encrypted (amr),filer ,active ,used
     */
    @FXML
    private void handleFilter() {
        applyGiftCardFilter(filterComboBox.getValue());
    }
    
    /**
     * Apply filter to gift cards
     */
    private void applyGiftCardFilter(String filter) {
        if (filter == null || filter.equals("All")) {
            giftCardTable.setItems(giftCards);
            return;
        }
        
        List<GiftCard> filteredCards;
        
        switch (filter) {
            case "Active Only":
                filteredCards = giftCards.stream()
                    .filter(card -> !card.isUsed())
                    .collect(Collectors.toList());
                break;
            case "Expired":
                filteredCards = giftCards.stream()
                    .filter(GiftCard::isExpired)
                    .collect(Collectors.toList());
                break;
            case "Used":
                filteredCards = giftCards.stream()
                    .filter(GiftCard::isUsed)
                    .collect(Collectors.toList());
                break;
            default:
                filteredCards = giftCards;
        }
        
        giftCardTable.setItems(FXCollections.observableArrayList(filteredCards));
    }
    
    /**
     * Handle reset button click
     */
    @FXML
    private void handleReset() {
        filterComboBox.setValue("All");
        loadGiftCards();
    }
    
    /**
     * Show an alert dialog
     */
    private void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    /**
     * Check for expiring gift cards and notify users
     */
    private void checkAndNotifyExpiringCards() {
        LocalDate today = LocalDate.now();
        LocalDate oneWeekFromNow = today.plusDays(7);
        
        List<GiftCard> expiringCards = giftCards.stream()
            .filter(card -> !card.isUsed() && 
                   card.getEndDate().isAfter(today) && 
                   card.getEndDate().isBefore(oneWeekFromNow) || 
                   card.getEndDate().isEqual(oneWeekFromNow))
            .collect(Collectors.toList());
        
        if (!expiringCards.isEmpty()) {
            NotificationUserRepository notificationRepo = new NotificationUserRepository();
            
            for (GiftCard card : expiringCards) {
                Notification notification = new Notification();
                notification.setAdminId(SessionManager.getCurrentAdminId());
                notification.setUserId(card.getUserId());
                notification.setPriority(2);
                notification.setMessage("Your gift card for " + card.getShopName() + 
                                      " with balance " + card.getBalance() + 
                                      " is expiring on " + card.getEndDate().format(dateFormatter) + 
                                      ". Use it before it expires!");
                notification.setCreatedAt(LocalDateTime.now());
                
                notificationRepo.create(notification);
            }
        }
    }
    
    /**
     * Notify users about newly expired gift cards
     */
    private void notifyNewlyExpiredCards() {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        
        List<GiftCard> newlyExpiredCards = giftCards.stream()
            .filter(card -> !card.isUsed() && card.getBalance() > 0 &&
                   card.getEndDate().isEqual(yesterday))
            .collect(Collectors.toList());
        
        if (!newlyExpiredCards.isEmpty()) {
            NotificationUserRepository notificationRepo = new NotificationUserRepository();
            
            for (GiftCard card : newlyExpiredCards) {
                // Update the card status in the database
                giftCardRepository.updateUsageStatus(card.getGiftCardId(), true);
                
                // Send notification to user
                Notification notification = new Notification();
                notification.setAdminId(SessionManager.getCurrentAdminId());
                notification.setUserId(card.getUserId());
                notification.setPriority(1);
                notification.setMessage("Your gift card for " + card.getShopName() + 
                                       " with remaining balance " + card.getBalance() + 
                                       " has expired on " + card.getEndDate().format(dateFormatter) + 
                                       ". The card is no longer valid.");
                notification.setCreatedAt(LocalDateTime.now());
                
                notificationRepo.create(notification);
            }
        }
    }
} 