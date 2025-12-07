package com.pluralsight.dao;

import com.pluralsight.models.Dealership;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DealershipDAO {

    // --------------------------
    // Properties
    // --------------------------
    private final String dbUrl;
    private final String dbUser;
    private final String dbPass;

    // --------------------------
    // Constructor
    // --------------------------
    public DealershipDAO(String dbUrl, String dbUser, String dbPass) {
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPass = dbPass;
    }

    // --------------------------
    // Insert new dealership
    // --------------------------
    public void insert(Dealership dealership) {
        String sql = "INSERT INTO Dealerships (name, address, phone) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, dealership.getName());
            ps.setString(2, dealership.getAddress());
            ps.setString(3, dealership.getPhone());

            ps.executeUpdate();

            // Get auto-generated ID
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    dealership.setDealershipId(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error inserting dealership: " + e.getMessage());
        }
    }

    // --------------------------
    // Get all dealerships
    // --------------------------
    public List<Dealership> getAllDealerships() {
        List<Dealership> dealerships = new ArrayList<>();
        String sql = "SELECT * FROM Dealerships";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                dealerships.add(mapResultSetToDealership(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving dealerships: " + e.getMessage());
        }

        return dealerships;
    }

    // --------------------------
    // Get dealership by ID
    // --------------------------
    public Dealership getById(int id) {
        String sql = "SELECT * FROM Dealerships WHERE dealership_id = ?";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToDealership(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving dealership: " + e.getMessage());
        }

        return null;
    }

    // --------------------------
    // Mapper
    // --------------------------
    private Dealership mapResultSetToDealership(ResultSet rs) throws SQLException {
        int id = rs.getInt("dealership_id");
        String name = rs.getString("name");
        String address = rs.getString("address");
        String phone = rs.getString("phone");

        return new Dealership(id, name, address, phone);
    }
}
