package com.wastemgmt.model;

public enum FacilityType {
    BIOGAS_PLANT("Biogas plant"),
    COMPOST_UNIT("Compost unit"),
    DAIRY_FARM("Dairy farm");

    private final String displayName;

    FacilityType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
