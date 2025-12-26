package com.example.javafxproj.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Model class representing a booked apartment in the system.
 */
public class BookedApartment {
    private int bookedApartmentId;
    private int apartmentId;
    private int userId;
    private int numOfBookedSlots;
    private float price;
    private LocalDateTime bookingDate;
    private String paymentStatus;
    private LocalDate startDate;
    private LocalDate endDate;
    
    // Display properties
    private String userName;
    private String apartmentDescription;
    private String apartmentLocation;
    
    /**
     * Default constructor
     */
    public BookedApartment() {
    }
    
    /**
     * Constructor with essential fields
     */
    public BookedApartment(int bookedApartmentId, int apartmentId, int userId, int numOfBookedSlots,
                         float price, LocalDateTime bookingDate, String paymentStatus,
                         LocalDate startDate, LocalDate endDate) {
        this.bookedApartmentId = bookedApartmentId;
        this.apartmentId = apartmentId;
        this.userId = userId;
        this.numOfBookedSlots = numOfBookedSlots;
        this.price = price;
        this.bookingDate = bookingDate;
        this.paymentStatus = paymentStatus;
        this.startDate = startDate;
        this.endDate = endDate;
    }
    
    /**
     * Full constructor with display properties
     */
    public BookedApartment(int bookedApartmentId, int apartmentId, int userId, int numOfBookedSlots,
                         float price, LocalDateTime bookingDate, String paymentStatus,
                         LocalDate startDate, LocalDate endDate, String userName,
                         String apartmentDescription, String apartmentLocation) {
        this(bookedApartmentId, apartmentId, userId, numOfBookedSlots, price, 
           bookingDate, paymentStatus, startDate, endDate);
        this.userName = userName;
        this.apartmentDescription = apartmentDescription;
        this.apartmentLocation = apartmentLocation;
    }
    
    // Getters and Setters
    public int getBookedApartmentId() {
        return bookedApartmentId;
    }
    
    public void setBookedApartmentId(int bookedApartmentId) {
        this.bookedApartmentId = bookedApartmentId;
    }
    
    public int getApartmentId() {
        return apartmentId;
    }
    
    public void setApartmentId(int apartmentId) {
        this.apartmentId = apartmentId;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public int getNumOfBookedSlots() {
        return numOfBookedSlots;
    }
    
    public void setNumOfBookedSlots(int numOfBookedSlots) {
        this.numOfBookedSlots = numOfBookedSlots;
    }
    
    public float getPrice() {
        return price;
    }
    
    public void setPrice(float price) {
        this.price = price;
    }
    
    public LocalDateTime getBookingDate() {
        return bookingDate;
    }
    
    public void setBookingDate(LocalDateTime bookingDate) {
        this.bookingDate = bookingDate;
    }
    
    public String getPaymentStatus() {
        return paymentStatus;
    }
    
    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public String getUserName() {
        return userName;
    }
    
    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    public String getApartmentDescription() {
        return apartmentDescription;
    }
    
    public void setApartmentDescription(String apartmentDescription) {
        this.apartmentDescription = apartmentDescription;
    }
    
    public String getApartmentLocation() {
        return apartmentLocation;
    }
    
    public void setApartmentLocation(String apartmentLocation) {
        this.apartmentLocation = apartmentLocation;
    }
} 