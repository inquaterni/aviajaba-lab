# Лістинг коду застосунку Авіакомпанії

### build.gradle.kts
```kotlin
plugins {
    java
    id("org.springframework.boot") version "3.4.3"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.aviajaba"
version = "0.0.1-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    runtimeOnly("com.h2database:h2")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

// Ensure the Spring Boot run task can read from standard input
// This is necessary for the CommandLineRunner concurrent Scanner setup
tasks.named<org.springframework.boot.gradle.tasks.run.BootRun>("bootRun") {
    standardInput = System.`in`
}
```

### src/main/resources/application.properties
```properties
spring.application.name=aviajaba-lab

# H2 Database Configuration
spring.datasource.url=jdbc:h2:file:./data/aviadb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.h2.console.enabled=true

# Logging
logging.level.org.springframework.web=INFO

```

### src/main/java/com/aviajaba/AviaJabaApplication.java
```java
package com.aviajaba;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AviaJabaApplication {
    public static void main(String[] args) {
        SpringApplication.run(AviaJabaApplication.class, args);
    }
}

```

### src/main/java/com/aviajaba/model/Manufacturer.java
```java
package com.aviajaba.model;

import jakarta.persistence.*;

@Entity
@Table(name = "manufacturers")
public class Manufacturer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String country;

    public Manufacturer() {
    }

    public Manufacturer(String name, String country) {
        this.name = name;
        this.country = country;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    @Override
    public String toString() {
        return "Manufacturer{id=" + id + ", name='" + name + "', country='" + country + "'}";
    }
}

```

### src/main/java/com/aviajaba/model/Airplane.java
```java
package com.aviajaba.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "airplanes")
public class Airplane {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String model;

    @Min(1)
    @Column(nullable = false)
    private int passengerCapacity;

    @Min(0)
    @Column(nullable = false)
    private double maxFuel = 10000;

    @Min(0)
    @Column(nullable = false)
    private double currentFuel = 10000;

    @Min(1)
    @Column(nullable = false)
    private double maxFlightRange = 5000.0;

    @Min(0)
    @Column(nullable = false)
    private double totalKmFlown = 0.0;

    @NotNull
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "manufacturer_id", nullable = false)
    private Manufacturer manufacturer;

    public Airplane() {
    }

    public Airplane(String model, int passengerCapacity, double maxFuel, double maxFlightRange, Manufacturer manufacturer) {
        this.model = model;
        this.passengerCapacity = passengerCapacity;
        this.maxFuel = maxFuel;
        this.currentFuel = maxFuel;
        this.maxFlightRange = maxFlightRange;
        this.totalKmFlown = 0.0;
        this.manufacturer = manufacturer;
    }
    
    public Airplane(String model, int passengerCapacity, Manufacturer manufacturer) {
        this(model, passengerCapacity, 10000, 5000.0, manufacturer);
    }

    public void fly(double km) {
        if (km < 0) throw new IllegalArgumentException("Cannot fly negative kilometers.");
        double needed = km * (maxFuel / maxFlightRange);
        if (currentFuel < needed) {
            throw new IllegalArgumentException(String.format("Not enough fuel in %s. Need %.2f but only have %.2f", model, needed, currentFuel));
        }
        this.currentFuel -= needed;
        this.totalKmFlown += km;
    }

    public void refuel(double amount) {
        if (amount < 0) throw new IllegalArgumentException("Cannot refuel negative amount.");
        this.currentFuel = Math.min(this.maxFuel, this.currentFuel + amount);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public int getPassengerCapacity() { return passengerCapacity; }
    public void setPassengerCapacity(int passengerCapacity) { this.passengerCapacity = passengerCapacity; }
    public double getMaxFuel() { return maxFuel; }
    public void setMaxFuel(double maxFuel) { this.maxFuel = maxFuel; }
    public double getCurrentFuel() { return currentFuel; }
    public void setCurrentFuel(double currentFuel) { this.currentFuel = currentFuel; }
    public double getMaxFlightRange() { return maxFlightRange; }
    public void setMaxFlightRange(double maxFlightRange) { this.maxFlightRange = maxFlightRange; }
    public double getTotalKmFlown() { return totalKmFlown; }
    public void setTotalKmFlown(double totalKmFlown) { this.totalKmFlown = totalKmFlown; }
    public Manufacturer getManufacturer() { return manufacturer; }
    public void setManufacturer(Manufacturer manufacturer) { this.manufacturer = manufacturer; }
}

```

