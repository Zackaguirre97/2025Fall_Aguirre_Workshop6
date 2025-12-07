package com.pluralsight.contracts;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class SalesContract extends Contract {

    /*
     * *** Properties ***
     */
    private BigDecimal vehiclePrice;
    private BigDecimal salesTax;
    private BigDecimal recordingFee;
    private BigDecimal processingFee;
    private boolean isFinanced;

    private BigDecimal monthlyPayment;
    private BigDecimal totalPrice;

    private static final BigDecimal SALES_TAX_RATE = BigDecimal.valueOf(0.05);
    private static final BigDecimal RECORDING_FEE_AMOUNT = BigDecimal.valueOf(100);
    private static final BigDecimal PROCESSING_FEE_LOW = BigDecimal.valueOf(295);
    private static final BigDecimal PROCESSING_FEE_HIGH = BigDecimal.valueOf(495);

    /*
     * Financing interest rates (converted to monthly)
     */
    private static final BigDecimal RATE_48 = BigDecimal.valueOf(0.0425)
            .divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);

    private static final BigDecimal RATE_24 = BigDecimal.valueOf(0.0525)
            .divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);

    /*
     * Constructor for creating new SalesContract (vehicle price known)
     */
    public SalesContract(int contractId,
                         LocalDate date,
                         String customerName,
                         String customerEmail,
                         boolean isFinanced,
                         String vin,
                         BigDecimal vehiclePrice) {

        super(contractId, date, customerName, customerEmail, true, vin);

        this.vehiclePrice = vehiclePrice;
        this.isFinanced = isFinanced;

        this.salesTax = calculateSalesTax();
        this.recordingFee = RECORDING_FEE_AMOUNT;
        this.processingFee = calculateProcessingFee();
    }

    /*
     * Constructor for loading an existing SalesContract (all fields known, e.g., from DB)
     */
    public SalesContract(int contractId,
                         LocalDate date,
                         String customerName,
                         String customerEmail,
                         boolean isFinanced,
                         String vin,
                         BigDecimal vehiclePrice,
                         BigDecimal salesTax,
                         BigDecimal recordingFee,
                         BigDecimal processingFee,
                         BigDecimal monthlyPayment,
                         BigDecimal totalPrice) {

        super(contractId, date, customerName, customerEmail, true, vin);

        this.vehiclePrice = vehiclePrice;
        this.isFinanced = isFinanced;
        this.salesTax = salesTax;
        this.recordingFee = recordingFee;
        this.processingFee = processingFee;

        this.setMonthlyPayment(monthlyPayment);
        this.setTotalPrice(totalPrice);
    }

    /*
     * *** Getters ***
     */
    public BigDecimal getVehiclePrice() { return vehiclePrice; }
    public BigDecimal getSalesTax() { return salesTax; }
    public BigDecimal getRecordingFee() { return recordingFee; }
    public BigDecimal getProcessingFee() { return processingFee; }
    public boolean isFinanced() { return isFinanced; }
    @Override
    public BigDecimal getMonthlyPayment() { return monthlyPayment; }
    @Override
    public BigDecimal getTotalPrice() { return totalPrice; }

    /*
     * *** Abstract setters implemented ***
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
     * *** Calculations ***
     */
    private BigDecimal calculateSalesTax() {
        return vehiclePrice
                .multiply(SALES_TAX_RATE)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateProcessingFee() {
        return (vehiclePrice.compareTo(BigDecimal.valueOf(10000)) <= 0)
                ? PROCESSING_FEE_LOW
                : PROCESSING_FEE_HIGH;
    }

    public BigDecimal getMonthlyPaymentCalculated() {
        if (!isFinanced) return BigDecimal.ZERO;

        boolean over10k = vehiclePrice.compareTo(BigDecimal.valueOf(10000)) >= 0;
        int term = over10k ? 48 : 24;
        BigDecimal rate = over10k ? RATE_48 : RATE_24;

        BigDecimal subtotal = vehiclePrice
                .add(salesTax)
                .add(recordingFee)
                .add(processingFee);

        BigDecimal numerator = subtotal.multiply(rate);
        BigDecimal denominator = BigDecimal.ONE.subtract(
                BigDecimal.ONE.add(rate).pow(-term, mathContext())
        );

        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotalPriceCalculated() {
        BigDecimal subtotal = vehiclePrice
                .add(salesTax)
                .add(recordingFee)
                .add(processingFee);

        if (isFinanced) {
            boolean over10k = vehiclePrice.compareTo(BigDecimal.valueOf(10000)) >= 0;
            int term = over10k ? 48 : 24;

            return getMonthlyPaymentCalculated()
                    .multiply(BigDecimal.valueOf(term))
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
                "vehiclePrice=" + vehiclePrice +
                ", salesTax=" + salesTax +
                ", recordingFee=" + recordingFee +
                ", processingFee=" + processingFee +
                ", isFinanced=" + isFinanced +
                ", monthlyPayment=" + monthlyPayment +
                ", totalPrice=" + totalPrice +
                '}';
    }
}

