package com.pluralsight.ui;

import com.pluralsight.contracts.Contract;
import com.pluralsight.contracts.LeaseContract;
import com.pluralsight.contracts.SalesContract;
import com.pluralsight.dao.*;
import com.pluralsight.models.Dealership;
import com.pluralsight.models.InventoryItem;
import com.pluralsight.models.Vehicle;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/*
* UserInterface contains the following fields:
* - Dealership
* UserInterface contains the following methods:
* - display()
* - processGetByPriceRequest()
* - processGetByMakeModelRequest()
* - processGetByYearRequest()
* - processGetByColorRequest()
* - processGetByMileageRequest()
* - processGetByVehicleTypeRequest()
* - processGetAllVehiclesRequest()
* - processAddVehicleRequest()
* - processRemoveVehicleRequest()
* - processSaleRequest()
* - processLeaseRequest()
* - processReturnVehicleRequest()
* - displayVehicles()
* - isInteger()
* - isDouble()
* UserInterface handles user interactions and executing the requested processes.
*/
public class UserInterface {
    /*
     * *** Props ***
     */
    private final String dbUrl;
    private final String dbUser;
    private final String dbPass;
    private Dealership dealership;
    private DealershipDAO dealershipDAO;
    private VehicleDAO vehicleDAO;
    private SalesDAO salesDAO;
    private LeaseDAO leaseDAO;
    private InventoryDAO inventoryDAO;
    private static Scanner sc = new Scanner(System.in);

    /*
     * *** Const ***
     * */
    // No args
    public UserInterface(String dbUrl, String dbUser, String dbPass) {
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPass = dbPass;
    }

    /*
     * *** Methods ***
     * */
    // *** Public ***
    // Display/Handle the main menu
    public void display() throws SQLException {
        // Initialize any necessary objects
        init();

        // Start the main menu loop
        mainMenu();

        // Close Scanner when program exits
        sc.close();
    }


    // *** Private ***
    // Handle initializing the Dealership
    private void init() {
        this.dealershipDAO = new DealershipDAO(dbUrl, dbUser, dbPass);
        this.vehicleDAO = new VehicleDAO(dbUrl, dbUser, dbPass);
        this.salesDAO = new SalesDAO(dbUrl, dbUser, dbPass);
        this.leaseDAO = new LeaseDAO(dbUrl, dbUser, dbPass);
        this.inventoryDAO = new InventoryDAO(dbUrl, dbUser, dbPass);
        this.dealership = new Dealership(1,"Elite Motors – Beverly Hills", "123 Rodeo Drive, Beverly Hills, CA 90210", "3105550182");
    }

