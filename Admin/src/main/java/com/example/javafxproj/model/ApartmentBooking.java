package com.example.javafxproj.model;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 * Model class representing an apartment booking with related information
 * for the admin finalization interface.
 */
public class ApartmentBooking {
    /** The unique identifier of the booking from Booked_Appart table */
    private final SimpleIntegerProperty bookingId;
    
    /** The unique identifier of the apartment being booked */
    private final SimpleIntegerProperty apartmentId;
    
    /** The name/description of the apartment */
    private final SimpleStringProperty apartmentName;
    
    /** The combined location string (gov + makan) */
    private final SimpleStringProperty location;
    
    /** The display string showing current bookings vs. total capacity */
    private final SimpleStringProperty currentCapacity;
    
    /** The user ID of the apartment owner */
    private final SimpleIntegerProperty ownerUserId;
    
    /** The email address of the apartment owner for contact information */
    private final SimpleStringProperty ownerEmail;
    
    /** Flag indicating whether the apartment has reached or exceeded full capacity */
    private final SimpleBooleanProperty isFullCapacity;

    /**
     * Constructs an ApartmentBooking object with all required details.
     *
     * @param bookingId       The unique identifier for the booking
     * @param apartmentId     The apartment identifier
     * @param apartmentName   The name/description of the apartment
     * @param gov             The government/region of the apartment
     * @param makan           The specific location within the region
     * @param currentCount    The current number of bookings for this apartment
     * @param totalCapacity   The total capacity of the apartment
     * @param ownerUserId     The user ID of the apartment owner
     * @param ownerEmail      The email of the apartment owner
     * @param isFullCapacity  Whether the apartment has reached full capacity
     */
    public ApartmentBooking(int bookingId, int apartmentId, String apartmentName, 
                           String gov, String makan, int currentCount, 
                           int totalCapacity, int ownerUserId, String ownerEmail,
                           boolean isFullCapacity) {
        this.bookingId = new SimpleIntegerProperty(bookingId);
        this.apartmentId = new SimpleIntegerProperty(apartmentId);
        this.apartmentName = new SimpleStringProperty(apartmentName);
        this.location = new SimpleStringProperty(gov + ", " + makan);
        this.currentCapacity = new SimpleStringProperty(currentCount + " of " + totalCapacity);
        this.ownerUserId = new SimpleIntegerProperty(ownerUserId);
        this.ownerEmail = new SimpleStringProperty(ownerEmail);
        this.isFullCapacity = new SimpleBooleanProperty(isFullCapacity);
    }

    /**
     * @return The booking ID
     */
    public int getBookingId() {
        return bookingId.get();
    }

    /**
     * @return The apartment ID
     */
    public int getApartmentId() {
        return apartmentId.get();
    }

    /**
     * @return The apartment name/description
     */
    public String getApartmentName() {
        return apartmentName.get();
    }

    /**
     * @return The combined location string
     */
    public String getLocation() {
        return location.get();
    }

    /**
     * @return The formatted capacity string (e.g., "2 of 4")
     */
    public String getCurrentCapacity() {
        return currentCapacity.get();
    }

    /**
     * @return The apartment owner's user ID
     */
    public int getOwnerUserId() {
        return ownerUserId.get();
    }

    /**
     * @return The apartment owner's email address
     */
    public String getOwnerEmail() {
        return ownerEmail.get();
    }
    
    /**
     * @return True if the apartment has reached or exceeded full capacity
     */
    public boolean isFullCapacity() {
        return isFullCapacity.get();
    }

    /**
     * @return The booking ID property for JavaFX binding
     */
    public SimpleIntegerProperty bookingIdProperty() {
        return bookingId;
    }

    /**
     * @return The apartment ID property for JavaFX binding
     */
    public SimpleIntegerProperty apartmentIdProperty() {
        return apartmentId;
    }

    /**
     * @return The apartment name property for JavaFX binding
     */
    public SimpleStringProperty apartmentNameProperty() {
        return apartmentName;
    }

    /**
     * @return The location property for JavaFX binding
     */
    public SimpleStringProperty locationProperty() {
        return location;
    }

    /**
     * @return The current capacity property for JavaFX binding
     */
    public SimpleStringProperty currentCapacityProperty() {
        return currentCapacity;
    }

    /**
     * @return The owner user ID property for JavaFX binding
     */
    public SimpleIntegerProperty ownerUserIdProperty() {
        return ownerUserId;
    }

    /**
     * @return The owner email property for JavaFX binding
     */
    public SimpleStringProperty ownerEmailProperty() {
        return ownerEmail;
    }
    
    /**
     * @return The full capacity flag property for JavaFX binding
     */
    public SimpleBooleanProperty isFullCapacityProperty() {
        return isFullCapacity;
    }
} 