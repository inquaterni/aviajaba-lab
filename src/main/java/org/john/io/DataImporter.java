package org.john.io;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.john.model.Airline;

import java.io.IOException;
import java.io.Reader;

public class DataImporter {

    private final Gson gson;

    public DataImporter() {
        this.gson = new GsonBuilder().create();
    }

    /**
     * Imports an airline from JSON via the given Reader.
     *
     * @param reader source reader
     * @return the deserialized Airline
     * @throws IOException if reading fails
     */
    public Airline importAirline(Reader reader) throws IOException {
        if (reader == null) {
            throw new IllegalArgumentException("Reader cannot be null");
        }
        Airline airline = gson.fromJson(reader, Airline.class);
        if (airline == null) {
            throw new IOException("Failed to parse airline data: empty or invalid JSON");
        }
        return airline;
    }
}
