package com.pluralsight.dao;

import com.pluralsight.contracts.LeaseContract;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LeaseDAO {

    /*
     * *** Props ***
     */
    private final String dbUrl;
    private final String dbUser;
    private final String dbPass;

    /*
     * *** Constructor ***
     */
    public LeaseDAO(String dbUrl, String dbUser, String dbPass) {
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPass = dbPass;
    }

    /*
     * *** Insert new LeaseContract ***
     */
    public void insertLeaseContract(LeaseContract contract) {
        String sql = "INSERT INTO Lease_Contracts (" +
                "date, customer_name, customer_email, vin, vehicle_price," +
                "expected_ending_value, lease_fee, monthly_payment, total_price" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = java.sql.DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(contract.getDate()));
            ps.setString(2, contract.getCustomerName());
            ps.setString(3, contract.getCustomerEmail());
            ps.setString(4, contract.getVin());
            ps.setBigDecimal(5, contract.getVehiclePrice());
            ps.setBigDecimal(6, contract.getExpectedEndingValue());
            ps.setBigDecimal(7, contract.getLeaseFee());
            ps.setBigDecimal(8, contract.getMonthlyPayment());
            ps.setBigDecimal(9, contract.getTotalPrice());

            ps.executeUpdate();

        } catch (SQLException ex) {
            System.out.println("Error inserting LeaseContract: " + ex.getMessage());
        }
    }

    /*
     * *** Get LeaseContract by ID ***
     */
    public LeaseContract getLeaseContractById(int contractId) {
        String sql = "SELECT * FROM Lease_Contracts WHERE contract_id = ?";
        LeaseContract contract = null;

        try (Connection conn = java.sql.DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, contractId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                contract = mapResultSetToLeaseContract(rs);
            }

        } catch (SQLException ex) {
            System.out.println("Error getting LeaseContract: " + ex.getMessage());
        }

        return contract;
    }

    /*
     * *** Get all LeaseContracts ***
     */
    public List<LeaseContract> getAllLeaseContracts() {
        List<LeaseContract> contracts = new ArrayList<>();
        String sql = "SELECT * FROM Lease_Contracts";

        try (Connection conn = java.sql.DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                contracts.add(mapResultSetToLeaseContract(rs));
            }

        } catch (SQLException ex) {
            System.out.println("Error getting all LeaseContracts: " + ex.getMessage());
        }

        return contracts;
    }

    public LeaseContract findByVinCustomerDate(String vin, String customerName, LocalDate date) {
        String sql = "SELECT * FROM Lease_Contracts WHERE vin = ? AND customer_name = ? AND date = ?";
        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vin);
            ps.setString(2, customerName);
            ps.setDate(3, Date.valueOf(date));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToLeaseContract(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error finding SalesContract: " + e.getMessage());
        }
        return null;
    }

    /*
     * *** Map ResultSet to LeaseContract ***
     */
    private LeaseContract mapResultSetToLeaseContract(ResultSet rs) throws SQLException {
        int contractId = rs.getInt("lease_contract_id");
        LocalDate date = rs.getDate("date").toLocalDate();
        String customerName = rs.getString("customer_name");
        String customerEmail = rs.getString("customer_email");
        String vin = rs.getString("vin");

        BigDecimal expectedEndingValue = rs.getBigDecimal("expected_ending_value");
        BigDecimal leaseFee = rs.getBigDecimal("lease_fee");
        BigDecimal monthlyPayment = rs.getBigDecimal("monthly_payment");
        BigDecimal totalPrice = rs.getBigDecimal("total_price");

        // Use the constructor for existing contracts
        return new LeaseContract(
                contractId,
                date,
                customerName,
                customerEmail,
                vin,
                expectedEndingValue,
                leaseFee,
                monthlyPayment,
                totalPrice
        );
    }
}
