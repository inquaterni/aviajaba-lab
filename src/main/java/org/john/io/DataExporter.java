package org.john.io;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.john.model.Aircraft;
import org.john.model.Airline;

import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DataExporter {

    private final Gson gson;

    public DataExporter() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    /**
     * Exports the airline data to JSON via the given Writer.
     * Optionally sorts the fleet before export.
     *
     * @param airline airline to export
     * @param writer  target writer
     * @param sortBy  comparator for sorting aircraft (nullable — no sorting if
     *                null)
     * @throws IOException if writing fails
     */
    public void exportAirline(Airline airline, Writer writer, Comparator<Aircraft> sortBy) throws IOException {
        if (airline == null) {
            throw new IllegalArgumentException("Airline cannot be null");
        }
        if (writer == null) {
            throw new IllegalArgumentException("Writer cannot be null");
        }

        Airline copy = new Airline(airline.getName());
        List<Aircraft> sortedFleet = new ArrayList<>(airline.getFleet());
        if (sortBy != null) {
            sortedFleet.sort(sortBy);
        }
        copy.setFleet(sortedFleet);
        copy.setManufacturers(new ArrayList<>(airline.getManufacturers()));

        String json = gson.toJson(copy);
        writer.write(json);
        writer.flush();
    }
}
