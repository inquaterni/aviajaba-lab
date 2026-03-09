package org.john;

import org.john.io.DataExporter;
import org.john.io.DataImporter;
import org.john.model.Aircraft;
import org.john.model.Airline;
import org.john.model.Country;
import org.john.model.Manufacturer;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static Airline airline;
    private static final DataExporter exporter = new DataExporter();
    private static final DataImporter importer = new DataImporter();

    public static void main(String[] args) {
        System.out.println("=== Aviation Management System ===");

        // Startup menu: create or import
        boolean running = true;
        boolean initialized = false;
        while (!initialized) {
            System.out.println();
            System.out.println("1. Create new airline");
            System.out.println("2. Import data from JSON");
            System.out.print("Choice: ");
            String startChoice = scanner.nextLine().trim();
            switch (startChoice) {
                case "1" -> {
                    System.out.print("Enter airline name: ");
                    String airlineName = scanner.nextLine().trim();
                    airline = new Airline(airlineName);
                    System.out.println("Created airline: " + airlineName);
                    initialized = true;
                }
                case "2" -> {
                    String path = selectJsonFile();
                    if (path == null)
                        continue;
                    try (FileReader reader = new FileReader(path)) {
                        airline = importer.importAirline(reader);
                        System.out.println("Data imported. " + airline);
                        initialized = true;
                    } catch (IOException e) {
                        System.out.println("Import error: " + e.getMessage());
                    }
                }
                default -> {
                    running = false;
                    System.out.println("Goodbye!");
                }
            }
        }

        while (running) {
            clearTerminal();
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    showAirlineInfo();
                    waitForKey();
                }
                case "2" -> {
                    addManufacturer();
                    waitForKey();
                }
                case "3" -> {
                    addAircraft();
                    waitForKey();
                }
                case "4" -> {
                    removeAircraft();
                    waitForKey();
                }
                case "5" -> {
                    listAircraft();
                    waitForKey();
                }
                case "6" -> {
                    flyAircraft();
                    waitForKey();
                }
                case "7" -> {
                    refuelAircraft();
                    waitForKey();
                }
                case "8" -> {
                    exportData();
                    waitForKey();
                }
                case "9" -> {
                    importData();
                    waitForKey();
                }
                default -> {
                    running = false;
                    System.out.println("Goodbye!");
                }
            }
        }
    }

    private static void clearTerminal() {
        System.out.print("\033[H\033[2J");
    }

    private static void printMenu() {
        System.out.println("--- Menu ---");
        System.out.println("1. Show airline info");
        System.out.println("2. Add manufacturer");
        System.out.println("3. Add aircraft");
        System.out.println("4. Remove aircraft");
        System.out.println("5. List all aircraft");
        System.out.println("6. Fly an aircraft");
        System.out.println("7. Refuel an aircraft");
        System.out.println("8. Export data to JSON");
        System.out.println("9. Import data from JSON");
        System.out.println("0. Exit");
        System.out.print("Choice: ");
    }

    private static void showAirlineInfo() {
        System.out.println(airline.getFleetInfo());
    }

    private static void addManufacturer() {
        System.out.println("-- Create Manufacturer (type 'q' or 'quit' to cancel) --");

        String mName = readLineOrQuit("Manufacturer name: ");
        if (mName == null) {
            System.out.println("Cancelled.");
            return;
        }

        System.out.println("Select country:");
        Country[] countries = Country.values();
        for (int i = 0; i < countries.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, countries[i].getDisplayName());
        }
        Integer countryIdx = readIntOrQuit("Country number: ");
        if (countryIdx == null) {
            System.out.println("Cancelled.");
            return;
        }
        countryIdx = countryIdx - 1;
        if (countryIdx < 0 || countryIdx >= countries.length) {
            System.out.println("Invalid country selection.");
            return;
        }

        Integer year = readIntOrQuit("Founded year: ");
        if (year == null) {
            System.out.println("Cancelled.");
            return;
        }

        Manufacturer manufacturer = new Manufacturer(mName, countries[countryIdx], year);
        airline.addManufacturer(manufacturer);
        System.out.println("Created: " + manufacturer);
    }

    private static void addAircraft() {
        List<Manufacturer> manufacturers = airline.getManufacturers();
        if (manufacturers.isEmpty()) {
            System.out.println("No manufacturers available. Add a manufacturer first (option 2).");
            return;
        }

        System.out.println("-- Create Aircraft (type 'q' or 'quit' to cancel) --");
        System.out.println("Available manufacturers:");
        for (int i = 0; i < manufacturers.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, manufacturers.get(i));
        }

        Integer mIdx = readIntOrQuit("Manufacturer number: ");
        if (mIdx == null) {
            System.out.println("Cancelled.");
            return;
        }
        mIdx = mIdx - 1;
        if (mIdx < 0 || mIdx >= manufacturers.size()) {
            System.out.println("Invalid manufacturer selection.");
            return;
        }

        String model = readLineOrQuit("Aircraft model: ");
        if (model == null) {
            System.out.println("Cancelled.");
            return;
        }

        Double maxFuel = readDoubleOrQuit("Max fuel (liters): ");
        if (maxFuel == null) {
            System.out.println("Cancelled.");
            return;
        }
        if (maxFuel <= 0) {
            System.out.println("Max fuel must be positive.");
            return;
        }

        Double consumption = readDoubleOrQuit("Fuel consumption per km: ");
        if (consumption == null) {
            System.out.println("Cancelled.");
            return;
        }
        if (consumption <= 0) {
            System.out.println("Consumption must be positive.");
            return;
        }

        Aircraft aircraft = new Aircraft(model, mIdx, maxFuel, consumption);
        try {
            airline.addAircraft(aircraft);
            System.out.println("Aircraft added: " + aircraft.getInfo(manufacturers));
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void removeAircraft() {
        System.out.print("Enter aircraft model to remove: ");
        String model = scanner.nextLine().trim();
        Aircraft found = airline.findAircraftByModel(model);
        if (found == null) {
            System.out.println("Aircraft not found.");
        } else {
            airline.removeAircraft(found);
            System.out.println("Removed: " + model);
        }
    }

    private static void listAircraft() {
        List<Aircraft> fleet = airline.getAllAircraft();
        if (fleet.isEmpty()) {
            System.out.println("No aircraft in fleet.");
            return;
        }
        List<Manufacturer> manufacturers = airline.getManufacturers();
        for (int i = 0; i < fleet.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, fleet.get(i).getInfo(manufacturers));
        }
    }

    private static void flyAircraft() {
        System.out.print("Enter aircraft model: ");
        String model = scanner.nextLine().trim();
        Aircraft aircraft = airline.findAircraftByModel(model);
        if (aircraft == null) {
            System.out.println("Aircraft not found.");
            return;
        }
        double km = readDouble("Distance to fly (km): ");
        try {
            aircraft.fly(km);
            System.out.println("Flight complete. " + aircraft.getInfo(airline.getManufacturers()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void refuelAircraft() {
        System.out.print("Enter aircraft model: ");
        String model = scanner.nextLine().trim();
        Aircraft aircraft = airline.findAircraftByModel(model);
        if (aircraft == null) {
            System.out.println("Aircraft not found.");
            return;
        }
        System.out.println("1. Refuel by amount");
        System.out.println("2. Refuel to full");
        System.out.print("Choice: ");
        String ch = scanner.nextLine().trim();
        try {
            if ("1".equals(ch)) {
                double amount = readDouble("Amount (liters): ");
                aircraft.refuel(amount);
                System.out.println("Refueled. " + aircraft.getInfo(airline.getManufacturers()));
            } else if ("2".equals(ch)) {
                aircraft.refuelFull();
                System.out.println("Refueled to full. " + aircraft.getInfo(airline.getManufacturers()));
            } else {
                System.out.println("Invalid choice.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void exportData() {
        System.out.print("Export file path (e.g. airline.json): ");
        String path = scanner.nextLine().trim();
        if (!path.toLowerCase().endsWith(".json")) {
            path += ".json";
        }
        System.out.println("Sort aircraft by:");
        System.out.println("1. Model name");
        System.out.println("2. Total km flown");
        System.out.println("3. Current fuel");
        System.out.println("4. No sorting");
        System.out.print("Choice (default=4): ");
        String sortChoice = scanner.nextLine().trim();

        Comparator<Aircraft> comparator = null;
        switch (sortChoice) {
            case "1" -> comparator = Comparator.comparing(Aircraft::getModel);
            case "2" -> comparator = Comparator.comparingDouble(Aircraft::getTotalKmFlown).reversed();
            case "3" -> comparator = Comparator.comparingDouble(Aircraft::getCurrentFuel).reversed();
            default -> {
            }
        }

        try (FileWriter writer = new FileWriter(path)) {
            exporter.exportAirline(airline, writer, comparator);
            System.out.println("Data exported to " + path);
        } catch (IOException e) {
            System.out.println("Export error: " + e.getMessage());
        }
    }

    private static void importData() {
        String path = selectJsonFile();
        if (path == null)
            return;
        try (FileReader reader = new FileReader(path)) {
            airline = importer.importAirline(reader);
            System.out.println("Data imported. " + airline);
        } catch (IOException e) {
            System.out.println("Import error: " + e.getMessage());
        }
    }

    /**
     * Lists .json files in the current directory and lets the user pick one
     * by number, or enter a path manually. Returns the chosen path, or null
     * if selection was invalid.
     */
    private static String selectJsonFile() {
        File[] jsonFiles = new File(".").listFiles((dir, name) -> name.toLowerCase().endsWith(".json"));
        if (jsonFiles != null && jsonFiles.length > 0) {
            System.out.println("JSON files in current directory:");
            for (int i = 0; i < jsonFiles.length; i++) {
                System.out.printf("  %d. %s%n", i + 1, jsonFiles[i].getName());
            }
            System.out.print("Import file path/number (default=1): ");
        } else {
            System.out.println("No JSON files found in current directory.");
            System.out.print("Import file path: ");
        }

        String path = scanner.nextLine().trim();
        try{
            int num = 1;

            if (!path.isBlank()){
                num = Integer.parseInt(path);
            }

            if (jsonFiles != null && num >= 1 && num <= jsonFiles.length) {
                return jsonFiles[num - 1].getPath();
            }
            System.out.println("Invalid option.");
            return null;
        } catch (NumberFormatException e){
            if (!path.toLowerCase().endsWith(".json")) {
                path += ".json";
            }
            return path;
        }
    }

    private static void waitForKey() {
        System.out.println("Press any key to continue...");
        scanner.nextLine();
    }

    // --- Input helpers with quit support ---

    private static String readLineOrQuit(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.equalsIgnoreCase("q") || input.equalsIgnoreCase("quit")) {
            return null;
        }
        return input;
    }

    private static Double readDoubleOrQuit(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.equalsIgnoreCase("q") || input.equalsIgnoreCase("quit")) {
            return null;
        }
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
            return null;
        }
    }

    private static Integer readIntOrQuit(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.equalsIgnoreCase("q") || input.equalsIgnoreCase("quit")) {
            return null;
        }
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
            return null;
        }
    }

    private static double readDouble(String prompt) {
        System.out.print(prompt);
        try {
            return Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
            return -1;
        }
    }
}