package com.example.javafxproj.controller;

import com.example.javafxproj.model.*;
import com.example.javafxproj.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.util.Callback;
import javafx.util.StringConverter;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.time.LocalDate;
import java.util.function.Consumer;

/**
 * Controller for the Notification Management view.
 * Handles creating, viewing, and managing system notifications.
 */
public class NotificationsController implements Initializable {

    @FXML
    private ComboBox<String> userTypeComboBox;
    
    @FXML
    private ComboBox<String> priorityComboBox;
    
    @FXML
    private TextArea messageTextArea;
    
    @FXML
    private TextField userIdField;
    
    @FXML
    private Button sendButton;
    
    @FXML
    private ComboBox<String> filterComboBox;
    
    @FXML
    private Button refreshButton;
    
    @FXML
    private TableView<Notification> notificationTable;
    
    @FXML
    private TableColumn<Notification, Integer> idColumn;
    
    @FXML
    private TableColumn<Notification, String> userTypeColumn;
    
    @FXML
    private TableColumn<Notification, String> priorityColumn;
    
    @FXML
    private TableColumn<Notification, String> messageColumn;
    
    @FXML
    private TableColumn<Notification, String> dateColumn;
    
    @FXML
    private TableColumn<Notification, Void> actionColumn;
    
    @FXML
    private TextField bookedApartmentIdField;
    
    @FXML
    private TextArea apartmentMessageTextArea;
    
    @FXML
    private Button sendApartmentNotificationButton;
    
    private NotificationRepository notificationRepository;
    private NotificationUserRepository notificationUserRepository;
    private NotificationApartmentRepository notificationApartmentRepository;
    private UserRepository userRepository;
    private BookedApartmentRepository bookedApartmentRepository;
    private ObservableList<Notification> notificationList;
    private DateTimeFormatter dateFormatter;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("NotificationsController initialized");
        
        notificationRepository = new NotificationRepository();
        notificationUserRepository = new NotificationUserRepository();
        notificationApartmentRepository = new NotificationApartmentRepository();
        userRepository = new UserRepository();
        bookedApartmentRepository = new BookedApartmentRepository();
        notificationList = FXCollections.observableArrayList();
        dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        // Initialize combo boxes
        initializeComboBoxes();
        
        // Initialize table columns
        initializeTableColumns();
        
        // Load notifications
        loadNotifications();
        