### src/main/java/com/aviajaba/repository/ManufacturerRepository.java
```java
package com.aviajaba.repository;

import com.aviajaba.model.Manufacturer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ManufacturerRepository extends JpaRepository<Manufacturer, Long> {
}

```

### src/main/java/com/aviajaba/repository/AirplaneRepository.java
```java
package com.aviajaba.repository;

import com.aviajaba.model.Airplane;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AirplaneRepository extends JpaRepository<Airplane, Long> {
}

```

### src/main/java/com/aviajaba/service/ManufacturerService.java
```java
package com.aviajaba.service;

import com.aviajaba.model.Manufacturer;
import com.aviajaba.repository.ManufacturerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ManufacturerService {
    
    private final ManufacturerRepository repository;

    public ManufacturerService(ManufacturerRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Manufacturer> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Manufacturer findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid manufacturer Id:" + id));
    }
}

```

### src/main/java/com/aviajaba/service/AirplaneService.java
```java
package com.aviajaba.service;

import com.aviajaba.model.Airplane;
import com.aviajaba.repository.AirplaneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AirplaneService {

    private final AirplaneRepository repository;

    public AirplaneService(AirplaneRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Airplane> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Airplane findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid airplane Id:" + id));
    }

    @Transactional
    public Airplane save(Airplane airplane) {
        return repository.save(airplane);
    }

    @Transactional
    public void fly(Long id, double km) {
        Airplane airplane = findById(id);
        airplane.fly(km);
        repository.save(airplane);
    }

    @Transactional
    public void refuel(Long id, double amount) {
        Airplane airplane = findById(id);
        airplane.refuel(amount);
        repository.save(airplane);
    }

    @Transactional
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}

```

### src/main/java/com/aviajaba/controller/AirplaneController.java
```java
package com.aviajaba.controller;

import com.aviajaba.model.Airplane;
import com.aviajaba.service.AirplaneService;
import com.aviajaba.service.ManufacturerService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/airplanes")
public class AirplaneController {

    private final AirplaneService airplaneService;
    private final ManufacturerService manufacturerService;

    public AirplaneController(AirplaneService airplaneService, ManufacturerService manufacturerService) {
        this.airplaneService = airplaneService;
        this.manufacturerService = manufacturerService;
    }

    @GetMapping
    public String listAirplanes(Model model) {
        model.addAttribute("airplanes", airplaneService.findAll());
        return "airplanes";
    }

    @GetMapping("/form")
    public String createForm(Model model) {
        model.addAttribute("airplane", new Airplane());
        model.addAttribute("manufacturers", manufacturerService.findAll());
        return "airplane-form";
    }

    @GetMapping("/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("airplane", airplaneService.findById(id));
        model.addAttribute("manufacturers", manufacturerService.findAll());
        return "airplane-form";
    }

    @PostMapping("/save")
    public String saveAirplane(@Valid @ModelAttribute("airplane") Airplane airplane, BindingResult result, Model model) {
        if (result.hasErrors()) {
            System.err.println("BIND ERRORS: " + result.getAllErrors());
            model.addAttribute("manufacturers", manufacturerService.findAll());
            return "airplane-form";
        }
        if (airplane.getId() == null) {
            airplane.setCurrentFuel(airplane.getMaxFuel());
        }
        airplaneService.save(airplane);
        return "redirect:/airplanes";
    }

    @PostMapping("/{id}/fly")
    public String flyAirplane(@PathVariable Long id, @RequestParam double km) {
        airplaneService.fly(id, km);
        return "redirect:/airplanes";
    }

    @PostMapping("/{id}/refuel")
    public String refuelAirplane(@PathVariable Long id, @RequestParam double amount) {
        airplaneService.refuel(id, amount);
        return "redirect:/airplanes";
    }

    @GetMapping("/{id}/delete")
    public String deleteAirplane(@PathVariable Long id) {
        airplaneService.deleteById(id);
        return "redirect:/airplanes";
    }
}

```

