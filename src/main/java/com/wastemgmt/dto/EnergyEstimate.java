package com.wastemgmt.dto;

/** Estimated energy potential of a given amount of organic waste. These are estimates, not measurements. */
public record EnergyEstimate(String label, double organicKg, double biogasM3,
                             double electricityKwh, double co2SavedKg) {

    public static EnergyEstimate of(String label, double organicKg,
                                    double biogasM3PerKg, double kwhPerM3, double co2KgPerKwh) {
        double biogas = organicKg * biogasM3PerKg;
        double electricity = biogas * kwhPerM3;
        double co2 = electricity * co2KgPerKwh;
        return new EnergyEstimate(label, organicKg, biogas, electricity, co2);
    }
}
