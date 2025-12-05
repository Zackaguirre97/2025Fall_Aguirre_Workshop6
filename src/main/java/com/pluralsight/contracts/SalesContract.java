package com.pluralsight.contracts;

import com.pluralsight.models.Vehicle;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class SalesContract extends Contract {

    /*
     * *** Properties ***
     */
    private BigDecimal salesTax;
    private BigDecimal recordingFee;
    private BigDecimal processingFee;
    private boolean isFinanced;

    private static final BigDecimal SALES_TAX_RATE = BigDecimal.valueOf(0.05);
    private static final BigDecimal RECORDING_FEE_AMOUNT = BigDecimal.valueOf(100);
    private static final BigDecimal PROCESSING_FEE_LOW = BigDecimal.valueOf(295);
    private static final BigDecimal PROCESSING_FEE_HIGH = BigDecimal.valueOf(495);

    /*
     * Financing interest rates
     */
    private static final BigDecimal RATE_48 = BigDecimal.valueOf(0.0425).divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);
    private static final BigDecimal RATE_24 = BigDecimal.valueOf(0.0525).divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);

    /*
     * *** Constructor ***
     */
    public SalesContract(String date,
                         String customerName,
                         String customerEmail,
                         boolean isFinanced,
                         Vehicle vehicle) {

        super(date, customerName, customerEmail, true, vehicle);

        this.salesTax = calculateSalesTax();
        this.recordingFee = RECORDING_FEE_AMOUNT;
        this.isFinanced = isFinanced;
        this.processingFee = calculateProcessingFee();
    }

    /*
     * *** Getters ***
     */
    public BigDecimal getSalesTax() { return salesTax; }
    public BigDecimal getRecordingFee() { return recordingFee; }
    public BigDecimal getProcessingFee() { return processingFee; }
    public boolean isFinanced() { return isFinanced; }

    /*
     * *** Calculations ***
     */
    private BigDecimal calculateSalesTax() {
        return vehicle.getPrice().multiply(SALES_TAX_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateProcessingFee() {
        return (vehicle.getPrice().compareTo(BigDecimal.valueOf(10000)) <= 0)
                ? PROCESSING_FEE_LOW
                : PROCESSING_FEE_HIGH;
    }

    /*
     * *** Monthly Payment ***
     */
    @Override
    public BigDecimal getMonthlyPayment() {
        if (!isFinanced) return BigDecimal.ZERO;

        BigDecimal basePrice = vehicle.getPrice();
        boolean over10k = basePrice.compareTo(BigDecimal.valueOf(10000)) >= 0;

        int term = over10k ? 48 : 24;
        BigDecimal rate = over10k ? RATE_48 : RATE_24;

        // Subtotal used for financed amount: includes taxes + fees
        BigDecimal subtotal = basePrice
                .add(salesTax)
                .add(recordingFee)
                .add(processingFee);

        // Formula: (P * r) / (1 - (1 + r)^-n)
        BigDecimal numerator = subtotal.multiply(rate);

        BigDecimal denominator = BigDecimal.ONE.subtract(
                BigDecimal.ONE.add(rate).pow(-term, mathContext())
        );

        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }

    /*
     * *** Total Price ***
     */
    @Override
    public BigDecimal getTotalPrice() {
        BigDecimal basePrice = vehicle.getPrice();

        BigDecimal subtotal = basePrice
                .add(salesTax)
                .add(recordingFee)
                .add(processingFee);

        if (isFinanced) {
            boolean over10k = basePrice.compareTo(BigDecimal.valueOf(10000)) >= 0;
            int term = over10k ? 48 : 24;
            return getMonthlyPayment().multiply(BigDecimal.valueOf(term))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }

    /*
     * Used for pow() negative exponent precision
     */
    private static java.math.MathContext mathContext() {
        return new java.math.MathContext(12, RoundingMode.HALF_UP);
    }

    /*
     * *** toString ***
     */
    @Override
    public String toString() {
        return "SalesContract{" +
                "salesTax=" + salesTax +
                ", recordingFee=" + recordingFee +
                ", processingFee=" + processingFee +
                ", isFinanced=" + isFinanced +
                ", monthlyPayment=" + getMonthlyPayment() +
                ", totalPrice=" + getTotalPrice() +
                '}';
    }
}