    // Print the main menu to the console
    private void mainMenu() throws SQLException {
        while (true) {
            System.out.println("========= MAIN MENU =========");
            System.out.println("1. Customer Menu");
            System.out.println("2. Dealer Menu");
            System.out.println("99. Quit");

            System.out.print("Select an option: ");
            String input = sc.nextLine().trim();

            switch (input) {
                case "1" -> customerMenu();
                case "2" -> dealerMenu();
                case "99" -> {
                    System.out.println("Exiting program...");
                    return;
                }
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }

    // Displays all VEHICLE search options available to both CUSTOMERS & DEALERS
    private void customerMenu() {
        while (true) {
            System.out.println("========= CUSTOMER MENU =========");
            System.out.println("1. Find vehicles within a price range");
            System.out.println("2. Find vehicles by make / model");
            System.out.println("3. Find vehicles by year range");
            System.out.println("4. Find vehicles by color");
            System.out.println("5. Find vehicles by mileage range");
            System.out.println("6. Find vehicles by type (car / truck / SUV / van)");
            System.out.println("7. List ALL vehicles");
            System.out.println("8. List ALL available vehicles");
            System.out.println("99. Back");

            System.out.print("Select an option: ");
            String input = sc.nextLine().trim();

            switch (input) {
                case "1" -> processGetByPriceRequest();
                case "2" -> processGetByMakeModelRequest();
                case "3" -> processGetByYearRequest();
                case "4" -> processGetByColorRequest();
                case "5" -> processGetByMileageRequest();
                case "6" -> processGetByVehicleTypeRequest();
                case "7" -> processGetAllVehiclesRequest();
                case "8" -> processGetAllAvailableVehiclesRequest();
                case "99" -> {
                    System.out.println("Returning to Main Menu...");
                    return;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }

            System.out.println(); // spacing between iterations
        }
    }

    // Displays all sub-menus available to the DEALERS
    private void dealerMenu() throws SQLException {
        while (true) {
            System.out.println("========= DEALER MENU =========");
            System.out.println("1. Vehicles");
            System.out.println("2. Contracts");
            System.out.println("3. Inventory");
            System.out.println("4. Dealerships");
            System.out.println("99. Back to Main Menu");

            System.out.print("Select an option: ");
            String input = sc.nextLine().trim();

            switch (input) {
                case "1" -> vehiclesMenu();  // CRUD operations
                case "2" -> contractsMenu(); // create/search/terminate contracts
                case "3" -> inventoryMenu(); // add/remove/search inventory
                case "4" -> dealershipsMenu(); // search/view dealerships
                case "99" -> {
                    System.out.println("Returning to Main Menu...");
                    return;
                }
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }

    // Displays all available options to do with the VEHICLE table
    private void vehiclesMenu() {
        while (true) {
            System.out.println("========= VEHICLES MENU =========");
            System.out.println("1. View ALL Vehicles");
            System.out.println("2. View ALL Available Vehicles");
            System.out.println("3. Add Vehicle");
            System.out.println("4. Update Vehicle");
            System.out.println("5. Remove Vehicle");
            System.out.println("99. Back");

            System.out.print("Select an option: ");
            String input = sc.nextLine().trim();

            switch (input) {
                case "1" -> processGetAllVehiclesRequest();
                case "2" -> processGetAllAvailableVehiclesRequest();
                case "3" -> processAddVehicleRequest();
                case "4" -> processUpdateVehicleRequest();   // NEW
                case "5" -> processRemoveVehicleRequest();
                case "99" -> {
                    System.out.println("Returning...");
                    return;
                }
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }

    // Displays all available options to do with the CONTRACTS (SALES & LEASE) tables
    private void contractsMenu() throws SQLException {
        while (true) {
            System.out.println("========= CONTRACTS MENU =========");
            System.out.println("1. New Sales Contract");
            System.out.println("2. New Lease Contract");
            System.out.println("3. Return Vehicle");
            System.out.println("4. View SALES Contracts");
            System.out.println("5. View LEASE Contracts");
            System.out.println("99. Back");

            System.out.print("Select an option: ");
            String input = sc.nextLine().trim();

            switch (input) {
                case "1" -> processSaleRequest();
                case "2" -> processLeaseRequest();
                case "3" -> processReturnVehicleRequest();
                case "4" -> processViewAllSalesContracts();
                case "5" -> processViewAllLeaseContracts();
                case "99" -> {
                    System.out.println("Returning...");
                    return;
                }
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }

    // Displays all available options to do with the INVENTORY table
    private void inventoryMenu() {
        while (true) {
            System.out.println("========= INVENTORY MENU =========");
            System.out.println("1. View Inventory");
            System.out.println("2. Add Vehicle to Inventory");
            System.out.println("3. Remove Vehicle from Inventory");
            System.out.println("99. Back");

            System.out.print("Select an option: ");
            String input = sc.nextLine().trim();

            switch (input) {
                case "1" -> processViewInventoryRequest(); // optional method to display inventory
                case "2" -> processAddVehicleToInventoryRequest();
                case "3" -> processRemoveVehicleFromInventoryRequest();
                case "99" -> {
                    System.out.println("Returning...");
                    return;
                }
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }

    // Displays all available options to do with the DEALERSHIP table
    private void dealershipsMenu() {
        while (true) {
            System.out.println("========= DEALERSHIPS MENU =========");
            System.out.println("1. View Dealerships");
            System.out.println("99. Back");

            System.out.print("Select an option: ");
            String input = sc.nextLine().trim();

            switch (input) {
                case "1" -> processViewAllDealershipsRequest();
                case "99" -> {
                    System.out.println("Returning...");
                    return;
                }
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }

    // Handle the user requests to get a list of vehicles by price range
    private void processGetByPriceRequest() {
        BigDecimal min;
        BigDecimal max;

        // --- Get minimum price ---
        while (true) {
            System.out.print("Enter the minimum price (or 'X' to go back): ");
            String input = sc.nextLine();
            if (input == null || input.trim().isEmpty()) continue;
            input = input.trim();

            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }

            if (isBigDecimal(input)) {
                min = new BigDecimal(input);

                if (min.compareTo(new BigDecimal("50000")) <= 0) {
                    System.out.println("ERROR: Please enter a value greater than $50,000!");
                    continue;
                }
                if (min.compareTo(new BigDecimal("5000000")) >= 0) {
                    System.out.println("ERROR: Minimum must be less than $5,000,000!");
                    continue;
                }
                break; // Valid min
            } else {
                System.out.println("ERROR: Please enter a valid number (e.g. 100000 or 249999.99)!");
            }
        }

        // --- Get maximum price ---
        while (true) {
            System.out.print("Enter the maximum price (or 'X' to go back): ");
            String input = sc.nextLine();
            if (input == null || input.trim().isEmpty()) continue;
            input = input.trim();

            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }

            if (isBigDecimal(input)) {
                max = new BigDecimal(input);

                if (max.compareTo(min) <= 0) {
                    System.out.println("ERROR: Maximum must be greater than minimum!");
                    continue;
                }
                if (max.compareTo(new BigDecimal("5000000")) >= 0) {
                    System.out.println("ERROR: Maximum must be less than $5,000,000!");
                    continue;
                }
                break; // Valid max
            } else {
                System.out.println("ERROR: Please enter a valid number (e.g. 100000 or 249999.99)!");
            }
        }

        // --- Display results ---
        List<Vehicle> results = vehicleDAO.getVehiclesByPrice(min, max);

        if (results.isEmpty()) {
            System.out.println("No vehicles found in that price range.");
        } else {
            System.out.printf("Vehicles between $%,.2f and $%,.2f:%n",
                    min, max);
            displayVehicles(results);
        }
    }

    // Handle the user requests to get a list of vehicles by make & model
    private void processGetByMakeModelRequest() {
        // Method variables
        String make;
        String model;
        while (true) {
            System.out.print("Enter the make (e.g. 'Porsche', 'Ferrari', 'Nissan', etc. OR 'X' to go back): ");
            String input = sc.nextLine();
            if (input == null || input.trim().isEmpty()) continue;
            input = input.trim();

            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            make = input;
            break;
        }

        while (true) {
            System.out.print("Enter the model (e.g. 'Portofino', 'M8 Competition', 'Huracán EVO', etc. OR 'X' to go back): ");
            String input = sc.nextLine();
            if (input == null || input.trim().isEmpty()) continue;
            input = input.trim();

            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            model = input;
            break;
        }

        // --- Display results ---
        List<Vehicle> results = vehicleDAO.getVehiclesByMakeModel(make, model);
        if (results.isEmpty()) {
            System.out.println("No vehicles found with that make and model.");
        } else {
            System.out.printf("Vehicles matching %s %s:%n", make, model);
            displayVehicles(results);
        }
    }

    // Handle the user requests to get a list of vehicles by year range
    private void processGetByYearRequest() {
        int min;
        int max;

        // --- Get minimum year ---
        while (true) {
            System.out.print("Enter the minimum year (or 'X' to go back): ");
            String input = sc.nextLine();
            if (input == null || input.trim().isEmpty()) continue;
            input = input.trim();

            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }

            if (isInteger(input)) {
                min = Integer.parseInt(input);
                if (min <= 1950) {
                    System.out.println("ERROR: Please enter a value greater than 1950!");
                    continue;
                }
                if (min >= 2026) {
                    System.out.println("ERROR: Min must be less than 2027!");
                    continue;
                }
                break; // valid min entered
            } else {
                System.out.println("ERROR: Please enter a valid number (e.g. 1990 or 2025)!");
            }
        }

        // --- Get maximum year ---
        while (true) {
            System.out.print("Enter the maximum year (or 'X' to go back): ");
            String input = sc.nextLine();
            if (input == null || input.trim().isEmpty()) continue;
            input = input.trim();

            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }

            if (isInteger(input)) {
                max = Integer.parseInt(input);
                if (max <= min) {
                    System.out.println("ERROR: Max year must be greater than min year!");
                    continue;
                }
                if (max >= 2026) {
                    System.out.println("ERROR: Max must be less than 2026!");
                    continue;
                }
                break; // valid max entered
            } else {
                System.out.println("ERROR: Please enter a valid number (e.g. 1990 or 2025)!");
            }
        }

        // --- Display results ---
        List<Vehicle> results = vehicleDAO.getVehiclesByYear(min, max);
        if (results.isEmpty()) {
            System.out.println("No vehicles found in that year range.");
        } else {
            System.out.printf("Vehicles between %d and %d:%n", min, max);
            displayVehicles(results);
        }
    }

    // Handle the user requests to get a list of vehicles by color
    private void processGetByColorRequest() {
        // Method variables
        String color;
        while (true) {
            System.out.print("Enter the color (e.g. 'Blue', 'Red', 'Black', etc. OR 'X' to go back): ");
            String input = sc.nextLine();
            if (input == null || input.trim().isEmpty()) continue;
            input = input.trim();

            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            color = input;
            break;
        }

        // --- Display results ---
        List<Vehicle> results = vehicleDAO.getVehiclesByColor(color);
        if (results.isEmpty()) {
            System.out.println("No vehicles found with that color.");
        } else {
            System.out.printf("Vehicles with a color of: %s%n", color);
            displayVehicles(results);
        }
    }

    // Handle the user requests to get a list of vehicles by mileage range
    private void processGetByMileageRequest() {
        int min;
        int max;

        // --- Get minimum year ---
        while (true) {
            System.out.print("Enter the minimum mileage (or 'X' to go back): ");
            String input = sc.nextLine();
            if (input == null || input.trim().isEmpty()) continue;
            input = input.trim();

            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }

            if (isInteger(input)) {
                min = Integer.parseInt(input);
                if (min < 1) {
                    System.out.println("ERROR: Please enter a value greater than 0!");
                    continue;
                }
                if (min > 500000) {
                    System.out.println("ERROR: Min must be less than 500000!");
                    continue;
                }
                break; // valid min entered
            } else {
                System.out.println("ERROR: Please enter a valid number (e.g. 50 or 125000)!");
            }
        }

        // --- Get maximum year ---
        while (true) {
            System.out.print("Enter the maximum mileage (or 'X' to go back): ");
            String input = sc.nextLine();
            if (input == null || input.trim().isEmpty()) continue;
            input = input.trim();

            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }

            if (isInteger(input)) {
                max = Integer.parseInt(input);
                if (max <= min) {
                    System.out.println("ERROR: Max mileage must be greater than min mileage!");
                    continue;
                }
                if (max >= 500000) {
                    System.out.println("ERROR: Max must be less than 500000!");
                    continue;
                }
                break; // valid max entered
            } else {
                System.out.println("ERROR: Please enter a valid number (e.g. 50 or 1250000)!");
            }
        }

        // --- Display results ---
        List<Vehicle> results = vehicleDAO.getVehiclesByMileage(min, max);
        if (results.isEmpty()) {
            System.out.println("No vehicles found in that mileage range.");
        } else {
            System.out.printf("Vehicles between %d and %d:%n", min, max);
            displayVehicles(results);
        }
    }

    // Handle the user requests to get a list of vehicles by vehicle type
    private void processGetByVehicleTypeRequest() {
        // Method variables
        String type;
        while (true) {
            System.out.print("Enter the type (e.g. 'Coupe', 'Sedan', 'SUV', etc. OR 'X' to go back): ");
            String input = sc.nextLine();
            if (input == null || input.trim().isEmpty()) continue;
            input = input.trim();

            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            type = input;
            break;
        }

        // --- Display results ---
        List<Vehicle> results = vehicleDAO.getVehiclesByType(type);
        if (results.isEmpty()) {
            System.out.println("No vehicles found matching that type.");
        } else {
            System.out.printf("Vehicles with a type of: %s%n", type);
            displayVehicles(results);
        }
    }

    // Handle the user requests to get a list of all vehicles
    private void processGetAllVehiclesRequest() {
        List<Vehicle> displayList = vehicleDAO.getAllVehicles();
        displayVehicles(displayList);
    }

    // Handle the user requests to get a list of all AVAILABLE vehicles
    private void processGetAllAvailableVehiclesRequest() {
        List<Vehicle> displayList = vehicleDAO.getAllAvailableVehicles();
        displayVehicles(displayList);
    }

    // Handle the user requests to add a vehicle to the list
    private void processAddVehicleRequest() {
        String vin, year, make, model, type, color;
        int odometer;
        BigDecimal price;

        // ----- VIN -----
        while (true) {
            String input = promptInput("Enter the vin (e.g., '90008', '90010', etc. OR 'X' to go back): ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (!input.isEmpty()) {
                vin = input;
                break;
            }
        }

        // ----- YEAR -----
        while (true) {
            String input = promptInput("Enter the year (e.g., '1990', '2000', '2025', etc. OR 'X' to go back): ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (!input.isEmpty()) {
                year = input;
                break;
            }
        }

        // ----- MAKE -----
        while (true) {
            String input = promptInput("Enter the make (e.g., 'Porsche', 'Ferrari', etc. OR 'X' to go back): ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (!input.isEmpty()) {
                make = input;
                break;
            }
        }

        // ----- MODEL -----
        while (true) {
            String input = promptInput("Enter the model (e.g., 'Portofino', 'Huracán EVO', etc. OR 'X' to go back): ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (!input.isEmpty()) {
                model = input;
                break;
            }
        }

        // ----- TYPE -----
        while (true) {
            String input = promptInput("Enter the type (e.g., 'Coupe', 'Sedan', etc. OR 'X' to go back): ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (!input.isEmpty()) {
                type = input;
                break;
            }
        }

        // ----- COLOR -----
        while (true) {
            String input = promptInput("Enter the color (e.g., 'Blue', 'Red', etc. OR 'X' to go back): ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (!input.isEmpty()) {
                color = input;
                break;
            }
        }

        // ----- ODOMETER -----
        while (true) {
            String input = promptInput("Enter the odometer (e.g., '50', '20000', etc. OR 'X' to go back): ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (isInteger(input)) {
                odometer = Integer.parseInt(input);
                if (odometer < 0) {
                    System.out.println("ERROR: Please enter a positive number!");
                    continue;
                }
                break;
            } else {
                System.out.println("ERROR: Please enter a valid number!");
            }
        }

        // ----- PRICE -----
        while (true) {
            String input = promptInput("Enter the price (e.g., '150000', '749999.99', etc. OR 'X' to go back): ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (isBigDecimal(input)) {
                price = new BigDecimal(input);
                if (price.compareTo(BigDecimal.ZERO) < 0) {
                    System.out.println("ERROR: Please enter a positive number!");
                    continue;
                }
                break;
            } else {
                System.out.println("ERROR: Please enter a valid number!");
            }
        }

        // ----- DEALERSHIP ID -----
        int dealershipId;
        while (true) {
            String input = promptInput("Enter the dealership ID (1-5) OR 'X' to go back: ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (isInteger(input)) {
                dealershipId = Integer.parseInt(input);
                if (dealershipId < 1 || dealershipId > 5) {
                    System.out.println("ERROR: Please enter a valid dealership ID (1-5)!");
                    continue;
                }
                break;
            } else {
                System.out.println("ERROR: Please enter a valid number!");
            }
        }

        // ----- CREATE VEHICLE -----
        Vehicle vehicleToAdd = new Vehicle(vin, year, make, model, type, color, odometer, price, false);

        System.out.println("ADDING VEHICLE TO VEHICLES TABLE...");
        vehicleDAO.createVehicle(vehicleToAdd);

        System.out.println("ADDING VEHICLE TO INVENTORY...");
        boolean inventoryAdded = inventoryDAO.addVehicleToInventory(dealershipId, vin);
        if (!inventoryAdded) {
            System.out.println("WARNING: Vehicle could not be added to inventory!");
        }

        System.out.println("PROCESS COMPLETED!");
    }

    // Handle the user requests to remove a vehicle from the list
    private void processRemoveVehicleRequest() {
        while (true) {
            // Step 1: Prompt for VIN using helper
            String vin = promptInput("Enter the VIN (e.g. '90008', '90010', etc. OR 'X' to go back): ");
            if (vin.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }

            // Step 2: Validate vehicle exists
            Optional<Vehicle> vehicleOpt = vehicleDAO.getVehicleByVin(vin);
            if (vehicleOpt.isEmpty()) {
                System.out.println("ERROR: No vehicle found matching that VIN!");
                continue;
            }

            Vehicle vehicleToRemove = vehicleOpt.get();

            // Step 3: Prompt for dealership ID using helper
            int dealershipId = -1;
            while (true) {
                String dealerInput = promptInput(
                        String.format("Enter the Dealership ID for vehicle %s (OR 'X' to go back): ", vin)
                );
                if (dealerInput.equalsIgnoreCase("X")) return;
                if (!dealerInput.matches("\\d+")) {
                    System.out.println("ERROR: Enter a valid numeric dealership ID!");
                    continue;
                }
                dealershipId = Integer.parseInt(dealerInput);

                // Step 4: Check if vehicle exists in inventory
                if (!inventoryDAO.isVehicleInInventory(dealershipId, vin)) {
                    System.out.println("ERROR: Vehicle not found in that dealership's inventory!");
                    continue;
                }
                break;
            }

            // Step 5: Remove vehicle from Inventory
            boolean removedFromInventory = inventoryDAO.removeVehicleFromInventory(dealershipId, vin);
            if (!removedFromInventory) {
                System.out.println("ERROR: Failed to remove vehicle from inventory.");
                return;
            }

            // Step 6: Remove vehicle from Vehicles table
            vehicleDAO.deleteVehicle(vin);

            System.out.printf("Vehicle %s successfully removed from dealership %d and Vehicles table.%n", vin, dealershipId);
            return;
        }
    }

    // Handles user request to create a new sales contract and remove vehicle from inventory
    private void processSaleRequest() throws SQLException {
        Optional<Vehicle> vehicleToPurchase;
        Vehicle vehicle;
        String vin;
        boolean wantFinance;
        String customerName;
        String customerEmail;
        String input;

        // Prompt for VIN
        while (true) {
            System.out.print("Enter the VIN (e.g. '90008', '90010', etc. OR 'X' to go back): ");
            input = sc.nextLine();
            if (input == null || input.trim().isEmpty()) continue;
            input = input.trim();

            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }

            vehicleToPurchase = vehicleDAO.getVehicleByVin(input);
            if (vehicleToPurchase.isEmpty()) {
                System.out.println("ERROR: No vehicle found matching that VIN!");
                continue;
            }

            vehicle = vehicleToPurchase.get();
            vin = input;
            break;
        }

        // Prompt for finance option
        while (true) {
            System.out.print("Would you like to finance the vehicle? (Y/N) or 'X' to go back: ");
            input = sc.nextLine();
            if (input == null || input.trim().isEmpty()) continue;
            input = input.trim().toUpperCase();

            switch (input) {
                case "X" -> {
                    System.out.println("GOING BACK...");
                    return;
                }
                case "Y", "N" -> wantFinance = input.equals("Y");
                default -> {
                    System.out.println("ERROR: Invalid input! Please try again.\n");
                    continue;
                }
            }
            break;
        }

        // Prompt for customer name
        while (true) {
            System.out.print("Enter the customer name (OR 'X' to go back): ");
            input = sc.nextLine();
            if (input == null || input.trim().isEmpty()) continue;
            input = input.trim();

            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }

            customerName = input;
            break;
        }

        // Prompt for customer email
        while (true) {
            System.out.print("Enter the customer email (OR 'X' to go back): ");
            input = sc.nextLine();
            if (input == null || input.trim().isEmpty()) continue;
            input = input.trim();

            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }

            customerEmail = input;
            break;
        }

        // Create SalesContract using the constructor that calculates tax/fees
        SalesContract salesContract = new SalesContract(
                0, // contractId can be handled by DB auto-increment
                LocalDate.now(),
                customerName,
                customerEmail,
                wantFinance,
                vin,
                vehicle.getPrice()
        );

        // Set calculated monthly payment and total price
        salesContract.setMonthlyPayment(salesContract.getMonthlyPaymentCalculated());
        salesContract.setTotalPrice(salesContract.getTotalPriceCalculated());

        // Save to DB via DAO
        salesDAO.createSalesContract(salesContract);

        // Remove vehicle from inventory
        inventoryDAO.removeVehicleFromInventory(dealership.getDealershipId(), vin);

        // Update the Vehicle sold column
        vehicleDAO.markVehicleSold(vin);

        System.out.println("\nSALES CONTRACT CREATED SUCCESSFULLY!\n");
    }

    // Handles user request to create a new lease contract and remove vehicle from inventory
    private void processLeaseRequest() throws SQLException {
        Optional<Vehicle> vehicleToLease;
        Vehicle vehicle;
        String vin;
        String customerName;
        String customerEmail;
        String input;

        // Prompt for VIN
        while (true) {
            System.out.print("Enter the VIN (e.g. '90008', '90010', etc. OR 'X' to go back): ");
            input = sc.nextLine();
            if (input == null || input.trim().isEmpty()) continue;
            input = input.trim();

            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }

            vehicleToLease = vehicleDAO.getVehicleByVin(input);
            if (vehicleToLease.isEmpty()) {
                System.out.println("ERROR: No vehicle found matching that VIN!");
                continue;
            }

            vehicle = vehicleToLease.get();
            vin = input;
            break;
        }

        // Prompt for customer name
        while (true) {
            System.out.print("Enter the customer name (OR 'X' to go back): ");
            input = sc.nextLine();
            if (input == null || input.trim().isEmpty()) continue;
            input = input.trim();

            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }

            customerName = input;
            break;
        }

        // Prompt for customer email
        while (true) {
            System.out.print("Enter the customer email (OR 'X' to go back): ");
            input = sc.nextLine();
            if (input == null || input.trim().isEmpty()) continue;
            input = input.trim();

            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }

            customerEmail = input;
            break;
        }

        // Create LeaseContract (calculates lease fee, expected ending value, monthly payment, total)
        LeaseContract leaseContract = new LeaseContract(
                0, // contractId, can let DB handle auto-increment
                LocalDate.now(),
                customerName,
                customerEmail,
                vin,
                vehicle.getPrice()
        );

        // Save to database via DAO
        leaseDAO.insertLeaseContract(leaseContract);

        // Remove vehicle from inventory if desired
        inventoryDAO.removeVehicleFromInventory(dealership.getDealershipId(), vin);

        // Update the Vehicle sold column
        vehicleDAO.markVehicleSold(vin);

        System.out.println("\nLEASE CONTRACT CREATED SUCCESSFULLY!\n");
    }

    // Handles user request to return a vehicle/terminate a contract
    private void processReturnVehicleRequest() {
        String vin;
        String customerName;
        String startDate;

        while (true) {

            // --------------------------
            // Prompt for contract lookup
            // --------------------------
            vin = promptInput("Enter the VIN (or 'X' to go back): ");
            if (vin == null) return;

            customerName = promptInput("Enter the customer name (or 'X' to go back): ");
            if (customerName == null) return;

            startDate = promptInput("Enter the contract START date (YYYY-MM-DD or 'X' to go back): ");
            if (startDate == null) return;

            // --------------------------
            // Look up contract
            // --------------------------
            Optional<SalesContract> salesOpt =
                    Optional.ofNullable(salesDAO.findByVinCustomerDate(vin, customerName, LocalDate.parse(startDate)));

            Optional<LeaseContract> leaseOpt =
                    Optional.ofNullable(leaseDAO.findByVinCustomerDate(vin, customerName, LocalDate.parse(startDate)));

            Contract contract = null;
            if (salesOpt.isPresent()) contract = salesOpt.get();
            if (leaseOpt.isPresent()) contract = leaseOpt.get();

            if (contract == null) {
                System.out.println("ERROR: No matching contract found!");
                continue;
            }

            // --------------------------
            // Check inventory status
            // --------------------------
            int dealershipId = dealership.getDealershipId();

            if (inventoryDAO.isVehicleInInventory(dealershipId, vin)) {
                System.out.println("ERROR: This vehicle is ALREADY in the dealership inventory!");
                continue;
            }

            // --------------------------
            // Fetch vehicle record
            // --------------------------
            Optional<Vehicle> vehicleOpt = vehicleDAO.getVehicleByVin(vin);

            if (vehicleOpt.isEmpty()) {
                System.out.println("ERROR: Vehicle record exists in contract but NOT in Vehicles table!");
                continue;
            }

            Vehicle returnedVehicle = vehicleOpt.get();

            // --------------------------
            // Re-add vehicle to inventory
            // --------------------------
            System.out.println("RETURNING VEHICLE TO DEALERSHIP...");
            boolean added = inventoryDAO.addVehicleToInventory(dealershipId, vin);

            if (!added) {
                System.out.println("ERROR: Could not add vehicle to inventory due to DB error.");
                return;
            }

            // --------------------------
            // Final confirmation message
            // --------------------------
            System.out.println("\nSUCCESS!");
            System.out.printf("Vehicle VIN %s has been returned to dealership %s.\n\n",
                    vin, dealership.getName());

            break;
        }
    }

    // Handles user request to view all SALES contracts
    private void processViewAllSalesContracts() {
        System.out.println("========= ALL SALES CONTRACTS =========");

        List<SalesContract> contracts = salesDAO.getAllSalesContracts();

        if (contracts.isEmpty()) {
            System.out.println("No sales contracts found.");
            return;
        }

        contracts.forEach(System.out::println);
    }

    // Handles user request to view all LEASE contracts
    private void processViewAllLeaseContracts() {
        System.out.println("========= ALL LEASE CONTRACTS =========");

        List<LeaseContract> contracts = leaseDAO.getAllLeaseContracts();

        if (contracts.isEmpty()) {
            System.out.println("No lease contracts found.");
            return;
        }

        contracts.forEach(System.out::println);
    }

    // Handles user request to view all INVENTORY data
    private void processViewInventoryRequest() {
        System.out.println("========= VIEW INVENTORY =========");

        List<InventoryItem> inventory = inventoryDAO.getInventory();

        if (inventory.isEmpty()) {
            System.out.println("Inventory Empty.");
            return;
        }

        inventory.forEach(System.out::println);
    }

    // Handles user request to add a vehicle to the inventory/assign to dealership
    private void processAddVehicleToInventoryRequest() {
        System.out.println("========= ADD VEHICLE TO INVENTORY =========");

        // ----- DEALERSHIP ID -----
        int dealershipId;
        while (true) {
            String input = promptInput("Enter the dealership ID (1-5) OR 'X' to go back: ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (isInteger(input)) {
                dealershipId = Integer.parseInt(input);
                if (dealershipId < 1 || dealershipId > 5) {
                    System.out.println("ERROR: Please enter a valid dealership ID (1-5)!");
                    continue;
                }
                break;
            } else {
                System.out.println("ERROR: Please enter a valid number!");
            }
        }

        String vin = promptInput("Enter VIN to add: ");

        if (inventoryDAO.isVehicleInInventory(dealershipId, vin)) {
            System.out.println("ERROR: Vehicle is already in inventory!");
            return;
        }

        boolean added = inventoryDAO.addVehicleToInventory(dealershipId, vin);

        if (added) System.out.println("Vehicle added to inventory!");
        else System.out.println("Failed to add vehicle.");
    }

    // Handles user request to remove a vehicle from the Inventory/unassign from dealership
    private void processRemoveVehicleFromInventoryRequest() {
        System.out.println("========= REMOVE VEHICLE FROM INVENTORY =========");

        // ----- DEALERSHIP ID -----
        int dealershipId;
        while (true) {
            String input = promptInput("Enter the dealership ID (1-5) OR 'X' to go back: ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (isInteger(input)) {
                dealershipId = Integer.parseInt(input);
                if (dealershipId < 1 || dealershipId > 5) {
                    System.out.println("ERROR: Please enter a valid dealership ID (1-5)!");
                    continue;
                }
                break;
            } else {
                System.out.println("ERROR: Please enter a valid number!");
            }
        }

        String vin = promptInput("Enter VIN to remove");

        if (!inventoryDAO.isVehicleInInventory(dealershipId, vin)) {
            System.out.println("ERROR: Vehicle NOT in inventory!");
            return;
        }

        boolean removed = inventoryDAO.removeVehicleFromInventory(dealershipId, vin);

        if (removed) System.out.println("Vehicle removed!");
        else System.out.println("Failed to remove vehicle.");
    }

    // Handles user request to view all DEALERSHIP data
    private void processViewAllDealershipsRequest() {
        System.out.println("========= DEALERSHIPS =========");

        List<Dealership> list = dealershipDAO.getAllDealerships();

        if (list.isEmpty()) {
            System.out.println("No dealerships found.");
            return;
        }

        list.forEach(System.out::println);
    }

    // Handles user request to update an existing VEHICLE
    private void processUpdateVehicleRequest() {
        System.out.println("========= UPDATE VEHICLE =========");

        String vin;

        // ----- VIN -----
        while (true) {
            String input = promptInput("Enter the vin (e.g., '90008', '90010', etc. OR 'X' to go back): ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (!input.isEmpty()) {
                vin = input;
                break;
            }
        }

        Optional<Vehicle> opt = vehicleDAO.getVehicleByVin(vin);
        if (opt.isEmpty()) {
            System.out.println("ERROR: No vehicle found with that VIN.");
            return;
        }

        Vehicle v = opt.get();
        System.out.println("Current Vehicle: " + v);


        String year, make, model, type, color;
        int odometer;
        BigDecimal price;

        // ----- YEAR -----
        while (true) {
            String input = promptInput("Enter the year (e.g., '1990', '2000', '2025', etc. OR 'X' to go back): ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (!input.isEmpty()) {
                year = input;
                break;
            }
        }

        // ----- MAKE -----
        while (true) {
            String input = promptInput("Enter the make (e.g., 'Porsche', 'Ferrari', etc. OR 'X' to go back): ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (!input.isEmpty()) {
                make = input;
                break;
            }
        }

        // ----- MODEL -----
        while (true) {
            String input = promptInput("Enter the model (e.g., 'Portofino', 'Huracán EVO', etc. OR 'X' to go back): ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (!input.isEmpty()) {
                model = input;
                break;
            }
        }

        // ----- TYPE -----
        while (true) {
            String input = promptInput("Enter the type (e.g., 'Coupe', 'Sedan', etc. OR 'X' to go back): ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (!input.isEmpty()) {
                type = input;
                break;
            }
        }

        // ----- COLOR -----
        while (true) {
            String input = promptInput("Enter the color (e.g., 'Blue', 'Red', etc. OR 'X' to go back): ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (!input.isEmpty()) {
                color = input;
                break;
            }
        }

        // ----- ODOMETER -----
        while (true) {
            String input = promptInput("Enter the odometer (e.g., '50', '20000', etc. OR 'X' to go back): ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (isInteger(input)) {
                odometer = Integer.parseInt(input);
                if (odometer < 0) {
                    System.out.println("ERROR: Please enter a positive number!");
                    continue;
                }
                break;
            } else {
                System.out.println("ERROR: Please enter a valid number!");
            }
        }

        // ----- PRICE -----
        while (true) {
            String input = promptInput("Enter the price (e.g., '150000', '749999.99', etc. OR 'X' to go back): ");
            if (input.equalsIgnoreCase("X")) {
                System.out.println("GOING BACK...");
                return;
            }
            if (isBigDecimal(input)) {
                price = new BigDecimal(input);
                if (price.compareTo(BigDecimal.ZERO) < 0) {
                    System.out.println("ERROR: Please enter a positive number!");
                    continue;
                }
                break;
            } else {
                System.out.println("ERROR: Please enter a valid number!");
            }
        }

        // ---- Add more fields as needed: color, model, type, etc. ----

        boolean updated = vehicleDAO.updateVehicle(
                vin,
                year,
                make,
                model,
                type,
                color,
                odometer,
                price
        );

        if (updated) System.out.println("Vehicle updated successfully!");
        else System.out.println("ERROR: Vehicle update failed.");
    }

    // Handle the printing of the vehicle data with aligned columns
    private void displayVehicles(List<Vehicle> vehiclesToDisplay) {
        // Sort vehicleList by VIN in ascending order
        vehiclesToDisplay.sort(Comparator.comparing(Vehicle::getVin));

        // Page width
        int width = 127;

        // Print header
        System.out.println("-".repeat(width));
        System.out.printf("%-6s | %-4s | %-15s | %-20s | %-12s | %-20s | %-8s | %-12s | %-5s%n",
                "VIN", "Year", "Make", "Model", "Type", "Color", "Odometer", "Price", "Sold");
        System.out.println("-".repeat(width));

        // Print vehicle data
        for (Vehicle vehicle : vehiclesToDisplay) {
            System.out.printf("%-6s | %-4s | %-15s | %-20s | %-12s | %-20s | %-8d | $%-11.2f | %-5s%n",
                    vehicle.getVin(),
                    vehicle.getYear(),
                    vehicle.getMake(),
                    vehicle.getModel(),
                    vehicle.getVehicleType(),
                    vehicle.getColor(),
                    vehicle.getOdometer(),
                    vehicle.getPrice(),
                    vehicle.isSold()
            );
        }
        System.out.println("-".repeat(width));
    }

    // Helper method for prompting input
    private String promptInput(String message) {
        while (true) {
            System.out.print(message);
            String input = sc.nextLine();
            if (input == null || input.trim().isEmpty()) continue;
            input = input.trim();
            if (input.equalsIgnoreCase("X")) return null;
            return input;
        }
    }

    // Check if the passed string is an integer.
    private boolean isInteger(String s) {
        if (s == null || s.isEmpty()) return false;
        try {
            Integer.parseInt(s);
            return true;
        }
        catch (NumberFormatException e) {
            return false;
        } // Done
    }

    // Check if the passed string is a double.
    private boolean isDouble(String s) {
        if (s == null || s.isEmpty()) return false;
        try {
            Double.parseDouble(s);
            return true;
        }
        catch (NumberFormatException e) {
            return false;
        } // Done
    }

    // Check if the passed string is a BigDecimal.
    private boolean isBigDecimal(String s) {
        if (s == null || s.isEmpty()) return false;
        try {
            new BigDecimal(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

}