### src/main/java/com/aviajaba/exception/GlobalExceptionHandler.java
```java
package com.aviajaba.exception;

import org.springframework.dao.DataAccessException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({Exception.class, DataAccessException.class, IllegalArgumentException.class})
    public String handleException(Exception ex, Model model) {
        // Suppress raw string passing of the stack trace or full error messages if needed.
        // Return a friendly message in UI.
        model.addAttribute("errorMessage", "Помилка в опрацюванні запиту");
        model.addAttribute("errorDetail", "Виникла помилка під час виконання вашого запиту.");
        
        return "custom-error";
    }
}

```

### src/main/java/com/aviajaba/console/ConsoleInterfaceRunner.java
```java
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

```

### src/main/java/com/aviajaba/bootstrap/DataInitializer.java
```java
package com.aviajaba.bootstrap;

import com.aviajaba.model.Manufacturer;
import com.aviajaba.repository.ManufacturerRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer {
    
    private final ManufacturerRepository repository;

    public DataInitializer(ManufacturerRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void initData() {
        if (repository.count() == 0) {
            repository.saveAll(List.of(
                new Manufacturer("Boeing", "USA"),
                new Manufacturer("Airbus", "France"),
                new Manufacturer("Antonov", "Ukraine"),
                new Manufacturer("Embraer", "Brazil")
            ));
        }
    }
}

```

