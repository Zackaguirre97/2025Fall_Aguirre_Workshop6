package com.pluralsight.contracts;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class LeaseContract extends Contract {

    /*
     * *** Properties ***
     */
    private BigDecimal expectedEndingValue;
    private BigDecimal leaseFee;
    private static final BigDecimal LEASE_RATE = BigDecimal.valueOf(0.07);
    private static final BigDecimal LEASE_FEE_RATE = BigDecimal.valueOf(0.07);
    private static final int LEASE_TERM_MONTHS = 36;
    private BigDecimal vehiclePrice;
    private BigDecimal monthlyPayment;
    private BigDecimal totalPrice;

    /*
     * *** Constructor for creating a new lease contract ***
     */
    public LeaseContract(int contractId,
                         LocalDate date,
                         String customerName,
                         String customerEmail,
                         String vin,
                         BigDecimal vehiclePrice) {

        super(contractId, date, customerName, customerEmail, false, vin);
        this.vehiclePrice = vehiclePrice;

        this.expectedEndingValue = vehiclePrice
                .multiply(BigDecimal.valueOf(0.50))
                .setScale(2, RoundingMode.HALF_UP);

        this.leaseFee = vehiclePrice
                .multiply(LEASE_FEE_RATE)
                .setScale(2, RoundingMode.HALF_UP);

        this.monthlyPayment = calculateMonthlyPayment(vehiclePrice);
        this.totalPrice = calculateTotalPrice(vehiclePrice);
    }

    /*
     * *** Constructor for loading an existing lease contract (all fields known, e.g., from DB) ***
     */
    public LeaseContract(int contractId,
                         LocalDate date,
                         String customerName,
                         String customerEmail,
                         String vin,
                         BigDecimal expectedEndingValue,
                         BigDecimal leaseFee,
                         BigDecimal monthlyPayment,
                         BigDecimal totalPrice) {

        super(contractId, date, customerName, customerEmail, false, vin);

        this.expectedEndingValue = expectedEndingValue;
        this.leaseFee = leaseFee;
        this.monthlyPayment = monthlyPayment;
        this.totalPrice = totalPrice;
    }

    /*
     * *** Calculations ***
     */
    private BigDecimal calculateMonthlyPayment(BigDecimal vehiclePrice) {
        BigDecimal depreciation = vehiclePrice
                .subtract(expectedEndingValue)
                .divide(BigDecimal.valueOf(LEASE_TERM_MONTHS), 10, RoundingMode.HALF_UP);

        BigDecimal interest = vehiclePrice
                .multiply(LEASE_RATE)
                .divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);

        return depreciation.add(interest).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateTotalPrice(BigDecimal vehiclePrice) {
        return getMonthlyPayment()
                .multiply(BigDecimal.valueOf(LEASE_TERM_MONTHS))
                .add(leaseFee)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /*
     * *** Abstract setters (implemented) ***
     */
    @Override
    public void setMonthlyPayment(BigDecimal monthlyPayment) {
        this.monthlyPayment = monthlyPayment;
    }

    @Override
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    /*
     * *** Abstract getters (implemented) ***
     */
    @Override
    public BigDecimal getMonthlyPayment() {
        return monthlyPayment;
    }

    @Override
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    /*
     * *** Getters ***
     */
    public BigDecimal getVehiclePrice() { return vehiclePrice; }
    public BigDecimal getExpectedEndingValue() { return expectedEndingValue; }
    public BigDecimal getLeaseFee() { return leaseFee; }

    /*
     * *** Setters ***
     */
    public void setExpectedEndingValue(BigDecimal expectedEndingValue) {
        this.expectedEndingValue = expectedEndingValue;
    }

    public void setLeaseFee(BigDecimal leaseFee) {
        this.leaseFee = leaseFee;
    }


    /*
     * *** toString ***
     */
    @Override
    public String toString() {
        return "LeaseContract{" +
                "expectedEndingValue=" + expectedEndingValue +
                ", leaseFee=" + leaseFee +
                ", monthlyPayment=" + monthlyPayment +
                ", totalPrice=" + totalPrice +
                '}';
    }
}
