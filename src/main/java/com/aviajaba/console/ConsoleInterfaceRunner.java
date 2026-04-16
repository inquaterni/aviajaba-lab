package com.aviajaba.console;

import com.aviajaba.model.Airplane;
import com.aviajaba.model.Manufacturer;
import com.aviajaba.service.AirplaneService;
import com.aviajaba.service.ManufacturerService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component
public class ConsoleInterfaceRunner implements CommandLineRunner {

    private final AirplaneService airplaneService;
    private final ManufacturerService manufacturerService;

    public ConsoleInterfaceRunner(AirplaneService airplaneService, ManufacturerService manufacturerService) {
        this.airplaneService = airplaneService;
        this.manufacturerService = manufacturerService;
    }

    @Override
    public void run(String... args) {
        Thread consoleThread = new Thread(this::runConsole);
        consoleThread.setDaemon(false);
        consoleThread.start();
    }

    private void runConsole() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("\n--- Airline Application Console Menu ---");
            System.out.println("1. List all Airplanes");
            System.out.println("2. Create new Airplane");
            System.out.println("3. Delete Airplane");
            System.out.println("4. Fly Airplane");
            System.out.println("5. Refuel Airplane");
            System.out.println("6. Exit Console Loop");
            System.out.print("Select an option: ");
            
            if (!scanner.hasNextLine()) break;
            String option = scanner.nextLine().trim();

            switch (option) {
                case "1":
                    listAirplanes();
                    break;
                case "2":
                    createAirplane(scanner);
                    break;
                case "3":
                    deleteAirplane(scanner);
                    break;
                case "4":
                    flyAirplane(scanner);
                    break;
                case "5":
                    refuelAirplane(scanner);
                    break;
                case "6":
                    System.out.println("Exiting console loop... Web app may still be running.");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void listAirplanes() {
        List<Airplane> airplanes = airplaneService.findAll();
        if (airplanes.isEmpty()) {
            System.out.println("No airplanes available.");
        } else {
            System.out.println("Airplanes List:");
            for (Airplane a : airplanes) {
                System.out.printf("ID: %d | Model: %s | Cap: %d pax | Fuel: %.1f/%.1f | Flown: %.1fkm | Range: %.1fkm | Manuf: %d%n",
                        a.getId(), a.getModel(), a.getPassengerCapacity(), a.getCurrentFuel(), a.getMaxFuel(), a.getTotalKmFlown(), a.getMaxFlightRange(), a.getManufacturer().getId());
            }
        }
    }

    private void createAirplane(Scanner scanner) {
        System.out.print("Enter Model: ");
        String model = scanner.nextLine();
        
        System.out.print("Enter Passenger Capacity: ");
        int capacity;
        try { capacity = Integer.parseInt(scanner.nextLine()); } catch (Exception e) { System.out.println("Invalid number."); return; }

        System.out.print("Enter Max Fuel Tank Size (e.g. 15000): ");
        double maxFuel;
        try { maxFuel = Double.parseDouble(scanner.nextLine()); } catch (Exception e) { System.out.println("Invalid number."); return; }

        System.out.print("Enter Max Flight Range in km (e.g. 5000): ");
        double range;
        try { range = Double.parseDouble(scanner.nextLine()); } catch (Exception e) { System.out.println("Invalid number."); return; }

        System.out.println("Available Manufacturers:");
        List<Manufacturer> manufacturers = manufacturerService.findAll();
        for (Manufacturer m : manufacturers) {
            System.out.printf(" %d - %s (%s)%n", m.getId(), m.getName(), m.getCountry());
        }
        
        System.out.print("Enter Manufacturer ID: ");
        Long mId;
        try { mId = Long.parseLong(scanner.nextLine()); } catch (Exception e) { System.out.println("Invalid ID."); return; }

        try {
            Manufacturer manufacturer = manufacturerService.findById(mId);
            Airplane airplane = new Airplane(model, capacity, maxFuel, range, manufacturer);
            airplaneService.save(airplane);
            System.out.println("Airplane successfully created.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void deleteAirplane(Scanner scanner) {
        System.out.print("Enter Airplane ID to delete: ");
        try {
            Long id = Long.parseLong(scanner.nextLine());
            airplaneService.deleteById(id);
            System.out.println("Airplane deleted.");
        } catch (Exception e) {
            System.out.println("Error deleting airplane: " + e.getMessage());
        }
    }

    private void flyAirplane(Scanner scanner) {
        System.out.print("Enter Airplane ID: ");
        try {
            Long id = Long.parseLong(scanner.nextLine());
            System.out.print("Enter distance (km): ");
            double km = Double.parseDouble(scanner.nextLine());
            airplaneService.fly(id, km);
            System.out.println("Flight successful!");
        } catch (Exception e) {
            System.out.println("Flight failed: " + e.getMessage());
        }
    }

    private void refuelAirplane(Scanner scanner) {
        System.out.print("Enter Airplane ID: ");
        try {
            Long id = Long.parseLong(scanner.nextLine());
            System.out.print("Enter fuel amount: ");
            double amount = Double.parseDouble(scanner.nextLine());
            airplaneService.refuel(id, amount);
            System.out.println("Refuel successful!");
        } catch (Exception e) {
            System.out.println("Refuel failed: " + e.getMessage());
        }
    }
}
