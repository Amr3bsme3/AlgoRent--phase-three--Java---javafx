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

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for the Booking Status Management view.
 * Handles sending notifications to students with booked apartments.
 */
public class BookingStatusController implements Initializable {

    @FXML
    private TableView<BookedApartment> bookingsTable;
    
    @FXML
    private TableColumn<BookedApartment, Integer> idColumn;
    
    @FXML
    private TableColumn<BookedApartment, String> userColumn;
    
    @FXML
    private TableColumn<BookedApartment, String> apartmentColumn;
    
    @FXML
    private TableColumn<BookedApartment, String> locationColumn;
    
    @FXML
    private TableColumn<BookedApartment, String> startDateColumn;
    
    @FXML
    private TableColumn<BookedApartment, String> endDateColumn;
    
    @FXML
    private TableColumn<BookedApartment, String> statusColumn;
    
    @FXML
    private ComboBox<String> statusComboBox;
    
    @FXML
    private Button updateStatusButton;
    
    @FXML
    private TextArea messageTextArea;
    
    @FXML
    private Button sendNotificationButton;
    
    @FXML
    private ComboBox<String> filterComboBox;
    
    private BookedApartmentRepository bookedApartmentRepository;
    private NotificationApartmentRepository notificationApartmentRepository;
    private ObservableList<BookedApartment> bookedApartments;
    private DateTimeFormatter dateFormatter;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        bookedApartmentRepository = new BookedApartmentRepository();
        notificationApartmentRepository = new NotificationApartmentRepository();
        bookedApartments = FXCollections.observableArrayList();
        dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        // Set up the table columns
        setupTableColumns();
        
        // Set up combo boxes
        setupComboBoxes();
        
        // Load all booked apartments
        loadBookedApartments();
        
        // Set up button handlers
        updateStatusButton.setDisable(true);
        sendNotificationButton.setDisable(true);
        
        // Add selection listener to enable/disable buttons
        bookingsTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                boolean hasSelection = newVal != null;
                updateStatusButton.setDisable(!hasSelection);
                sendNotificationButton.setDisable(!hasSelection);
                
