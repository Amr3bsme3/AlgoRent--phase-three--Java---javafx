package com.example.dashboard;

import javafx.beans.property.*;

public class Apartment {
    private final IntegerProperty id;
    private final StringProperty description;
    private final StringProperty location;
    private final StringProperty capacity;
    private final DoubleProperty price;
    private final IntegerProperty apGovId;
    private final StringProperty gov;
    private final StringProperty makan;
    private final StringProperty gender;
    private final StringProperty timeOfAvailability;
    private final StringProperty dateOfInsert;
    private final BooleanProperty show;
    private final BooleanProperty availability;
    private final IntegerProperty usersId;

    public Apartment(int id, String description, String location, String capacity, double price,
                     int apGovId, String gov, String makan, String gender, String timeOfAvailability,
                     String dateOfInsert, boolean show, boolean availability, int usersId) {
        this.id = new SimpleIntegerProperty(id);
        this.description = new SimpleStringProperty(description);
        this.location = new SimpleStringProperty(location);
        this.capacity = new SimpleStringProperty(capacity);
        this.price = new SimpleDoubleProperty(price);
        this.apGovId = new SimpleIntegerProperty(apGovId);
        this.gov = new SimpleStringProperty(gov);
        this.makan = new SimpleStringProperty(makan);
        this.gender = new SimpleStringProperty(gender);
        this.timeOfAvailability = new SimpleStringProperty(timeOfAvailability);
        this.dateOfInsert = new SimpleStringProperty(dateOfInsert);
        this.show = new SimpleBooleanProperty(show);
        this.availability = new SimpleBooleanProperty(availability);
        this.usersId = new SimpleIntegerProperty(usersId);
    }

    // Getters and property methods
    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getDescription() { return description.get(); }
    public StringProperty descriptionProperty() { return description; }

    public String getLocation() { return location.get(); }
    public StringProperty locationProperty() { return location; }

    public String getCapacity() { return capacity.get(); }
    public StringProperty capacityProperty() { return capacity; }

    public double getPrice() { return price.get(); }
    public DoubleProperty priceProperty() { return price; }

    public int getApGovId() { return apGovId.get(); }
    public IntegerProperty apGovIdProperty() { return apGovId; }

    public String getGov() { return gov.get(); }
    public StringProperty govProperty() { return gov; }

    public String getMakan() { return makan.get(); }
    public StringProperty makanProperty() { return makan; }

    public String getGender() { return gender.get(); }
    public StringProperty genderProperty() { return gender; }

    public String getTimeOfAvailability() { return timeOfAvailability.get(); }
    public StringProperty timeOfAvailabilityProperty() { return timeOfAvailability; }

    public String getDateOfInsert() { return dateOfInsert.get(); }
    public StringProperty dateOfInsertProperty() { return dateOfInsert; }

    public boolean isShow() { return show.get(); }
    public BooleanProperty showProperty() { return show; }

    public boolean isAvailability() { return availability.get(); }
    public BooleanProperty availabilityProperty() { return availability; }

    public int getUsersId() { return usersId.get(); }
    public IntegerProperty usersIdProperty() { return usersId; }
}