package com.pluralsight.dao;

import com.pluralsight.contracts.SalesContract;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SalesDAO {

    /*
     * *** Props ***
     */
    private final String dbUrl;
    private final String dbUser;
    private final String dbPass;

    /*
     * *** Constructor ***
     */
    public SalesDAO(String dbUrl, String dbUser, String dbPass) {
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPass = dbPass;
    }

    /*
     * *** Insert new SalesContract ***
     */
    public void createSalesContract(SalesContract contract) {
        String sql = "INSERT INTO Sales_Contracts (" +
                "date, customer_name, customer_email, is_financed, vin, " +
                "vehicle_price, sales_tax, recording_fee, processing_fee, monthly_payment, total_price" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = java.sql.DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(contract.getDate()));
            ps.setString(2, contract.getCustomerName());
            ps.setString(3, contract.getCustomerEmail());
            ps.setBoolean(4, contract.isFinanced());
            ps.setString(5, contract.getVin());
            ps.setBigDecimal(6, contract.getVehiclePrice());
            ps.setBigDecimal(7, contract.getSalesTax());
            ps.setBigDecimal(8, contract.getRecordingFee());
            ps.setBigDecimal(9, contract.getProcessingFee());
            ps.setBigDecimal(10, contract.getMonthlyPayment());
            ps.setBigDecimal(11, contract.getTotalPrice());

            ps.executeUpdate();

        } catch (SQLException ex) {
            System.out.println("Error inserting SalesContract: " + ex.getMessage());
        }
    }

    /*
     * *** Get SalesContract by ID ***
     */
    public SalesContract getSalesContractById(int contractId) {
        String sql = "SELECT * FROM Sales_Contracts WHERE contract_id = ?";
        SalesContract contract = null;

        try (Connection conn = java.sql.DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, contractId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                contract = mapResultSetToSalesContract(rs);
            }

        } catch (SQLException ex) {
            System.out.println("Error getting SalesContract: " + ex.getMessage());
        }

        return contract;
    }

    /*
     * *** Get all SalesContracts ***
     */
    public List<SalesContract> getAllSalesContracts() {
        List<SalesContract> contracts = new ArrayList<>();
        String sql = "SELECT * FROM Sales_Contracts";

        try (Connection conn = java.sql.DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                contracts.add(mapResultSetToSalesContract(rs));
            }

        } catch (SQLException ex) {
            System.out.println("Error getting all SalesContracts: " + ex.getMessage());
        }

        return contracts;
    }

    public SalesContract findByVinCustomerDate(String vin, String customerName, LocalDate date) {
        String sql = "SELECT * FROM Sales_Contracts WHERE vin = ? AND customer_name = ? AND date = ?";
        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vin);
            ps.setString(2, customerName);
            ps.setDate(3, Date.valueOf(date));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToSalesContract(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error finding SalesContract: " + e.getMessage());
        }
        return null;
    }

    /*
     * *** Map ResultSet to SalesContract ***
     */
    private SalesContract mapResultSetToSalesContract(ResultSet rs) throws SQLException {
        int contractId = rs.getInt("sales_contract_id");
        LocalDate date = rs.getDate("date").toLocalDate();
        String customerName = rs.getString("customer_name");
        String customerEmail = rs.getString("customer_email");
        boolean isFinanced = rs.getBoolean("is_financed");
        String vin = rs.getString("vin");

        BigDecimal vehiclePrice = rs.getBigDecimal("vehicle_price");
        BigDecimal salesTax = rs.getBigDecimal("sales_tax");
        BigDecimal recordingFee = rs.getBigDecimal("recording_fee");
        BigDecimal processingFee = rs.getBigDecimal("processing_fee");
        BigDecimal monthlyPayment = rs.getBigDecimal("monthly_payment");
        BigDecimal totalPrice = rs.getBigDecimal("total_price");

        return new SalesContract(
                contractId,
                date,
                customerName,
                customerEmail,
                isFinanced,
                vin,
                vehiclePrice,
                salesTax,
                recordingFee,
                processingFee,
                monthlyPayment,
                totalPrice
        );
    }
}
