package com.wastemgmt.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EnergyEstimateTest {

    @Test
    void estimateMultipliesTheConversionFactors() {
        // 100 kg organic waste, 0.10 m3 biogas/kg, 1.8 kWh/m3, 0.45 kg CO2/kWh
        EnergyEstimate estimate = EnergyEstimate.of("Test", 100, 0.10, 1.8, 0.45);

        assertEquals(10.0, estimate.biogasM3(), 1e-9);
        assertEquals(18.0, estimate.electricityKwh(), 1e-9);
        assertEquals(8.1, estimate.co2SavedKg(), 1e-9);
    }

    @Test
    void zeroWasteGivesZeroEnergy() {
        EnergyEstimate estimate = EnergyEstimate.of("Empty", 0, 0.10, 1.8, 0.45);

        assertEquals(0.0, estimate.biogasM3(), 1e-9);
        assertEquals(0.0, estimate.electricityKwh(), 1e-9);
        assertEquals(0.0, estimate.co2SavedKg(), 1e-9);
    }

    @Test
    void recyclableShareIsNonOrganicOverTotal() {
        AreaVolume volume = new AreaVolume("Lahore", "Johar Town", 10, 6, 4);

        assertEquals(40.0, volume.recyclablePercent(), 1e-9);
        assertEquals(0.0, new AreaVolume("Lahore", "Gulberg", 0, 0, 0).recyclablePercent(), 1e-9);
    }
}