        // Configure filter combo box listener
        configureFilterListener();
    }
    
    /**
     * Initialize combo boxes with options
     */
    private void initializeComboBoxes() {
        // User type options
        userTypeComboBox.getItems().addAll(
            "ALL",
            "Studend",
            "Fixer",
            "ShopOwner",
            "ApartmentOwner"
        );
        userTypeComboBox.setValue("ALL");
        
        // Priority options
        priorityComboBox.getItems().addAll(
            "High",
            "Medium",
            "Low"
        );
        priorityComboBox.setValue("Medium");
        
        // Filter options
        filterComboBox.getItems().addAll(
            "All Types",
            "ALL",
            "Studend",
            "Fixer",
            "ShopOwner",
            "ApartmentOwner"
        );
        filterComboBox.setValue("All Types");
    }
    
    /**
     * Initialize table columns with cell value factories
     */
    private void initializeTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("notificationId"));
        userTypeColumn.setCellValueFactory(cellData -> {
            String userType = cellData.getValue().getUserType();
            Integer userId = cellData.getValue().getUserId();
            return new SimpleStringProperty(userType != null ? userType : (userId != null ? "User #" + userId : "Unknown"));
        });
        priorityColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getPriorityText()));
        messageColumn.setCellValueFactory(new PropertyValueFactory<>("message"));
        dateColumn.setCellValueFactory(cellData -> {
            LocalDateTime date = cellData.getValue().getCreatedAt();
            return new SimpleStringProperty(date != null ? date.format(dateFormatter) : "");
        });
        
        // Add delete button to action column
        actionColumn.setCellFactory(createDeleteButtonCellFactory());
    }
    
    /**
     * Create a cell factory for the delete button column
     */
    private Callback<TableColumn<Notification, Void>, TableCell<Notification, Void>> createDeleteButtonCellFactory() {
        return new Callback<>() {
            @Override
            public TableCell<Notification, Void> call(TableColumn<Notification, Void> param) {
                return new TableCell<>() {
                    private final Button deleteButton = new Button("Delete");
                    
                    {
                        deleteButton.setOnAction(event -> {
                            Notification notification = getTableView().getItems().get(getIndex());
                            handleDelete(notification);
                        });
                    }
                    
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(deleteButton);
                        }
                    }
                };
            }
        };
    }
    
    /**
     * Load notifications based on current filter
     */
    private void loadNotifications() {
        notificationList.clear();
        String selectedFilter = filterComboBox.getValue();
        
        try {
            List<Notification> generalNotifications;
            LocalDate today = LocalDate.now();
            
            // Load general notifications from the Notifications table
            if ("All Types".equals(selectedFilter)) {
                generalNotifications = notificationRepository.findByDate(today);
            } else {
                generalNotifications = notificationRepository.findByUserTypeAndDate(selectedFilter, today);
            }
            
            // Add general notifications to the list
            notificationList.addAll(generalNotifications);
            
            // Add user-specific notifications from the Notifications_Users table
            // For now, we're loading all user-specific notifications created today
            try {
                List<Notification> userSpecificNotifications = notificationUserRepository.findByDate(today);
                notificationList.addAll(userSpecificNotifications);
            } catch (Exception e) {
                System.err.println("Error retrieving user-specific notifications: " + e.getMessage());
                e.printStackTrace();
            }
            
            // Add apartment-specific notifications from the Notifications_Apartment table created today
            try {
                List<NotificationApartment> apartmentNotifications = notificationApartmentRepository.findByDate(today);
                // Convert apartment notifications to regular notifications for display
                for (NotificationApartment notification : apartmentNotifications) {
                    Notification displayNotification = new Notification();
                    displayNotification.setNotificationId(notification.getNotificationId());
                    displayNotification.setAdminId(notification.getAdminId());
                    displayNotification.setMessage(notification.getMessage());
                    displayNotification.setPriority(notification.getPriority());
                    displayNotification.setCreatedAt(notification.getCreatedAt());
                    
                    // Try to get the booked apartment to show more info
                    try {
                        BookedApartment apartment = bookedApartmentRepository.findById(notification.getBookedApartmentId());
                        if (apartment != null) {
                            displayNotification.setUserId(apartment.getUserId());
                            displayNotification.setUserType("Apartment #" + notification.getBookedApartmentId());
                        } else {
                            displayNotification.setUserType("Apartment #" + notification.getBookedApartmentId());
                        }
                    } catch (Exception e) {
                        displayNotification.setUserType("Apartment #" + notification.getBookedApartmentId());
                    }
                    
                    notificationList.add(displayNotification);
                }
            } catch (Exception e) {
                System.err.println("Error retrieving apartment notifications: " + e.getMessage());
                e.printStackTrace();
            }
            
        } catch (Exception e) {
            System.err.println("Error retrieving notifications: " + e.getMessage());
            e.printStackTrace();
            
            // Load mock data if database connection fails
            if ("All Types".equals(selectedFilter)) {
                notificationList.addAll(notificationRepository.getMockData());
            } else {
                notificationList.addAll(notificationRepository.filterMockDataByType(selectedFilter));
            }
            
            // Show warning alert
            showAlert(Alert.AlertType.WARNING, "Database Connection Error", 
                    "Using sample data", 
                    "Could not connect to the database. Showing sample data instead.");
        }
        
        // Sort notifications by creation date (newest first)
        notificationList.sort((n1, n2) -> 
            n2.getCreatedAt().compareTo(n1.getCreatedAt())
        );
        
        notificationTable.setItems(notificationList);
    }
    
    /**
     * Configure filter combo box listener
     */
    private void configureFilterListener() {
        filterComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                loadNotifications();
            }
        });
    }
    
    /**
     * Handle send button click
     */
    @FXML
    private void handleSend() {
        String userIdText = userIdField.getText().trim();
        String userType = userTypeComboBox.getValue();
        String priorityText = priorityComboBox.getValue();
        String message = messageTextArea.getText().trim();
        String bookedApartmentIdText = bookedApartmentIdField.getText().trim();
        
        // Validation
        if (message.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", 
                    "Message is required", 
                    "Please enter a message for the notification.");
            return;
        }
        
        // Create notification
        Notification notification = new Notification();
        notification.setAdminId(SessionManager.getCurrentAdminId());
        notification.setMessage(message);
        
        // Set priority
        if ("High".equals(priorityText)) {
            notification.setPriority(1);
        } else if ("Medium".equals(priorityText)) {
            notification.setPriority(2);
        } else {
            notification.setPriority(3);
        }
        
        notification.setCreatedAt(LocalDateTime.now());
        
        boolean success = false;
        boolean isApartmentNotification = !bookedApartmentIdText.isEmpty();
        
        // Handle apartment booking notification
        if (isApartmentNotification) {
            try {
                int bookedApartmentId = Integer.parseInt(bookedApartmentIdText);
                
                // Look up booked apartment from the database
                BookedApartment bookedApartment = bookedApartmentRepository.findById(bookedApartmentId);
                
                if (bookedApartment == null) {
                    showAlert(Alert.AlertType.ERROR, "Booked Apartment Not Found", 
                            "Invalid Booked Apartment ID", 
                            "No booked apartment found with ID: " + bookedApartmentId);
                    return;
                }
                
                // Create and send the apartment notification
                NotificationApartment apartmentNotification = new NotificationApartment();
                apartmentNotification.setAdminId(SessionManager.getCurrentAdminId());
                apartmentNotification.setBookedApartmentId(bookedApartmentId);
                apartmentNotification.setPriority(notification.getPriority());
                apartmentNotification.setMessage(message);
                apartmentNotification.setCreatedAt(LocalDateTime.now());
                
                success = notificationApartmentRepository.create(apartmentNotification);
                
                // Also set userId for user notification if not specified
                if (userIdText.isEmpty() && bookedApartment.getUserId() > 0) {
                    userIdText = String.valueOf(bookedApartment.getUserId());
                }
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR, "Invalid Input", 
                        "Invalid Booked Apartment ID", 
                        "Please enter a valid number for Booked Apartment ID.");
                return;
            }
        }
        
        // Process regular notification if either:
        // 1. This is not an apartment notification, or
        // 2. This is an apartment notification and we should also send a user notification
        if (!isApartmentNotification || !userIdText.isEmpty()) {
            // Check if we need to use the user-specific notifications table
            if (!userIdText.isEmpty()) {
                try {
                    int userId = Integer.parseInt(userIdText);
                    
                    // Look up user's type from the database
                    User user = userRepository.findById(userId);
                    
                    if (user == null) {
                        showAlert(Alert.AlertType.ERROR, "User Not Found", 
                                "Invalid User ID", 
                                "No user found with ID: " + userId);
                        return;
                    }
                    
                    // Set user ID for the notification
                    notification.setUserId(userId);
                    
                    // Use the Notifications_Users table with the NotificationUserRepository
                    success = notificationUserRepository.create(notification);
                    
                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Invalid Input", 
                            "Invalid User ID", 
                            "Please enter a valid number for User ID.");
                    return;
                }
            } else if (userType != null && !userType.isEmpty() && !userType.equals("ALL")) {
                // Only user type was specified, use the regular Notifications table
                notification.setUserType(userType);
                
                // Use the regular NotificationRepository
                success = notificationRepository.create(notification);
            } else if (!isApartmentNotification) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", 
                        "Recipient is required", 
                        "Please enter a User ID, select a User Type, or specify a Booked Apartment ID.");
                return;
            }
        }
        
        if (success || isApartmentNotification) {
            // Clear form
            messageTextArea.clear();
            userIdField.clear();
            bookedApartmentIdField.clear();
            
            // Show success message
            showAlert(Alert.AlertType.INFORMATION, "Success", 
                    "Notification Sent", 
                    "The notification has been sent successfully.");
            
            // Refresh notifications list
            loadNotifications();
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", 
                    "Failed to Send Notification", 
                    "There was an error sending the notification. Please try again.");
        }
    }
    
    /**
     * Handle refresh button click
     */
    @FXML
    private void handleRefresh() {
        loadNotifications();
    }
    
    /**
     * Handle delete button click
     */
    private void handleDelete(Notification notification) {
        // Confirm deletion
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Deletion");
        confirmation.setHeaderText("Are you sure you want to delete this notification?");
        confirmation.setContentText("Message: " + notification.getMessage());
        
        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Determine which repository to use based on whether it's a user-specific notification
            boolean success;
            
            if (notification.getUserId() != null) {
                // This is a user-specific notification, use NotificationUserRepository
                success = notificationUserRepository.delete(notification.getNotificationId());
            } else {
                // This is a general notification, use NotificationRepository
                success = notificationRepository.delete(notification.getNotificationId());
            }
            
            if (success) {
                // Remove from table
                notificationList.remove(notification);
                
                // Show success message
                showAlert(Alert.AlertType.INFORMATION, "Success", 
                        "Notification Deleted", 
                        "The notification has been deleted successfully.");
            } else {
                // Show error message
                showAlert(Alert.AlertType.ERROR, "Error", 
                        "Failed to Delete", 
                        "There was an error deleting the notification. Please try again.");
            }
        }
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
} 