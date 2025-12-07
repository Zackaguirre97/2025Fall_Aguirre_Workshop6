package com.pluralsight.dao;

import com.pluralsight.models.Vehicle;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VehicleDAO {
    /*
     * *** Props ***
     */
    private final String dbUrl;
    private final String dbUser;
    private final String dbPass;

    /*
     * *** Const ***
     */
    public VehicleDAO(String dbUrl, String dbUser, String dbPass) {
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPass = dbPass;
    }

    /*
     * *** Methods ***
     */

    // Get all vehicles
    public List<Vehicle> getAllVehicles() {
        List<Vehicle> vehicles = new ArrayList<>();
        String sqlQuery = "SELECT * FROM Vehicles";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass)) {
            PreparedStatement ps = conn.prepareStatement(sqlQuery);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                vehicles.add(mapResultSetToVehicle(rs));
            }

        } catch (SQLException ex) {
            System.out.println(ex.getMessage());
        }

        return vehicles;
    }

    // Get all vehicles
    public List<Vehicle> getAllAvailableVehicles() {
        List<Vehicle> vehicles = new ArrayList<>();
        String sqlQuery = "SELECT * FROM Vehicles WHERE sold = 0";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass)) {
            PreparedStatement ps = conn.prepareStatement(sqlQuery);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                vehicles.add(mapResultSetToVehicle(rs));
            }

        } catch (SQLException ex) {
            System.out.println(ex.getMessage());
        }

        return vehicles;
    }

    // Get a vehicle by VIN
    public Optional<Vehicle> getVehicleByVin(String vin) {
        String sqlQuery = "SELECT * FROM Vehicles WHERE vin = ?";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass)) {
            PreparedStatement ps = conn.prepareStatement(sqlQuery);
            ps.setString(1, vin);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSetToVehicle(rs));
            }

        } catch (SQLException ex) {
            System.out.println(ex.getMessage());
        }

        return Optional.empty();
    }

    // 1. Get vehicles by price range
    public List<Vehicle> getVehiclesByPrice(BigDecimal min, BigDecimal max) {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM Vehicles WHERE price BETWEEN ? AND ?";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBigDecimal(1, min);
            ps.setBigDecimal(2, max);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                vehicles.add(mapResultSetToVehicle(rs));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return vehicles;
    }

    // 2. Get vehicles by make and model
    public List<Vehicle> getVehiclesByMakeModel(String make, String model) {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM Vehicles WHERE UPPER(make) LIKE UPPER(?) AND UPPER(model) LIKE UPPER(?)";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + make + "%");
            ps.setString(2, "%" + model + "%");

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                vehicles.add(mapResultSetToVehicle(rs));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return vehicles;
    }

    // 3. Get vehicles by year range
    public List<Vehicle> getVehiclesByYear(int min, int max) {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM Vehicles WHERE CAST(year AS UNSIGNED) BETWEEN ? AND ?";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, min);
            ps.setInt(2, max);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                vehicles.add(mapResultSetToVehicle(rs));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return vehicles;
    }

    // 4. Get vehicles by color
    public List<Vehicle> getVehiclesByColor(String color) {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM Vehicles WHERE UPPER(color) LIKE UPPER(?)";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + color + "%");

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                vehicles.add(mapResultSetToVehicle(rs));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return vehicles;
    }

    // 5. Get vehicles by mileage range
    public List<Vehicle> getVehiclesByMileage(int min, int max) {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM Vehicles WHERE odometer BETWEEN ? AND ?";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, min);
            ps.setInt(2, max);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                vehicles.add(mapResultSetToVehicle(rs));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return vehicles;
    }

    // 6. Get vehicles by type
    public List<Vehicle> getVehiclesByType(String type) {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM Vehicles WHERE UPPER(vehicle_type) LIKE UPPER(?)";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + type + "%");

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                vehicles.add(mapResultSetToVehicle(rs));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return vehicles;
    }

    // Create a new vehicle
    public Vehicle createVehicle(Vehicle vehicle) {
        String sqlQuery = "INSERT INTO Vehicles(vin, year, make, model, vehicle_type, color, odometer, price, sold) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass)) {
            PreparedStatement ps = conn.prepareStatement(sqlQuery);
            ps.setString(1, vehicle.getVin());
            ps.setString(2, vehicle.getYear());
            ps.setString(3, vehicle.getMake());
            ps.setString(4, vehicle.getModel());
            ps.setString(5, vehicle.getVehicleType());
            ps.setString(6, vehicle.getColor());
            ps.setInt(7, vehicle.getOdometer());
            ps.setBigDecimal(8, vehicle.getPrice());
            ps.setBoolean(9, false); // default sold = false

            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return vehicle;
    }

    // Update vehicle details
    public boolean updateVehicle(String vin, String year, String make, String model,
                                 String vehicleType, String color, int odometer,
                                 BigDecimal price) {
        String sqlQuery = """
        UPDATE Vehicles
        SET year = ?, make = ?, model = ?, vehicle_type = ?, color = ?, odometer = ?, price = ?
        WHERE vin = ?""";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sqlQuery)) {

            ps.setString(1, year);
            ps.setString(2, make);
            ps.setString(3, model);
            ps.setString(4, vehicleType);
            ps.setString(5, color);
            ps.setInt(6, odometer);
            ps.setBigDecimal(7, price);
            ps.setString(8, vin);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("UPDATE ERROR: " + e.getMessage());
            return false;
        }
    }

    // Delete vehicle by VIN
    public void deleteVehicle(String vin) {
        String sqlQuery = "DELETE FROM Vehicles WHERE vin = ?";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass)) {
            PreparedStatement ps = conn.prepareStatement(sqlQuery);
            ps.setString(1, vin);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void markVehicleSold(String vin) throws SQLException {
        String sqlQuery = "UPDATE Vehicles SET sold = 1 WHERE vin = ?";
        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass)) {
            PreparedStatement ps = conn.prepareStatement(sqlQuery);
            ps.setString(1, vin);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    /*
     * *** Helper ***
     */
    private Vehicle mapResultSetToVehicle(ResultSet rs) throws SQLException {
        return new Vehicle(
                rs.getString("vin"),
                rs.getString("year"),
                rs.getString("make"),
                rs.getString("model"),
                rs.getString("vehicle_type"),
                rs.getString("color"),
                rs.getInt("odometer"),
                rs.getBigDecimal("price"),
                rs.getBoolean("sold")
        );
    }
}
