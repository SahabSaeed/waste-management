package com.wastemgmt.dto;

/** Collected waste of a whole city (sum of its areas). */
public record CityVolume(String city, double totalKg, double organicKg, double recyclableKg) {

    public double recyclablePercent() {
        return totalKg == 0 ? 0 : recyclableKg * 100.0 / totalKg;
    }
}
