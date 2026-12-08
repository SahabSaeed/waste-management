package com.wastemgmt.model;

public enum WasteType {
    ORGANIC("Organic"),
    PLASTIC("Plastic"),
    PAPER("Paper"),
    GLASS("Glass"),
    E_WASTE("E-waste");

    private final String displayName;

    WasteType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
