package com.pluralsight.fileManagers;

import com.pluralsight.models.Dealership;
import com.pluralsight.models.Vehicle;

import java.io.*;
import java.util.Comparator;

/*
* DealershipFileManager is responsible for all dealership/inventory file operations for the program.
* DealershipFileManager contains the following methods:
* - getDealership(): Dealership
*   - can create a new Dealership object by reading a file.
* - saveDealership(dealership)
*   - can save a passed dealership object to a file.
*/
import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;

public class DealershipFileManager {

    public static final String FILE_PATH = "src/main/resources/inventory.csv";

    // ---------------------------
    // Utility formatter for BigDecimal
    // ---------------------------
    private static String fmt(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    // ---------------------------
    // READ DEALERSHIP FROM CSV
    // ---------------------------
    public static Dealership getDealership() {

        Dealership dealership = null;

        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(FILE_PATH))) {

            String line;

            while ((line = bufferedReader.readLine()) != null) {

                String[] parts = line.split("\\|");

                // Dealership info line
                if (parts.length == 3) {
                    dealership = new Dealership(
                            parts[0].trim(),   // Name
                            parts[1].trim(),   // Address
                            parts[2].trim()    // Phone
                    );
                }

                // Vehicle line
                if (parts.length == 8 && dealership != null) {

                    BigDecimal price = new BigDecimal(parts[7].trim());  // <-- BigDecimal

                    Vehicle vehicle = new Vehicle(
                            parts[0].trim(),                       // Vin
                            parts[1].trim(),                       // Year
                            parts[2].trim(),                       // Make
                            parts[3].trim(),                       // Model
                            parts[4].trim(),                       // Vehicle Type
                            parts[5].trim(),                       // Color
                            Integer.parseInt(parts[6].trim()),     // Odometer
                            price                                  // BigDecimal Price
                    );

                    dealership.addVehicle(vehicle);
                }
            }

        } catch (FileNotFoundException ex) {
            System.err.println("\nError: File not found!\n");

        } catch (IOException ex) {
            System.err.println("\nError: IOException encountered\n");

        } catch (Exception ex) {
            System.err.println("\nError: Unexpected error while reading dealership file\n");
        }

        return dealership;
    }

    // ---------------------------
    // WRITE DEALERSHIP + VEHICLES TO CSV
    // ---------------------------
    public static void saveDealership(Dealership dealership) {

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {

            // Write dealership header
            writer.write(String.format(
                    "%s|%s|%s%n",
                    dealership.getName(),
                    dealership.getAddress(),
                    dealership.getPhone()
            ));

            // Sort vehicles (unchanged)
            dealership.getVehicleList().sort(Comparator.comparing(Vehicle::getVin));

            // Write vehicles
            for (Vehicle v : dealership.getVehicleList()) {

                writer.write(String.format(
                        "%s|%s|%s|%s|%s|%s|%d|%s%n",
                        v.getVin(),
                        v.getYear(),
                        v.getMake(),
                        v.getModel(),
                        v.getVehicleType(),
                        v.getColor(),
                        v.getOdometer(),
                        fmt(v.getPrice())   // <-- BigDecimal formatted safely
                ));
            }

        } catch (IOException e) {
            System.out.println("Error: IOException");

        } catch (Exception e) {
            System.out.println("Error: File Writer error");
        }
    }
}
