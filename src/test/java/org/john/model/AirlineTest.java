package org.john.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AirlineTest {

    private Airline airline;
    private Aircraft aircraft;

    @BeforeEach
    void setUp() {
        airline = new Airline("SkyJohn");
        Manufacturer manufacturer = new Manufacturer("Boeing", Country.USA, 1916);
        airline.addManufacturer(manufacturer);
        aircraft = new Aircraft("737", 0, 1000.0, 5.0);
    }

    @Test
    void addAircraft_addsToFleet() {
        airline.addAircraft(aircraft);

        assertEquals(1, airline.getAllAircraft().size());
        assertEquals(aircraft, airline.getAllAircraft().get(0));
    }

    @Test
    void addAircraft_duplicate_throwsException() {
        airline.addAircraft(aircraft);

        assertThrows(IllegalArgumentException.class, () -> airline.addAircraft(aircraft));
    }

    @Test
    void addAircraft_null_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> airline.addAircraft(null));
    }

    @Test
    void removeAircraft_existingAircraft_removesFromFleet() {
        airline.addAircraft(aircraft);
        boolean removed = airline.removeAircraft(aircraft);

        assertTrue(removed);
        assertEquals(0, airline.getAllAircraft().size());
    }

    @Test
    void removeAircraft_nonExisting_returnsFalse() {
        assertFalse(airline.removeAircraft(aircraft));
    }

    @Test
    void findAircraftByModel_existingModel_returnsAircraft() {
        airline.addAircraft(aircraft);

        Aircraft found = airline.findAircraftByModel("737");
        assertNotNull(found);
        assertEquals("737", found.getModel());
    }

    @Test
    void findAircraftByModel_nonExisting_returnsNull() {
        assertNull(airline.findAircraftByModel("A380"));
    }

    @Test
    void getFleetInfo_containsAirlineName() {
        String info = airline.getFleetInfo();
        assertTrue(info.contains("SkyJohn"));
    }

    @Test
    void addManufacturer_addsToList() {
        Manufacturer airbus = new Manufacturer("Airbus", Country.FRANCE, 1970);
        airline.addManufacturer(airbus);

        assertEquals(2, airline.getManufacturers().size());
        assertEquals("Airbus", airline.getManufacturers().get(1).getName());
    }

    @Test
    void addManufacturer_null_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> airline.addManufacturer(null));
    }
}