                if (hasSelection) {
                    statusComboBox.setValue(newVal.getPaymentStatus());
                    
                    // Set default message
                    messageTextArea.setText("Your apartment booking status has been updated to: " + 
                                          newVal.getPaymentStatus() + 
                                          ". Please check your booking details.");
                }
            }
        );
    }
    
    /**
     * Set up the table columns
     */
    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("bookedApartmentId"));
        
        userColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getUserName()));
        
        apartmentColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getApartmentDescription()));
        
        locationColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getApartmentLocation()));
        
        startDateColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getStartDate().format(dateFormatter)));
        
        endDateColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getEndDate().format(dateFormatter)));
        
        statusColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getPaymentStatus()));
        
        // Add custom styling for status column
        statusColumn.setCellFactory(column -> new TableCell<BookedApartment, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : item);
                
                if (item == null || empty) {
                    setStyle("");
                } else {
                    switch (item) {
                        case "Finalized":
                            setStyle("-fx-text-fill: green;");
                            break;
                        case "Booked":
                            setStyle("-fx-text-fill: blue;");
                            break;
                        case "Pending":
                            setStyle("-fx-text-fill: orange;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });
    }
    
    /**
     * Set up the combo boxes
     */
    private void setupComboBoxes() {
        // Status options
        statusComboBox.getItems().addAll("Pending", "Booked", "Finalized");
        statusComboBox.setValue("Pending");
        
        // Filter options
        filterComboBox.getItems().addAll("All", "Pending", "Booked", "Finalized");
        filterComboBox.setValue("All");
        
        // Set filter handler
        filterComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                applyFilter(newVal);
            }
        });
    }
    
    /**
     * Load all booked apartments
     */
    private void loadBookedApartments() {
        try {
            bookedApartments.clear();
            bookedApartments.addAll(bookedApartmentRepository.findAll());
            bookingsTable.setItems(bookedApartments);
        } catch (Exception e) {
            System.err.println("Error loading booked apartments: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", 
                    "Could not load booked apartments", 
                    "An error occurred while loading booked apartments from the database.");
        }
    }
    
    /**
     * Apply filter to the bookings table
     */
    private void applyFilter(String filter) {
        if (filter == null || filter.equals("All")) {
            bookingsTable.setItems(bookedApartments);
            return;
        }
        
        List<BookedApartment> filteredBookings = bookedApartments.stream()
            .filter(booking -> booking.getPaymentStatus().equals(filter))
            .collect(java.util.stream.Collectors.toList());
        
        bookingsTable.setItems(FXCollections.observableArrayList(filteredBookings));
    }
    
    /**
     * Handle update status button click
     */
    @FXML
    private void handleUpdateStatus() {
        BookedApartment selectedBooking = bookingsTable.getSelectionModel().getSelectedItem();
        if (selectedBooking == null) {
            return;
        }
        
        String newStatus = statusComboBox.getValue();
        
        // Check if status has changed
        if (newStatus.equals(selectedBooking.getPaymentStatus())) {
            showAlert(Alert.AlertType.INFORMATION, "No Change", 
                    "Status Not Changed", 
                    "The booking status is already set to " + newStatus + ".");
            return;
        }
        
        try {
            boolean updated = bookedApartmentRepository.updatePaymentStatus(
                selectedBooking.getBookedApartmentId(), newStatus);
            
            if (updated) {
                // Update the status in the UI
                selectedBooking.setPaymentStatus(newStatus);
                bookingsTable.refresh();
                
                showAlert(Alert.AlertType.INFORMATION, "Success", 
                        "Status Updated", 
                        "The booking status has been updated to " + newStatus + ".");
                
                // Update the default message
                messageTextArea.setText("Your apartment booking status has been updated to: " + 
                                      newStatus + ". Please check your booking details.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", 
                        "Update Failed", 
                        "Failed to update the booking status.");
            }
        } catch (Exception e) {
            System.err.println("Error updating status: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", 
                    "Update Failed", 
                    "An error occurred while updating the booking status: " + e.getMessage());
        }
    }
    
    /**
     * Handle send notification button click
     */
    @FXML
    private void handleSendNotification() {
        BookedApartment selectedBooking = bookingsTable.getSelectionModel().getSelectedItem();
        if (selectedBooking == null) {
            return;
        }
        
        String message = messageTextArea.getText().trim();
        if (message.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Empty Message", 
                    "Message Required", 
                    "Please enter a notification message.");
            return;
        }
        
        try {
            // Create apartment notification
            NotificationApartment notification = new NotificationApartment();
            notification.setAdminId(SessionManager.getCurrentAdminId());
            notification.setBookedApartmentId(selectedBooking.getBookedApartmentId());
            notification.setPriority(1); // High priority
            notification.setMessage(message);
            notification.setCreatedAt(java.time.LocalDateTime.now());
            
            boolean created = notificationApartmentRepository.create(notification);
            
            if (created) {
                // Also send user notification
                NotificationUserRepository userNotificationRepo = new NotificationUserRepository();
                Notification userNotification = new Notification();
                userNotification.setAdminId(SessionManager.getCurrentAdminId());
                userNotification.setUserId(selectedBooking.getUserId());
                userNotification.setPriority(1);
                userNotification.setMessage(message);
                userNotification.setCreatedAt(java.time.LocalDateTime.now());
                
                userNotificationRepo.create(userNotification);
                
                showAlert(Alert.AlertType.INFORMATION, "Success", 
                        "Notification Sent", 
                        "The notification has been sent to the user.");
                
                // Clear the message
                messageTextArea.clear();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", 
                        "Send Failed", 
                        "Failed to send the notification.");
            }
        } catch (Exception e) {
            System.err.println("Error sending notification: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", 
                    "Send Failed", 
                    "An error occurred while sending the notification: " + e.getMessage());
        }
    }
    
    /**
     * Handle finalize booking button click
     */
    @FXML
    private void handleFinalizeBooking() {
        BookedApartment selectedBooking = bookingsTable.getSelectionModel().getSelectedItem();
        if (selectedBooking == null) {
            return;
        }
        
        try {
            boolean success = notificationApartmentRepository.sendBookingStatusNotification(
                selectedBooking.getBookedApartmentId(), SessionManager.getCurrentAdminId(), "Finalized");
            
            if (success) {
                // Update the status in the UI
                selectedBooking.setPaymentStatus("Finalized");
                bookingsTable.refresh();
                
                showAlert(Alert.AlertType.INFORMATION, "Success", 
                        "Booking Finalized", 
                        "The booking has been finalized and notification sent to the user.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", 
                        "Finalization Failed", 
                        "Failed to finalize the booking.");
            }
        } catch (Exception e) {
            System.err.println("Error finalizing booking: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", 
                    "Finalization Failed", 
                    "An error occurred while finalizing the booking: " + e.getMessage());
        }
    }
    
    /**
     * Handle mark as booked button click
     */
    @FXML
    private void handleMarkAsBooked() {
        BookedApartment selectedBooking = bookingsTable.getSelectionModel().getSelectedItem();
        if (selectedBooking == null) {
            return;
        }
        
        try {
            boolean success = notificationApartmentRepository.sendBookingStatusNotification(
                selectedBooking.getBookedApartmentId(), SessionManager.getCurrentAdminId(), "Booked");
            
            if (success) {
                // Update the status in the UI
                selectedBooking.setPaymentStatus("Booked");
                bookingsTable.refresh();
                
                showAlert(Alert.AlertType.INFORMATION, "Success", 
                        "Booking Confirmed", 
                        "The booking has been confirmed and notification sent to the user.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", 
                        "Confirmation Failed", 
                        "Failed to confirm the booking.");
            }
        } catch (Exception e) {
            System.err.println("Error confirming booking: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", 
                    "Confirmation Failed", 
                    "An error occurred while confirming the booking: " + e.getMessage());
        }
    }
    
    /**
     * Handle refresh button click
     */
    @FXML
    private void handleRefresh() {
        loadBookedApartments();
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