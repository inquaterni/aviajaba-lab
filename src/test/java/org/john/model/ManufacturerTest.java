package org.john.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ManufacturerTest {

    @Test
    void equals_sameNameDifferentFields_isEqual() {
        Manufacturer m1 = new Manufacturer("Airbus", Country.FRANCE, 1970);
        Manufacturer m2 = new Manufacturer("Airbus", Country.GERMANY, 1969);

        assertEquals(m1, m2);
    }

    @Test
    void equals_differentName_isNotEqual() {
        Manufacturer m1 = new Manufacturer("Boeing", Country.USA, 1916);
        Manufacturer m2 = new Manufacturer("Airbus", Country.FRANCE, 1970);

        assertNotEquals(m1, m2);
    }

    @Test
    void hashCode_sameNameDifferentFields_sameHash() {
        Manufacturer m1 = new Manufacturer("Airbus", Country.FRANCE, 1970);
        Manufacturer m2 = new Manufacturer("Airbus", Country.GERMANY, 1969);

        assertEquals(m1.hashCode(), m2.hashCode());
    }

    @Test
    void toString_containsAllFields() {
        Manufacturer m = new Manufacturer("Embraer", Country.BRAZIL, 1969);
        String s = m.toString();

        assertTrue(s.contains("Embraer"));
        assertTrue(s.contains("Brazil"));
        assertTrue(s.contains("1969"));
    }
}
