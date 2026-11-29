package com.slrms.entity;

public enum IdType {
    AADHAAR("Aadhaar Card"),
    PAN("Permanent Account Number (PAN)"),
    PASSPORT("Passport"),
    VOTER_ID("Voter Identification Card"),
    DRIVING_LICENSE("Driving License"),
    NATIONAL_ID("National Identity Card");

    private final String displayName;

    IdType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