### src/main/resources/templates/airplanes.html
```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">

<head>
    <meta charset="UTF-8">
    <title>AviaJaba | Fleet Control</title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;600;700&display=swap" rel="stylesheet">
    <style>
        :root {
            --bg-color: #f3f4f6;
            --primary: #2563eb;
            --primary-hover: #1d4ed8;
            --danger: #ef4444;
            --danger-hover: #dc2626;
            --warning: #f59e0b;
            --warning-hover: #d97706;
            --flight: #10b981;
            --flight-hover: #059669;
            --surface: #ffffff;
            --text-main: #1f2937;
            --text-muted: #6b7280;
        }

        * {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
        }

        body {
            font-family: 'Inter', sans-serif;
            background-color: var(--bg-color);
            color: var(--text-main);
            display: flex;
            min-height: 100vh;
        }

        .sidebar {
            width: 260px;
            background: linear-gradient(135deg, #1e3a8a, #3b82f6);
            color: white;
            padding: 2rem;
            display: flex;
            flex-direction: column;
            box-shadow: 4px 0 10px rgba(0, 0, 0, 0.1);
        }

        .sidebar h2 {
            font-size: 1.5rem;
            font-weight: 700;
            margin-bottom: 2rem;
            display: flex;
            align-items: center;
            gap: 10px;
        }

        .sidebar nav a {
            color: rgba(255, 255, 255, 0.8);
            text-decoration: none;
            padding: 0.75rem 1rem;
            font-size: 1rem;
            font-weight: 600;
            border-radius: 8px;
            margin-bottom: 0.5rem;
            display: block;
            transition: all 0.3s ease;
        }

        .sidebar nav a:hover,
        .sidebar nav a.active {
            background-color: rgba(255, 255, 255, 0.2);
            color: white;
            transform: translateX(5px);
        }

        .main-content {
            flex: 1;
            padding: 3rem 4rem;
            overflow-y: auto;
        }

        .header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 2.5rem;
        }

        .header h1 {
            font-size: 2.2rem;
            font-weight: 700;
            color: var(--text-main);
        }

        .btn {
            padding: 0.75rem 1.5rem;
            border-radius: 8px;
            font-weight: 600;
            text-decoration: none;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
            border: none;
            cursor: pointer;
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
        }

        .btn:hover {
            transform: translateY(-2px);
            box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
        }

        .btn:active {
            transform: translateY(0);
        }

        .btn-primary {
            background-color: var(--primary);
            color: white;
        }

        .btn-primary:hover {
            background-color: var(--primary-hover);
        }

        .btn-warning {
            background-color: var(--warning);
            color: white;
            padding: 0.5rem 1rem;
            font-size: 0.875rem;
        }

        .btn-warning:hover {
            background-color: var(--warning-hover);
        }

        .btn-danger {
            background-color: var(--danger);
            color: white;
            padding: 0.5rem 1rem;
            font-size: 0.875rem;
        }

        .btn-danger:hover {
            background-color: var(--danger-hover);
        }

        .table-container {
            background: var(--surface);
            border-radius: 16px;
            box-shadow: 0 10px 25px rgba(0, 0, 0, 0.05);
            overflow: hidden;
            border: 1px solid rgba(0, 0, 0, 0.05);
        }

        table {
            width: 100%;
            border-collapse: collapse;
        }

        th {
            background-color: #f8fafc;
            color: var(--text-muted);
            font-weight: 600;
            text-transform: uppercase;
            font-size: 0.75rem;
            letter-spacing: 0.05em;
            padding: 1.25rem 1.5rem;
            text-align: left;
            border-bottom: 1px solid #e2e8f0;
        }

        td {
            padding: 1.25rem 1.5rem;
            border-bottom: 1px solid #f1f5f9;
            color: var(--text-main);
            font-size: 0.95rem;
            vertical-align: middle;
        }

        tbody tr {
            transition: background-color 0.2s ease;
        }

        tbody tr:hover {
            background-color: #f8fafc;
        }

        .actions {
            display: flex;
            flex-direction: column;
            gap: 8px;
        }

        .actions-row {
            display: flex;
            gap: 8px;
        }

        .empty-state {
            text-align: center;
            padding: 4rem;
            color: var(--text-muted);
        }

        .badge {
            background: #e0e7ff;
            color: #3730a3;
            padding: 0.25rem 0.75rem;
            border-radius: 9999px;
            font-size: 0.8rem;
            font-weight: 600;
            display: inline-block;
            margin-right: 0.5rem;
        }

        .stat-line {
            font-size: 0.85rem;
            color: var(--text-muted);
            margin-bottom: 4px;
        }

        .stat-line strong {
            color: var(--text-main);
            font-weight: 600;
            display: inline-block;
            width: 50px;
        }

        .mini-form {
            display: flex;
            gap: 5px;
        }

        .mini-input {
            width: 80px;
            padding: 0.4rem;
            border: 1px solid #ccc;
            border-radius: 4px;
            font-size: 0.8rem;
        }

        .btn-mini-primary {
            background-color: var(--primary);
            color: white;
            padding: 0.4rem 0.8rem;
            font-size: 0.8rem;
            border: none;
            border-radius: 4px;
            cursor: pointer;
            transition: background-color 0.2s;
        }

        .btn-mini-primary:hover {
            background-color: var(--primary-hover);
        }

        .btn-mini-success {
            background-color: var(--flight);
            color: white;
            padding: 0.4rem 0.8rem;
            font-size: 0.8rem;
            border: none;
            border-radius: 4px;
            cursor: pointer;
            transition: background-color 0.2s;
        }

        .btn-mini-success:hover {
            background-color: var(--flight-hover);
        }
    </style>
</head>

<body>
    <aside class="sidebar">
        <h2>✈️ AviaJaba</h2>
        <nav><a href="/airplanes" class="active">Fleet Dashboard</a></nav>
    </aside>

    <main class="main-content">
        <div class="header">
            <div>
                <h1>Aircraft Fleet</h1>
                <p style="color: var(--text-muted); margin-top: 0.5rem;">Manage your airline's operational aircraft
                    database and schedule flights.</p>
            </div>
            <a th:href="@{/airplanes/form}" class="btn btn-primary"><span>+</span> Register Aircraft</a>
        </div>

        <div class="table-container">
            <table>
                <thead>
                    <tr>
                        <th>Registration</th>
                        <th>Model</th>
                        <th>Fleet Stats</th>
                        <th>Manuf. ID</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <tr th:each="airplane : ${airplanes}">
                        <td><span class="badge" th:text="'#' + ${airplane.id}"></span></td>
                        <td th:text="${airplane.model}" style="font-weight: 600;"></td>
                        <td>
                            <div class="stat-line"><strong>Pax:</strong> <span
                                    th:text="${airplane.passengerCapacity}"></span> </div>
                            <div class="stat-line"><strong>Flown:</strong> <span
                                    th:text="${airplane.totalKmFlown}"></span> km</div>
                            <div class="stat-line"><strong>Fuel:</strong> <span
                                    th:text="${airplane.currentFuel}"></span> / <span
                                    th:text="${airplane.maxFuel}"></span></div>
                        </td>
                        <!-- Constraint: Display only the id of the associated Manufacturer -->
                        <td><span style="font-family: monospace; font-size: 1.1rem"
                                th:text="${airplane.manufacturer.id}"></span></td>
                        <td class="actions">
                            <div class="actions-row">
                                <a th:href="@{/airplanes/{id}(id=${airplane.id})}" class="btn btn-warning">Edit</a>
                                <a th:href="@{/airplanes/{id}/delete(id=${airplane.id})}" class="btn btn-danger"
                                    onclick="return confirm('Please confirm removal of this aircraft from the operational fleet.');">Delete</a>
                            </div>

                            <form th:action="@{/airplanes/{id}/fly(id=${airplane.id})}" method="post" class="mini-form">
                                <input type="number" step="0.1" name="km" placeholder="km" required class="mini-input">
                                <button type="submit" class="btn-mini-success">Fly</button>
                            </form>

                            <form th:action="@{/airplanes/{id}/refuel(id=${airplane.id})}" method="post"
                                class="mini-form">
                                <input type="number" step="0.1" name="amount" placeholder="Fuel Vol" required
                                    class="mini-input">
                                <button type="submit" class="btn-mini-primary">Refuel</button>
                            </form>
                        </td>
                    </tr>
                    <tr th:if="${#lists.isEmpty(airplanes)}">
                        <td colspan="5">
                            <div class="empty-state">
                                <h3 style="margin-bottom: 0.5rem; color: var(--text-main);">No aircraft registered yet
                                </h3>
                                <p>Use the "Register Aircraft" button above to add an airplane to the fleet.</p>
                            </div>
                        </td>
                    </tr>
                </tbody>
            </table>
        </div>
    </main>
</body>

</html>
```

