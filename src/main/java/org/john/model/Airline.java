package org.john.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Airline {
    private String name;
    private List<Manufacturer> manufacturers;
    private List<Aircraft> fleet;

    public Airline(String name) {
        this.name = name;
        this.manufacturers = new ArrayList<>();
        this.fleet = new ArrayList<>();
    }

    public void addManufacturer(Manufacturer manufacturer) {
        if (manufacturer == null) {
            throw new IllegalArgumentException("Manufacturer cannot be null");
        }
        if (manufacturers == null) {
            manufacturers = new ArrayList<>();
        }
        manufacturers.add(manufacturer);
    }

    public void addAircraft(Aircraft aircraft) {
        if (aircraft == null) {
            throw new IllegalArgumentException("Aircraft cannot be null");
        }
        if (fleet == null) {
            fleet = new ArrayList<>();
        }
        if (fleet.contains(aircraft)) {
            throw new IllegalArgumentException("Aircraft already exists in fleet: " + aircraft.getModel());
        }
        fleet.add(aircraft);
    }

    public boolean removeAircraft(Aircraft aircraft) {
        return fleet.remove(aircraft);
    }

    public Aircraft findAircraftByModel(String model) {
        return fleet.stream()
                .filter(a -> a.getModel().equalsIgnoreCase(model))
                .findFirst()
                .orElse(null);
    }

    public List<Aircraft> getAllAircraft() {
        return new ArrayList<>(fleet != null ? fleet : List.of());
    }

    /**
     * Get a formatted summary of the airline (UI-independent).
     */
    public String getFleetInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Airline: ").append(name).append(" ===\n");
        List<Aircraft> f = fleet != null ? fleet : List.of();
        List<Manufacturer> m = manufacturers != null ? manufacturers : List.of();
        sb.append("Fleet size: ").append(f.size()).append("\n");
        for (Aircraft a : f) {
            sb.append("  - ").append(a.getInfo(m)).append("\n");
        }
        return sb.toString();
    }

    // --- Getters & Setters ---

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Manufacturer> getManufacturers() {
        if (manufacturers == null) {
            manufacturers = new ArrayList<>();
        }
        return manufacturers;
    }

    public void setManufacturers(List<Manufacturer> manufacturers) {
        this.manufacturers = manufacturers;
    }

    public List<Aircraft> getFleet() {
        if (fleet == null) {
            fleet = new ArrayList<>();
        }
        return fleet;
    }

    public void setFleet(List<Aircraft> fleet) {
        this.fleet = fleet;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Airline airline = (Airline) o;
        return Objects.equals(name, airline.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "Airline{" +
                "name='" + name + '\'' +
                ", fleetSize=" + (fleet != null ? fleet.size() : 0) +
                '}';
    }
}
