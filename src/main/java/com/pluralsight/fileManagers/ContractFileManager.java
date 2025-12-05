package com.pluralsight.fileManagers;

import com.pluralsight.contracts.Contract;
import com.pluralsight.contracts.LeaseContract;
import com.pluralsight.contracts.SalesContract;
import com.pluralsight.models.ContractDataManager;
import com.pluralsight.models.Vehicle;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

/*
 * ContractFileManager is responsible for all contract/contracts file operations for the program.
 * ContractFileManager contains the following methods:
 * - getContracts(): List<Contract>
 *   - can create a new list of contracts by reading a file.
 * - saveContract(contract)
 *   - can append a passed contract object to a file.
 */

public class ContractFileManager {

    public static final String CONTRACTS_FILE_PATH = "src/main/resources/contracts.csv";

    // ---------------------------
    // READ CONTRACTS FROM CSV
    // ---------------------------
    public static ContractDataManager getContracts() {
        ContractDataManager contracts = new ContractDataManager();

        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(CONTRACTS_FILE_PATH))) {

            String line;
            while ((line = bufferedReader.readLine()) != null) {

                String[] parts = line.split("\\|");

                // Skip bad rows
                if (parts.length < 16) continue;

                String contractType = parts[0].trim();
                String date = parts[1].trim();
                String customerName = parts[2].trim();
                String customerEmail = parts[3].trim();

                // --- Update: Price must be read as BigDecimal ---
                BigDecimal price = new BigDecimal(parts[11].trim());

                Vehicle vehicle = new Vehicle(
                        parts[4].trim(),                       // VIN
                        parts[5].trim(),                       // Year
                        parts[6].trim(),                       // Make
                        parts[7].trim(),                       // Model
                        parts[8].trim(),                       // Type
                        parts[9].trim(),                       // Color
                        Integer.parseInt(parts[10].trim()),    // Odometer
                        price                                  // *** BigDecimal Price ***
                );

                Contract contract = null;

                if (contractType.equalsIgnoreCase("SALE")) {
                    boolean isFinanced = parts[15].trim().equalsIgnoreCase("YES");
                    contract = new SalesContract(date, customerName, customerEmail, isFinanced, vehicle);

                } else if (contractType.equalsIgnoreCase("LEASE")) {
                    contract = new LeaseContract(date, customerName, customerEmail, vehicle);
                }

                if (contract != null) {
                    contracts.addContract(contract);
                }
            }

        } catch (FileNotFoundException ex) {
            System.err.println("\nError: File not found!\n");

        } catch (IOException ex) {
            System.err.println("\nError: IOException encountered\n");

        } catch (Exception ex) {
            System.err.println("\nError: Unexpected error reading contracts\n");
        }

        return contracts;
    }

    // Utility for consistent BigDecimal → String formatting
    private static String fmt(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    // ---------------------------
    // WRITE SALES CONTRACT
    // ---------------------------
    public static void addContractToFile(SalesContract contract) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CONTRACTS_FILE_PATH, true))) {

            Vehicle v = contract.getVehicle();

            writer.write(String.format(
                    "%s|%s|%s|%s|%s|%s|%s|%s|%s|%s|%d|%s|%s|%s|%s|%s|%s|%s%n",
                    "SALE",
                    contract.getDate(),
                    contract.getCustomerName(),
                    contract.getCustomerEmail(),
                    v.getVin(),
                    v.getYear(),
                    v.getMake(),
                    v.getModel(),
                    v.getVehicleType(),
                    v.getColor(),
                    v.getOdometer(),
                    fmt(v.getPrice()),          // PRICE (BigDecimal)
                    fmt(contract.getSalesTax()),         // Sales Tax
                    fmt(contract.getRecordingFee()),   // Recording Fee BigDecimal
                    fmt(contract.getProcessingFee()),  // Processing Fee BigDecimal
                    fmt(contract.getTotalPrice()),     // Total Price
                    contract.isFinanced() ? "YES" : "NO",
                    fmt(contract.getMonthlyPayment())  // Monthly Payment
            ));

        } catch (IOException e) {
            System.out.println("Error: IOException");

        } catch (Exception e) {
            System.out.println("Error: File Writer Error");
        }
    }

    // ---------------------------
    // WRITE LEASE CONTRACT
    // ---------------------------
    public static void addContractToFile(LeaseContract contract) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CONTRACTS_FILE_PATH, true))) {

            Vehicle v = contract.getVehicle();

            writer.write(String.format(
                    "%s|%s|%s|%s|%s|%s|%s|%s|%s|%s|%d|%s|%s|%s|%s|%s%n",
                    "LEASE",
                    contract.getDate(),
                    contract.getCustomerName(),
                    contract.getCustomerEmail(),
                    v.getVin(),
                    v.getYear(),
                    v.getMake(),
                    v.getModel(),
                    v.getVehicleType(),
                    v.getColor(),
                    v.getOdometer(),
                    fmt(v.getPrice()),                      // PRICE (BigDecimal)
                    fmt(contract.getExpectedEndingValue()),
                    fmt(contract.getLeaseFee()),
                    fmt(contract.getTotalPrice()),
                    fmt(contract.getMonthlyPayment())
            ));

        } catch (IOException e) {
            System.out.println("Error: IOException");

        } catch (Exception e) {
            System.out.println("Error: File Writer Error");
        }
    }
}

