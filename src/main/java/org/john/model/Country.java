package org.john.model;

public enum Country {
    USA("United States"),
    UKRAINE("Ukraine"),
    FRANCE("France"),
    GERMANY("Germany"),
    BRAZIL("Brazil");

    private final String displayName;

    Country(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
