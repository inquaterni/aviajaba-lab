package org.john.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AircraftTest {

    private List<Manufacturer> manufacturers;
    private Aircraft aircraft;

    @BeforeEach
    void setUp() {
        Manufacturer boeing = new Manufacturer("Boeing", Country.USA, 1916);
        manufacturers = List.of(boeing);
        // manufacturerIndex=0, maxFuel=1000, consumption=5 per km => can fly 200 km on
        // full tank
        aircraft = new Aircraft("737", 0, 1000.0, 5.0);
    }

    @Test
    void fly_validDistance_updatesFuelAndKm() {
        aircraft.fly(100);

        assertEquals(500.0, aircraft.getCurrentFuel(), 0.001);
        assertEquals(100.0, aircraft.getTotalKmFlown(), 0.001);
    }

    @Test
    void fly_insufficientFuel_throwsException() {
        // Can fly at most 200 km (1000 / 5)
        assertThrows(IllegalStateException.class, () -> aircraft.fly(201));
    }

    @Test
    void fly_negativeDistance_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> aircraft.fly(-10));
    }

    @Test
    void fly_zeroDistance_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> aircraft.fly(0));
    }

    @Test
    void refuel_partialAmount_increasesFuel() {
        aircraft.fly(100); // fuel drops to 500
        aircraft.refuel(200);

        assertEquals(700.0, aircraft.getCurrentFuel(), 0.001);
    }

    @Test
    void refuel_exceedsMax_throwsException() {
        aircraft.fly(100); // fuel drops to 500
        // trying to add 600 when current is 500, max is 1000 => 1100 > 1000
        assertThrows(IllegalArgumentException.class, () -> aircraft.refuel(600));
    }

    @Test
    void refuel_negativeAmount_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> aircraft.refuel(-50));
    }

    @Test
    void refuelFull_setsFuelToMax() {
        aircraft.fly(100); // fuel drops to 500
        aircraft.refuelFull();

        assertEquals(1000.0, aircraft.getCurrentFuel(), 0.001);
    }

    @Test
    void getInfo_returnsFormattedString() {
        String info = aircraft.getInfo(manufacturers);
        assertTrue(info.contains("737"));
        assertTrue(info.contains("Boeing"));
        assertTrue(info.contains("1000.00"));
    }
}
