package com.slrms.entity;

public enum DocumentType {
    SALE_DEED("Registered Sale Deed"),
    TITLE_CERTIFICATE("Title & Ownership Certificate"),
    OWNERSHIP_PROOF("Proof of Ownership"),
    IDENTITY_PROOF("Identity Proof Document"),
    SURVEY_MAP("Survey / Cadastral Map"),
    TAX_RECEIPT("Property / Land Revenue Tax Receipt"),
    MUTATION_ORDER("Mutation / Transfer Order"),
    OTHER("Supporting Legal Document");

    private final String displayName;

    DocumentType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
