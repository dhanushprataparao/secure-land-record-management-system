package com.slrms.entity;

public enum RecordStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    DISPUTED("Disputed"),
    TRANSFERRED("Transferred");

    private final String displayName;

    RecordStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
