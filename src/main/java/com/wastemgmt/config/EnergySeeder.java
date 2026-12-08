package com.wastemgmt.config;

import com.wastemgmt.model.Area;
import com.wastemgmt.model.ConversionFactor;
import com.wastemgmt.model.FacilityType;
import com.wastemgmt.model.RecyclingFacility;
import com.wastemgmt.repository.AreaRepository;
import com.wastemgmt.repository.ConversionFactorRepository;
import com.wastemgmt.repository.RecyclingFacilityRepository;
import com.wastemgmt.service.EnergyService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Inserts sample conversion factors and demo facilities on first start.
 * The factor values are placeholder assumptions: replace them with values from your cited literature
 * (admins can edit them from the dashboard). The facilities are demo data, not real places.
 */
@Component
@Order(2)
public class EnergySeeder implements CommandLineRunner {

    private static final String SAMPLE_NOTE = "Sample assumption. Replace with a cited literature value.";

    private final ConversionFactorRepository factorRepository;
    private final RecyclingFacilityRepository facilityRepository;
    private final AreaRepository areaRepository;

    public EnergySeeder(ConversionFactorRepository factorRepository,
                        RecyclingFacilityRepository facilityRepository,
                        AreaRepository areaRepository) {
        this.factorRepository = factorRepository;
        this.facilityRepository = facilityRepository;
        this.areaRepository = areaRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (factorRepository.count() == 0) {
            factorRepository.saveAll(List.of(
                    new ConversionFactor(EnergyService.BIOGAS_M3_PER_KG, "Biogas yield",
                            0.10, "m3 biogas per kg organic waste", SAMPLE_NOTE),
                    new ConversionFactor(EnergyService.KWH_PER_M3, "Electricity from biogas",
                            1.8, "kWh per m3 biogas", SAMPLE_NOTE),
                    new ConversionFactor(EnergyService.CO2_KG_PER_KWH, "CO2 avoided",
                            0.45, "kg CO2 per kWh", SAMPLE_NOTE)));
        }

        if (facilityRepository.count() == 0) {
            List<Area> areas = areaRepository.findAllWithCity();
            add(areas, "Karachi", "Korangi", "Demo Biogas Plant", FacilityType.BIOGAS_PLANT);
            add(areas, "Karachi", "Malir", "Demo Dairy Farm", FacilityType.DAIRY_FARM);
            add(areas, "Lahore", "Johar Town", "Demo Compost Unit", FacilityType.COMPOST_UNIT);
            add(areas, "Lahore", "Wapda Town", "Demo Biogas Plant", FacilityType.BIOGAS_PLANT);
            add(areas, "Islamabad", "I-8", "Demo Compost Unit", FacilityType.COMPOST_UNIT);
            add(areas, "Islamabad", "G-11", "Demo Biogas Plant", FacilityType.BIOGAS_PLANT);
            add(areas, "Rawalpindi", "Chaklala", "Demo Biogas Plant", FacilityType.BIOGAS_PLANT);
            add(areas, "Rawalpindi", "Satellite Town", "Demo Compost Unit", FacilityType.COMPOST_UNIT);
            add(areas, "Rawalpindi", "Adiala Road", "Demo Dairy Farm", FacilityType.DAIRY_FARM);
        }
    }

    private void add(List<Area> areas, String city, String areaName, String name, FacilityType type) {
        areas.stream()
                .filter(a -> a.getCity().getName().equals(city) && a.getName().equals(areaName))
                .findFirst()
                .ifPresent(area -> facilityRepository.save(new RecyclingFacility(name, type, area)));
    }
}
