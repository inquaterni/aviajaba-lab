package org.john.io;

import org.john.model.Airline;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.*;

class DataImporterTest {

  private DataImporter importer;

  @BeforeEach
  void setUp() {
    importer = new DataImporter();
  }

  @Test
  void importAirline_validJson_returnsAirline() throws IOException {
    String json = """
        {
          "name": "TestAir",
          "manufacturers": [
            { "name": "Boeing", "country": "USA", "foundedYear": 1916 }
          ],
          "fleet": [
            {
              "model": "737",
              "manufacturerIndex": 0,
              "maxFuel": 1000.0,
              "currentFuel": 800.0,
              "fuelConsumptionPerKm": 5.0,
              "totalKmFlown": 40.0
            }
          ]
        }
        """;
    Airline airline = importer.importAirline(new StringReader(json));

    assertEquals("TestAir", airline.getName());
    assertEquals(1, airline.getFleet().size());
    assertEquals("737", airline.getFleet().get(0).getModel());
    assertEquals(0, airline.getFleet().get(0).getManufacturerIndex());
    assertEquals(1, airline.getManufacturers().size());
    assertEquals("Boeing", airline.getManufacturers().get(0).getName());
  }

  @Test
  void importAirline_emptyJson_throwsException() {
    assertThrows(IOException.class,
        () -> importer.importAirline(new StringReader("")));
  }

  @Test
  void importAirline_nullReader_throwsException() {
    assertThrows(IllegalArgumentException.class,
        () -> importer.importAirline(null));
  }
}
