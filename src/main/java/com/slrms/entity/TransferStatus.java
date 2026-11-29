package com.slrms.entity;

public enum TransferStatus {
    PENDING("Pending Review"),
    UNDER_REVIEW("Under Verification"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    CANCELLED("Cancelled");

    private final String displayName;

    TransferStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
