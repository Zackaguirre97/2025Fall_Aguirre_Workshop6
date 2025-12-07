package com.pluralsight.contracts;

import com.pluralsight.models.Vehicle;

import javax.swing.text.html.Option;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

public abstract class Contract {
    /*
    * *** Properties/Fields ***
    * */
    protected int contractId;
    protected LocalDate date;
    protected String customerName;
    protected String customerEmail;
    protected boolean vehicleSold;
    protected String vin;

    /*
     * *** Constructor ***
     * */
    public Contract(int contractId, LocalDate date, String customerName, String customerEmail, boolean vehicleSold, String vin) {
        this.contractId = contractId;
        this.vin = vin;
        this.date = date;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.vehicleSold = vehicleSold;
    }
    /*
     * *** Getters/Setters ***
     * */

    public int getContractId() {
        return contractId;
    }

    public void setContractId(int contractId) {
        this.contractId = contractId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public boolean isVehicleSold() {
        return vehicleSold;
    }

    public void setVehicleSold(boolean vehicleSold) {
        this.vehicleSold = vehicleSold;
    }

    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        this.vin = vin;
    }
    /*
     * *** Abstract Methods ***
     * */
    public abstract BigDecimal getTotalPrice();
    public abstract BigDecimal getMonthlyPayment();
    public abstract void setTotalPrice(BigDecimal totalPrice);
    public abstract void setMonthlyPayment(BigDecimal monthlyPayment);
}
