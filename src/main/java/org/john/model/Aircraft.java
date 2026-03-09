package org.john.model;

import java.util.List;
import java.util.Objects;

public class Aircraft {
    private String model;
    private int manufacturerIndex;
    private double maxFuel;
    private double currentFuel;
    private double fuelConsumptionPerKm;
    private double totalKmFlown;

    public Aircraft(String model, int manufacturerIndex, double maxFuel,
            double fuelConsumptionPerKm) {
        this.model = model;
        this.manufacturerIndex = manufacturerIndex;
        this.maxFuel = maxFuel;
        this.currentFuel = maxFuel;
        this.fuelConsumptionPerKm = fuelConsumptionPerKm;
        this.totalKmFlown = 0;
    }

    /**
     * Fly the aircraft a given distance.
     * Increases total km flown and decreases fuel accordingly.
     *
     * @param km distance to fly in kilometers
     * @throws IllegalArgumentException if km <= 0
     * @throws IllegalStateException    if not enough fuel
     */
    public void fly(double km) {
        if (km <= 0) {
            throw new IllegalArgumentException("Distance must be positive, got: " + km);
        }
        double fuelNeeded = km * fuelConsumptionPerKm;
        if (fuelNeeded > currentFuel) {
            throw new IllegalStateException(
                    String.format("Not enough fuel. Need %.2f, have %.2f", fuelNeeded, currentFuel));
        }
        currentFuel -= fuelNeeded;
        totalKmFlown += km;
    }

    /**
     * Refuel the aircraft by a given amount.
     *
     * @param amount fuel to add in liters
     * @throws IllegalArgumentException if amount <= 0 or would exceed max fuel
     *                                  capacity
     */
    public void refuel(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Refuel amount must be positive, got: " + amount);
        }
        if (currentFuel + amount > maxFuel) {
            throw new IllegalArgumentException(
                    String.format("Refuel would exceed max capacity. Current: %.2f, adding: %.2f, max: %.2f",
                            currentFuel, amount, maxFuel));
        }
        currentFuel += amount;
    }

    /**
     * Refuel the aircraft to full capacity.
     */
    public void refuelFull() {
        currentFuel = maxFuel;
    }

    /**
     * Get a formatted info string about this aircraft.
     *
     * @param manufacturers the list of manufacturers to resolve the index
     */
    public String getInfo(List<Manufacturer> manufacturers) {
        String mName = "Unknown";
        if (manufacturers != null && manufacturerIndex >= 0 && manufacturerIndex < manufacturers.size()) {
            mName = manufacturers.get(manufacturerIndex).getName();
        }
        return String.format("Aircraft [%s] by %s | Fuel: %.2f/%.2f L | Flown: %.2f km | Range left: %.2f km | Max range: %.2f km",
                model, mName, currentFuel, maxFuel, totalKmFlown, (currentFuel / fuelConsumptionPerKm), (maxFuel / fuelConsumptionPerKm));
    }

    // --- Getters & Setters ---

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getManufacturerIndex() {
        return manufacturerIndex;
    }

    public void setManufacturerIndex(int manufacturerIndex) {
        this.manufacturerIndex = manufacturerIndex;
    }

    public double getMaxFuel() {
        return maxFuel;
    }

    public void setMaxFuel(double maxFuel) {
        this.maxFuel = maxFuel;
    }

    public double getCurrentFuel() {
        return currentFuel;
    }

    public void setCurrentFuel(double currentFuel) {
        this.currentFuel = currentFuel;
    }

    public double getFuelConsumptionPerKm() {
        return fuelConsumptionPerKm;
    }

    public void setFuelConsumptionPerKm(double fuelConsumptionPerKm) {
        this.fuelConsumptionPerKm = fuelConsumptionPerKm;
    }

    public double getTotalKmFlown() {
        return totalKmFlown;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Aircraft aircraft = (Aircraft) o;
        return manufacturerIndex == aircraft.manufacturerIndex &&
                Objects.equals(model, aircraft.model);
    }

    @Override
    public int hashCode() {
        return Objects.hash(model, manufacturerIndex);
    }

    @Override
    public String toString() {
        return "Aircraft{" +
                "model='" + model + '\'' +
                ", manufacturerIndex=" + manufacturerIndex +
                ", maxFuel=" + maxFuel +
                ", currentFuel=" + currentFuel +
                ", fuelConsumptionPerKm=" + fuelConsumptionPerKm +
                ", totalKmFlown=" + totalKmFlown +
                '}';
    }
}
