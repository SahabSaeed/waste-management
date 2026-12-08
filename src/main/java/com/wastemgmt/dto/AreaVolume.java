package com.wastemgmt.dto;

/** Collected waste of one area. Recyclable share = non-organic weight / total weight. */
public record AreaVolume(String city, String area, double totalKg, double organicKg, double recyclableKg) {

    public double recyclablePercent() {
        return totalKg == 0 ? 0 : recyclableKg * 100.0 / totalKg;
    }
}
