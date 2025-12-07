package com.pluralsight.models;

import java.math.BigDecimal;

/*
* Vehicle contains the following fields:
* - vin
* - year
* - make
* - model
* - vehicleType
* - color
* - odometer
* - price.
* Vehicle MUST be created with all fields.
* Vehicle contains all relevant data about and represents a single vehicle.
* */
public class Vehicle {
    /*
     * *** Props ***
     */
    private String vin;
    private String year;
    private String make;
    private String model;
    private String vehicleType;
    private String color;
    private int odometer;
    private BigDecimal price;
    private boolean sold;

    /*
     * *** Const ***
     */
    // All args
    public Vehicle(String vin, String year, String make, String model, String vehicleType, String color, int odometer, BigDecimal price, boolean sold) {
        this.vin = vin;
        this.year = year;
        this.make = make;
        this.model = model;
        this.vehicleType = vehicleType;
        this.color = color;
        this.odometer = odometer;
        this.price = price;
        this.sold = sold;
    }

    /*
     * *** Getters/Setters ***
     */
    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        this.vin = vin;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public String getMake() {
        return make;
    }

    public void setMake(String make) {
        this.make = make;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public int getOdometer() {
        return odometer;
    }

    public void setOdometer(int odometer) {
        this.odometer = odometer;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public boolean isSold() {
        return sold;
    }

    public void setSold(boolean sold) {
        this.sold = sold;
    }
}
