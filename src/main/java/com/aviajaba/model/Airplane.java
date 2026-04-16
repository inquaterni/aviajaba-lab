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