### src/main/resources/templates/airplane-form.html
```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">

<head>
    <meta charset="UTF-8">
    <title th:text="${airplane.id == null} ? 'Add Aircraft | AviaJaba' : 'Update Aircraft | AviaJaba'">Airplane Form
    </title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <style>
        :root {
            --bg-color: #f3f4f6;
            --primary: #2563eb;
            --primary-hover: #1d4ed8;
            --surface: #ffffff;
            --text-main: #1f2937;
            --text-muted: #6b7280;
            --border: #d1d5db;
        }

        * {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
        }

        body {
            font-family: 'Inter', sans-serif;
            background-color: var(--bg-color);
            color: var(--text-main);
            display: flex;
            min-height: 100vh;
        }

        .sidebar {
            width: 260px;
            background: linear-gradient(135deg, #1e3a8a, #3b82f6);
            color: white;
            padding: 2rem;
            display: flex;
            flex-direction: column;
            box-shadow: 4px 0 10px rgba(0, 0, 0, 0.1);
        }

        .sidebar h2 {
            font-size: 1.5rem;
            font-weight: 700;
            margin-bottom: 2rem;
        }

        .sidebar nav a {
            color: rgba(255, 255, 255, 0.8);
            text-decoration: none;
            padding: 0.75rem 1rem;
            border-radius: 8px;
            margin-bottom: 0.5rem;
            display: block;
            font-weight: 600;
        }

        .sidebar nav a:hover,
        .sidebar nav a.active {
            background-color: rgba(255, 255, 255, 0.2);
            transform: translateX(5px);
            color: white;
        }

        .main-content {
            flex: 1;
            padding: 3rem 4rem;
            display: flex;
            flex-direction: column;
            align-items: center;
        }

        .header {
            width: 100%;
            max-width: 600px;
            margin-bottom: 2rem;
        }

        .header h1 {
            font-size: 2rem;
            font-weight: 700;
            color: var(--text-main);
            margin-bottom: 0.5rem;
        }

        .header a {
            color: var(--text-muted);
            text-decoration: none;
            font-size: 0.9rem;
            font-weight: 500;
        }

        .header a:hover {
            color: var(--primary);
        }

        .form-container {
            width: 100%;
            max-width: 600px;
            background: var(--surface);
            padding: 2.5rem;
            border-radius: 16px;
            box-shadow: 0 10px 25px rgba(0, 0, 0, 0.05);
            border: 1px solid rgba(0, 0, 0, 0.05);
        }

        .form-group {
            margin-bottom: 1.5rem;
        }

        label {
            display: block;
            margin-bottom: 0.5rem;
            font-weight: 600;
            font-size: 0.9rem;
            color: var(--text-main);
        }

        input[type="text"],
        input[type="number"],
        select {
            width: 100%;
            padding: 0.8rem 1rem;
            border: 1px solid var(--border);
            border-radius: 8px;
            font-size: 1rem;
            font-family: inherit;
            transition: border-color 0.2s, box-shadow 0.2s;
            background-color: #f9fafb;
        }

        input:focus,
        select:focus {
            outline: none;
            border-color: var(--primary);
            box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.2);
            background-color: white;
        }

        .form-actions {
            display: flex;
            gap: 1rem;
            margin-top: 2rem;
        }

        .btn {
            padding: 0.8rem 1.5rem;
            border-radius: 8px;
            font-weight: 600;
            text-decoration: none;
            flex: 1;
            text-align: center;
            transition: all 0.2s ease;
            cursor: pointer;
            border: none;
        }

        .btn-save {
            background-color: var(--primary);
            color: white;
            box-shadow: 0 4px 6px -1px rgba(37, 99, 235, 0.4);
        }

        .btn-save:hover {
            background-color: var(--primary-hover);
            transform: translateY(-1px);
        }

        .btn-cancel {
            background-color: #f3f4f6;
            color: var(--text-main);
            border: 1px solid var(--border);
        }

        .btn-cancel:hover {
            background-color: #e5e7eb;
        }
    </style>
</head>

<body>
    <aside class="sidebar">
        <h2>✈️ AviaJaba</h2>
        <nav><a href="/airplanes">Fleet Dashboard</a></nav>
    </aside>

    <main class="main-content">
        <div class="header">
            <a href="/airplanes">← Back to Fleet</a>
            <h1 style="margin-top: 1rem;"
                th:text="${airplane.id == null} ? 'Register New Aircraft' : 'Update Aircraft Configuration'">Form</h1>
        </div>

        <div class="form-container">
            <form th:action="@{/airplanes/save}" th:object="${airplane}" method="post">
                
                <div th:if="${#fields.hasErrors('*')}" style="color: red; margin-bottom: 15px; padding: 10px; border: 1px solid red; border-radius: 8px; background-color: #fee2e2;">
                    <strong>Validation failed:</strong>
                    <ul style="margin-top: 5px; padding-left: 20px;">
                        <li th:each="err : ${#fields.errors('*')}" th:text="${err}"></li>
                    </ul>
                </div>

                <input type="hidden" th:field="*{id}" />
                <input type="hidden" th:field="*{currentFuel}" />
                <input type="hidden" th:field="*{totalKmFlown}" />

                <div class="form-group">
                    <label for="model">Aircraft Model Designation</label>
                    <input type="text" id="model" th:field="*{model}" placeholder="e.g. 737 MAX 8" required />
                </div>

                <div class="form-group">
                    <label for="maxFuel">Max Fuel Capacity (L)</label>
                    <input type="number" step="0.1" id="maxFuel" th:field="*{maxFuel}" placeholder="e.g. 15000" required
                        min="1" max="500000" />
                </div>

                <div class="form-group">
                    <label for="maxFlightRange">Max Flight Range (km)</label>
                    <input type="number" step="0.1" id="maxFlightRange" th:field="*{maxFlightRange}"
                        placeholder="e.g. 5000" required min="1" max="50000" />
                </div>

                <div class="form-group">
                    <label for="passengerCapacity">Maximum Seating Capacity</label>
                    <input type="number" id="passengerCapacity" th:field="*{passengerCapacity}" placeholder="e.g. 189"
                        required min="1" max="1000" />
                </div>

                <div class="form-group">
                    <label for="manufacturer">Manufacturer Identification</label>
                    <select id="manufacturer" th:field="*{manufacturer}" required>
                        <option value="" disabled selected>Select an Authorized Manufacturer</option>
                        <!-- Constraint: full information of associated Manufacturer -->
                        <option th:each="manuf : ${manufacturers}" th:value="${manuf.id}"
                            th:text="${manuf.name + ' (' + manuf.country + ') - ID: ' + manuf.id}">
                        </option>
                    </select>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn-save"
                        th:text="${airplane.id == null} ? 'Save Aircraft' : 'Confirm Updates'">Save</button>
                    <a th:href="@{/airplanes}" class="btn btn-cancel">Cancel</a>
                </div>
            </form>
        </div>
    </main>
</body>

</html>
```

