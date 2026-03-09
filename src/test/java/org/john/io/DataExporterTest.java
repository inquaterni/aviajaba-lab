package org.john.io;

import org.john.model.Aircraft;
import org.john.model.Airline;
import org.john.model.Country;
import org.john.model.Manufacturer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DataExporterTest {

    private DataExporter exporter;
    private Airline airline;

    @BeforeEach
    void setUp() {
        exporter = new DataExporter();
        airline = new Airline("TestAir");
        Manufacturer m = new Manufacturer("Boeing", Country.USA, 1916);
        airline.addManufacturer(m);
        airline.addAircraft(new Aircraft("737", 0, 1000.0, 5.0));
        airline.addAircraft(new Aircraft("747", 0, 2000.0, 10.0));
    }

    @Test
    void exportAirline_writesValidJson() throws IOException {
        StringWriter writer = new StringWriter();
        exporter.exportAirline(airline, writer, null);

        String json = writer.toString();
        assertTrue(json.contains("TestAir"));
        assertTrue(json.contains("737"));
        assertTrue(json.contains("747"));
    }

    @Test
    void exportAirline_withSorting_sortsFleetByModel() throws IOException {
        StringWriter writer = new StringWriter();
        exporter.exportAirline(airline, writer, Comparator.comparing(Aircraft::getModel));

        String json = writer.toString();
        int idx737 = json.indexOf("737");
        int idx747 = json.indexOf("747");
        assertTrue(idx737 < idx747, "737 should appear before 747 in sorted output");
    }

    @Test
    void exportAirline_nullAirline_throwsException() {
        StringWriter writer = new StringWriter();
        assertThrows(IllegalArgumentException.class,
                () -> exporter.exportAirline(null, writer, null));
    }

    @Test
    void exportAirline_mockWriter_verifiesFlushCalled() throws IOException {
        Writer mockWriter = mock(Writer.class);
        exporter.exportAirline(airline, mockWriter, null);

        verify(mockWriter).write(anyString());
        verify(mockWriter).flush();
    }
}
