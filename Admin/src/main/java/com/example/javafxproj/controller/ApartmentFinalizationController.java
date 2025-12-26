package com.example.javafxproj.controller;

import com.example.javafxproj.model.ApartmentBooking;
import com.example.javafxproj.model.ApartmentBookingRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.util.Callback;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controller for the Apartment Finalization view.
 * Allows admin users to view all booked apartments and finalize bookings,
 * marking apartments as unavailable and notifying students.
 */
public class ApartmentFinalizationController implements Initializable {

    /** TableView displaying all booked apartments awaiting finalization */
    @FXML
    private TableView<ApartmentBooking> bookingsTable;

    /** Column showing apartment names/descriptions */
    @FXML
    private TableColumn<ApartmentBooking, String> apartmentNameColumn;

    /** Column showing apartment locations */
    @FXML
    private TableColumn<ApartmentBooking, String> locationColumn;

    /** Column showing apartment capacity status (e.g., "2 of 4") */
    @FXML
    private TableColumn<ApartmentBooking, String> capacityColumn;

    /** Column containing action buttons for each apartment booking */
    @FXML
    private TableColumn<ApartmentBooking, Void> actionColumn;

    /** Button to refresh the bookings table */
    @FXML
    private Button refreshButton;

    /** Repository for database operations related to apartment bookings */
    private ApartmentBookingRepository repository;
    
    /** Observable list of apartment bookings for the TableView */
    private ObservableList<ApartmentBooking> bookingsList;

    /**
     * Initializes the controller and loads initial data.
     * Sets up the TableView columns and loads apartment bookings.
     *
     * @param url            The location used to resolve relative paths for resources
     * @param resourceBundle The resources specific to this view
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        repository = new ApartmentBookingRepository();
        bookingsList = FXCollections.observableArrayList();

        setupTableColumns();
        loadBookings();
    }

    /**
     * Sets up the table columns with their respective property value factories.
     * Configures the action column with finalize buttons.
     */
    private void setupTableColumns() {
        apartmentNameColumn.setCellValueFactory(new PropertyValueFactory<>("apartmentName"));
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        capacityColumn.setCellValueFactory(new PropertyValueFactory<>("currentCapacity"));

        setupActionColumn();
    }

    /**
     * Sets up the action column with finalize buttons.
     * Creates a custom cell factory that displays a finalize button for each row.
     * The button is styled differently based on whether the apartment is at full capacity:
     * - Green and bold for full-capacity apartments
     * - Blue for apartments below capacity
     */
    private void setupActionColumn() {
        Callback<TableColumn<ApartmentBooking, Void>, TableCell<ApartmentBooking, Void>> cellFactory = param -> {
            return new TableCell<>() {
                private final Button finalizeButton = new Button("Finalize");
                private final HBox container = new HBox(5, finalizeButton);

                {
                    finalizeButton.getStyleClass().add("btn-success");

                    finalizeButton.setOnAction(event -> {
                        ApartmentBooking booking = getTableView().getItems().get(getIndex());
                        handleFinalizeBooking(booking);
                    });
                    
                    // Add info label about capacity if needed
                    if (getTableView() != null && getIndex() >= 0 && getIndex() < getTableView().getItems().size()) {
                        ApartmentBooking booking = getTableView().getItems().get(getIndex());
                        if (booking != null && booking.isFullCapacity()) {
                            finalizeButton.setStyle(finalizeButton.getStyle() + "; -fx-font-weight: bold;");
                        }
                    }
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        // Show finalize button for all bookings
                        setGraphic(container);
                        
                        // Optional: Style the button differently if at full capacity
                        ApartmentBooking booking = getTableView().getItems().get(getIndex());
                        if (booking.isFullCapacity()) {
                            finalizeButton.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;");
                            Tooltip.install(finalizeButton, new Tooltip("This apartment has reached full capacity"));
                        } else {
                            finalizeButton.setStyle("-fx-background-color: #007bff; -fx-text-fill: white;");
                            Tooltip.install(finalizeButton, new Tooltip("This apartment has not reached full capacity"));
                        }
                    }
                }
            };
        };

        actionColumn.setCellFactory(cellFactory);
    }

    /**
     * Refreshes the bookings table by reloading data from the database.
     * Called when the refresh button is clicked.
     */
    @FXML
    private void refreshBookings() {
        loadBookings();
    }

    /**
     * Loads all bookings from the repository and displays them in the table.
     * Orders bookings by capacity status (full capacity first).
     */
    private void loadBookings() {
        List<ApartmentBooking> bookings = repository.findAllBookedApartments();
        bookingsList.clear();
        bookingsList.addAll(bookings);
        bookingsTable.setItems(bookingsList);
    }

    /**
     * Handles the finalization of an apartment booking.
     * Shows a confirmation dialog with capacity status information,
     * then updates the database and sends notifications to all students 
     * who booked this apartment.
     *
     * @param booking The apartment booking to be finalized
     */
    private void handleFinalizeBooking(ApartmentBooking booking) {
        // Show different confirmation message based on capacity
        String confirmMessage = booking.isFullCapacity() 
            ? "This apartment has reached full capacity and is ready to be finalized."
            : "This apartment has NOT reached full capacity. Finalizing now will mark it as unavailable for further bookings.";
            
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Finalization");
        confirmAlert.setHeaderText("Finalize Apartment Booking");
        confirmAlert.setContentText(confirmMessage + "\n\nAre you sure you want to finalize this booking? " +
                "This will mark the apartment as unavailable and notify all students who booked it.");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Finalize the booking for all students
            boolean success = repository.finalizeBooking(booking.getApartmentId());
            
            if (success) {
                // Get all users who booked this apartment
                List<Integer> userIds = repository.findUsersByApartmentId(booking.getApartmentId());
                
                // Notify all students who booked this apartment
                String notificationMessage = "Your booking for apartment " + booking.getApartmentName() + 
                        " has been finalized. Contact the owner at " + booking.getOwnerEmail() + 
                        " for further details.";
                
                for (Integer userId : userIds) {
                    repository.addNotification(userId, notificationMessage);
                }
                
                bookingsList.remove(booking);
                showAlert(Alert.AlertType.INFORMATION, "Success", 
                        "Booking has been finalized successfully for all students.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", 
                        "Failed to finalize booking. Please try again.");
            }
        }
    }

    /**
     * Helper method to display alert dialogs.
     *
     * @param type    The type of alert (information, warning, error)
     * @param title   The title of the alert dialog
     * @param content The content message to display
     */
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
} 