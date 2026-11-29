package com.slrms.entity;

public enum LandType {
    AGRICULTURAL("Agricultural Land"),
    RESIDENTIAL("Residential Plot/Land"),
    COMMERCIAL("Commercial Property"),
    INDUSTRIAL("Industrial Zone"),
    GOVERNMENT("Government/Public Utility");

    private final String displayName;

    LandType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
