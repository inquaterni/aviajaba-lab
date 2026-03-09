package org.john.io;

import org.john.model.Aircraft;
import org.john.model.Airline;
import org.john.model.Country;
import org.john.model.Manufacturer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;

class DataIOIntegrationTest {

    @Test
    void exportThenImport_round_trip_preservesData() throws IOException {
        // Arrange
        Airline original = getAirline();

        // Export
        DataExporter exporter = new DataExporter();
        StringWriter writer = new StringWriter();
        exporter.exportAirline(original, writer, null);
        String json = writer.toString();

        // Import
        DataImporter importer = new DataImporter();
        Airline imported = importer.importAirline(new StringReader(json));

        // Assert
        assertEquals(original.getName(), imported.getName());
        assertEquals(original.getFleet().size(), imported.getFleet().size());

        Aircraft importedA1 = imported.getFleet().get(0);
        assertEquals("737", importedA1.getModel());
        assertEquals(750.0, importedA1.getCurrentFuel(), 0.001); // 1000 - 50*5
        assertEquals(50.0, importedA1.getTotalKmFlown(), 0.001);

        Aircraft importedA2 = imported.getFleet().get(1);
        assertEquals("A320", importedA2.getModel());
        assertEquals(1, importedA2.getManufacturerIndex());

        // Verify manufacturers round trip
        assertEquals(2, imported.getManufacturers().size());
        assertEquals("Boeing", imported.getManufacturers().get(0).getName());
        assertEquals("Airbus", imported.getManufacturers().get(1).getName());
    }

    private static Airline getAirline() {
        Airline original = new Airline("Round-tripAir");
        Manufacturer boeing = new Manufacturer("Boeing", Country.USA, 1916);
        original.addManufacturer(boeing);
        Manufacturer airbus = new Manufacturer("Airbus", Country.FRANCE, 1970);
        original.addManufacturer(airbus);

        Aircraft a1 = new Aircraft("737", 0, 1000.0, 5.0);
        a1.fly(50); // consume some fuel
        original.addAircraft(a1);

        Aircraft a2 = new Aircraft("A320", 1, 2000.0, 8.0);
        original.addAircraft(a2);
        return original;
    }
}
