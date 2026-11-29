package com.slrms.entity;

public enum AreaUnit {
    ACRES("Acres"),
    HECTARES("Hectares"),
    SQ_FEET("Square Feet"),
    SQ_YARDS("Square Yards"),
    SQ_METERS("Square Meters"),
    GUNTAS("Guntas"),
    CENTS("Cents");

    private final String displayName;

    AreaUnit(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