### src/main/resources/templates/custom-error.html
```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">

<head>
    <meta charset="UTF-8">
    <title>System Error | AviaJaba</title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
    <style>
        body {
            font-family: 'Inter', sans-serif;
            margin: 0;
            background: linear-gradient(135deg, #f8fafc, #e2e8f0);
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            text-align: center;
        }

        .error-card {
            background: white;
            padding: 4rem;
            border-radius: 20px;
            box-shadow: 0 20px 40px rgba(0, 0, 0, 0.08);
            max-width: 500px;
            width: 90%;
            border-top: 6px solid #ef4444;
        }

        .icon {
            font-size: 4rem;
            margin-bottom: 1rem;
        }

        h1 {
            color: #1e293b;
            font-size: 1.8rem;
            margin-bottom: 1rem;
        }

        p {
            color: #64748b;
            font-size: 1.1rem;
            line-height: 1.6;
            margin-bottom: 2rem;
        }

        .btn {
            padding: 1rem 2rem;
            background-color: #2563eb;
            color: white;
            text-decoration: none;
            border-radius: 8px;
            font-weight: 600;
            transition: all 0.3s;
            display: inline-block;
        }

        .btn:hover {
            background-color: #1d4ed8;
            transform: translateY(-2px);
            box-shadow: 0 10px 15px -3px rgba(37, 99, 235, 0.3);
        }
    </style>
</head>

<body>
    <div class="error-card">
        <div class="icon">⚠️</div>
        <!-- User friendly constraint message -->
        <h1 th:text="${errorMessage != null ? errorMessage : 'Помилка в опрацюванні запиту'}">Помилка в опрацюванні
            запиту</h1>
        <p
            th:text="${errorDetail != null ? errorDetail : 'Виникла непередбачувана помилка при обробці даних бази літаків.'}">
        </p>
        <a href="/" th:href="@{/airplanes}" class="btn">Return to Fleet Dashboard</a>
    </div>
</body>

</html>
```

