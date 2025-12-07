package com.pluralsight.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/*
* Dealership contains the following fields: name, address, and phone number.
* Dealership contains a list of all the vehicles on its lot (vehicles in the file).
* Dealership MUST be created with all fields aside from the list of vehicles.
* Dealership can return multiple filtered lists based on different search conditions.
* Dealership can return a list of all its vehicles.
* Dealership can ADD and REMOVE vehicles to and from the list of vehicles.
*/
public class Dealership {
    /*
     * *** Props ***
     */
    private int dealershipId;
    private String name;
    private String address;
    private String phone;

    /*
     * *** Const ***
     */
    public Dealership(int dealershipId, String name, String address, String phone) {
        this.dealershipId = dealershipId;
        this.name = name;
        this.address = address;
        this.phone = phone;
    }

    /*
     * *** Getters/Setters ***
     */

    public int getDealershipId() {
        return dealershipId;
    }

    public void setDealershipId(int dealershipId) {
        this.dealershipId = dealershipId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    @Override
    public String toString() {
        return "Dealership{" +
                "dealershipId=" + dealershipId +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", phone='" + phone + '\'' +
                '}';
    }
}
