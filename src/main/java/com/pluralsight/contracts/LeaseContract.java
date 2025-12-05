package com.pluralsight.contracts;

import com.pluralsight.models.Vehicle;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class LeaseContract extends Contract {

    /*
     * *** Properties/Fields ***
     */
    private BigDecimal expectedEndingValue;
    private BigDecimal leaseFee;
    public static final int TERM = 36;

    /*
     * *** Constructor ***
     */
    public LeaseContract(String date, String customerName, String customerEmail, Vehicle vehicle) {
        super(date, customerName, customerEmail, false, vehicle);
        this.expectedEndingValue = calculateExpectedEndingValue();
        this.leaseFee = calculateLeaseFee();
    }

    /*
     * *** Getters/Setters ***
     */
    public BigDecimal getExpectedEndingValue() {
        return expectedEndingValue;
    }

    public void setExpectedEndingValue(BigDecimal expectedEndingValue) {
        this.expectedEndingValue = expectedEndingValue;
    }

    public BigDecimal getLeaseFee() {
        return leaseFee;
    }

    public void setLeaseFee(BigDecimal leaseFee) {
        this.leaseFee = leaseFee;
    }

    /*
     * *** Methods ***
     */

    // Expected ending value = 50% of MSRP
    public BigDecimal calculateExpectedEndingValue() {
        return vehicle.getPrice()
                .multiply(new BigDecimal("0.50"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    // Lease fee = 7% of price
    public BigDecimal calculateLeaseFee() {
        return vehicle.getPrice()
                .multiply(new BigDecimal("0.07"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal getTotalPrice() {
        return getMonthlyPayment()
                .multiply(new BigDecimal(TERM))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal getMonthlyPayment() {

        BigDecimal price = vehicle.getPrice();

        // Rate = 4% annual → monthly = 0.04 / 12
        BigDecimal monthlyRate = new BigDecimal("0.04")
                .divide(new BigDecimal("12"), 10, RoundingMode.HALF_UP);

        // Base amount = (price - expectedEndingValue) + leaseFee
        BigDecimal baseAmount = price
                .subtract(expectedEndingValue)
                .add(leaseFee);

        // Formula: (P * r) / (1 - (1 + r)^-n)

        BigDecimal numerator = baseAmount.multiply(monthlyRate);

        BigDecimal denominator = BigDecimal.ONE.subtract(
                BigDecimal.ONE.add(monthlyRate).pow(-TERM, java.math.MathContext.DECIMAL128)
        );

        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return "LeaseContract{" +
                "expectedEndingValue=" + expectedEndingValue +
                ", leaseFee=" + leaseFee +
                ", monthlyPayment=" + getMonthlyPayment() +
                ", totalPrice=" + getTotalPrice() +
                '}';
    }
}
