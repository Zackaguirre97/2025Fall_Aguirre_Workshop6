package com.pluralsight.dao;

import com.pluralsight.models.InventoryItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAO {

    private final String dbUrl;
    private final String dbUser;
    private final String dbPass;

    public InventoryDAO(String dbUrl, String dbUser, String dbPass) {
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPass = dbPass;
    }

    // ---------------------------------------------------------
    // Add a vehicle to a dealership's inventory
    // ---------------------------------------------------------
    public boolean addVehicleToInventory(int dealershipId, String vin) {
        String sql = "INSERT INTO Inventory (dealership_id, vin) VALUES (?, ?)";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, dealershipId);
            ps.setString(2, vin);

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Error adding vehicle to inventory: " + e.getMessage());
            return false;
        }
    }

    // ---------------------------------------------------------
    // Remove a vehicle from inventory
    // ---------------------------------------------------------
    public boolean removeVehicleFromInventory(int dealershipId, String vin) {
        String sql = "DELETE FROM Inventory WHERE dealership_id = ? AND vin = ?";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, dealershipId);
            ps.setString(2, vin);

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Error removing vehicle from inventory: " + e.getMessage());
            return false;
        }
    }

    // ---------------------------------------------------------
    // Check if a dealership currently has a specific vehicle
    // ---------------------------------------------------------
    public boolean isVehicleInInventory(int dealershipId, String vin) {
        String sql = "SELECT 1 FROM Inventory WHERE dealership_id = ? AND vin = ?";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, dealershipId);
            ps.setString(2, vin);

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            System.out.println("Error checking inventory: " + e.getMessage());
            return false;
        }
    }

    public List<InventoryItem> getInventory() {
        List<InventoryItem> list = new ArrayList<>();

        String sql = "SELECT * FROM inventory";  // adjust column names if needed

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                InventoryItem item = mapResultSetToInventoryItem(rs);
                list.add(item);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }


    // ---------------------------------------------------------
    // Get ALL VINs in a dealership’s inventory
    // ---------------------------------------------------------
    public List<String> getInventoryByDealership(int dealershipId) {
        List<String> vins = new ArrayList<>();
        String sql = "SELECT vin FROM Inventory WHERE dealership_id = ?";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, dealershipId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vins.add(rs.getString("vin"));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving inventory: " + e.getMessage());
        }

        return vins;
    }

    private InventoryItem mapResultSetToInventoryItem(ResultSet rs) throws SQLException {
        int dealershipId = rs.getInt("dealership_id");
        String vin = rs.getString("vin");

        return new InventoryItem(dealershipId, vin);
    }
}
