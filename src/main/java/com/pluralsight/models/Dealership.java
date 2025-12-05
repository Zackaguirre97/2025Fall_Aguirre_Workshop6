package com.pluralsight.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/*
* Dealership contains the following fields: name, address, and phone number.
* Dealership contains a list of all the vehicles on its lot (vehicles in the file).
* Dealership MUST be created with all fields aside from the list of vehicles.
* Dealership can return multiple filtered lists based on different search conditions.
* Dealership can return a list of all its vehicles.
* Dealership can ADD and REMOVE vehicles to and from the list of vehicles.
*/
public class Dealership {
    /*
     * *** Props ***
     */
    private String name;
    private String address;
    private String phone;
    // List property
    private List<Vehicle> vehicleList;

    /*
     * *** Const ***
     */
    public Dealership(String name, String address, String phone) {
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.vehicleList  = new ArrayList<>();
    }

    /*
     * *** Getters/Setters ***
     */
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<Vehicle> getVehicleList() {
        return vehicleList;
    }

    /*
     * *** Methods ***
     */
    // Return a list of vehicles filtered by min and max price.
    public List<Vehicle> getVehiclesByPrice(BigDecimal min, BigDecimal max) {
        // List to be filled with only the filtered vehicles and then returned.
        List<Vehicle> filteredVehicleList = new ArrayList<>();
        // Loop through all vehicles and add the relevant ones to the return list.
        for(Vehicle vehicle : vehicleList) {
            BigDecimal price = vehicle.getPrice();
            if(price.compareTo(min) > 0 && price.compareTo(max) < 0) {
                filteredVehicleList.add(vehicle);
            }
        }
        // Return the filtered list of vehicles.
        return filteredVehicleList;
    }

    // Return a list of vehicles filtered by vehicle make and model.
    public List<Vehicle> getVehiclesByMakeModel(String make, String model) {
        // List to be filled with only the filtered vehicles and then returned.
        List<Vehicle> filteredVehicleList = new ArrayList<>();
        // Loop through all vehicles and add the relevant ones to the return list.
        for(Vehicle vehicle : vehicleList) {
            if(vehicle.getMake().toUpperCase().contains(make.toUpperCase()) && vehicle.getModel().toUpperCase().contains(model.toUpperCase())) {
                filteredVehicleList.add(vehicle);
            }
        }
        // Return the filtered list of vehicles.
        return filteredVehicleList;
    }

    // Return a list of vehicles filtered by min and max year.
    public List<Vehicle> getVehiclesByYear(int min, int max) {
        // List to be filled with only the filtered vehicles and then returned.
        List<Vehicle> filteredVehicleList = new ArrayList<>();
        // Loop through all vehicles and add the relevant ones to the return list.
        for(Vehicle vehicle : vehicleList) {
            if(Integer.parseInt(vehicle.getYear()) > min && Integer.parseInt(vehicle.getYear()) < max) {
                filteredVehicleList.add(vehicle);
            }
        }
        // Return the filtered list of vehicles.
        return filteredVehicleList;
    }

    // Return a list of vehicles filtered by vehicle color.
    public List<Vehicle> getVehiclesByColor(String color) {
        // List to be filled with only the filtered vehicles and then returned.
        List<Vehicle> filteredVehicleList = new ArrayList<>();
        // Loop through all vehicles and add the relevant ones to the return list.
        for(Vehicle vehicle : vehicleList) {
            if(vehicle.getColor().toUpperCase().contains(color.toUpperCase())) {
                filteredVehicleList.add(vehicle);
            }
        }
        // Return the filtered list of vehicles.
        return filteredVehicleList;
    }

    // Return a list of vehicles filtered by minimum and maximum mileage.
    public List<Vehicle> getVehiclesByMileage(int min, int max) {
        // List to be filled with only the filtered vehicles and then returned.
        List<Vehicle> filteredVehicleList = new ArrayList<>();
        // Loop through all vehicles and add the relevant ones to the return list.
        for(Vehicle vehicle : vehicleList) {
            if(vehicle.getOdometer() > min && vehicle.getOdometer() < max) {
                filteredVehicleList.add(vehicle);
            }
        }
        // Return the filtered list of vehicles.
        return filteredVehicleList;
    }

    // Return a list of vehicles filtered by vehicle type.
    public List<Vehicle> getVehiclesByType(String type) {
        // List to be filled with only the filtered vehicles and then returned.
        List<Vehicle> filteredVehicleList = new ArrayList<>();
        // Loop through all vehicles and add the relevant ones to the return list.
        for(Vehicle vehicle : vehicleList) {
            if(vehicle.getVehicleType().toUpperCase().contains(type.toUpperCase())) {
                filteredVehicleList.add(vehicle);
            }
        }
        // Return the filtered list of vehicles.
        return filteredVehicleList;
    }

    // Return a list of vehicles matching the passed vin.
    public Vehicle getVehicleByVin(String vin) {
        Vehicle returnVehicle = null;
        // Loop through all vehicles and add the relevant ones to the return list.
        for(Vehicle vehicle : vehicleList) {
            if(vehicle.getVin().equals(vin)) {
                returnVehicle = vehicle;
                break;
            }
        }
        // Return the filtered list of vehicles.
        return returnVehicle;
    }

    // Return a list of all vehicles.
    public List<Vehicle> getAllVehicles() {
        return vehicleList;
    }

    // Add a vehicle to the list.
    public void addVehicle(Vehicle vehicle) {
        this.vehicleList.add(vehicle);
    }

    // Remove a vehicle from the list of vehicles.
    public void removeVehicle(Vehicle vehicle) {
        this.vehicleList.remove(vehicle);
    }
}
