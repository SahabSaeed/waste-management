package com.wastemgmt.service;

import com.wastemgmt.dto.EnergyEstimate;
import com.wastemgmt.model.ConversionFactor;
import com.wastemgmt.model.PickupRequest;
import com.wastemgmt.model.PickupStatus;
import com.wastemgmt.model.RecyclingFacility;
import com.wastemgmt.model.User;
import com.wastemgmt.model.WasteType;
import com.wastemgmt.repository.ConversionFactorRepository;
import com.wastemgmt.repository.PickupRequestRepository;
import com.wastemgmt.repository.RecyclingFacilityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Waste-to-energy potential (Feature 4). All results are estimates based on configurable factors. */
@Service
public class EnergyService {

    public static final String BIOGAS_M3_PER_KG = "BIOGAS_M3_PER_KG_ORGANIC";
    public static final String KWH_PER_M3 = "ELECTRICITY_KWH_PER_M3_BIOGAS";
    public static final String CO2_KG_PER_KWH = "CO2_KG_PER_KWH";

    private final PickupRequestRepository pickupRequestRepository;
    private final ConversionFactorRepository factorRepository;
    private final RecyclingFacilityRepository facilityRepository;
    private final UserService userService;

    public EnergyService(PickupRequestRepository pickupRequestRepository,
                         ConversionFactorRepository factorRepository,
                         RecyclingFacilityRepository facilityRepository,
                         UserService userService) {
        this.pickupRequestRepository = pickupRequestRepository;
        this.factorRepository = factorRepository;
        this.facilityRepository = facilityRepository;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public EnergyEstimate total() {
        double kg = collectedOrganic().stream().mapToDouble(PickupRequest::getWeightKg).sum();
        return estimate("Total", kg);
    }

    @Transactional(readOnly = true)
    public List<EnergyEstimate> byArea() {
        Map<String, Double> kgByArea = new TreeMap<>();
        for (PickupRequest r : collectedOrganic()) {
            kgByArea.merge(r.getArea().getFullName(), r.getWeightKg(), Double::sum);
        }
        return kgByArea.entrySet().stream()
                .map(e -> estimate(e.getKey(), e.getValue()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EnergyEstimate> byMonth() {
        Map<YearMonth, Double> kgByMonth = new TreeMap<>();
        for (PickupRequest r : collectedOrganic()) {
            kgByMonth.merge(YearMonth.from(r.getCompletedAt()), r.getWeightKg(), Double::sum);
        }
        return kgByMonth.entrySet().stream()
                .map(e -> estimate(e.getKey().toString(), e.getValue()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ConversionFactor> getFactors() {
        return factorRepository.findAllByOrderByIdAsc();
    }

    @Transactional
    public void updateFactor(Long id, double value) {
        ConversionFactor factor = factorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Conversion factor " + id + " was not found"));
        factor.setValue(value);
        factorRepository.save(factor);
    }

    /** Admins see every facility; other users see the facilities of their own city. */
    @Transactional(readOnly = true)
    public List<RecyclingFacility> facilitiesFor(String email) {
        User user = userService.getByEmail(email);
        if (user.getArea() == null) {
            return facilityRepository.findAllWithArea();
        }
        return facilityRepository.findByCity(user.getArea().getCity());
    }

    private List<PickupRequest> collectedOrganic() {
        return pickupRequestRepository.findByStatusAndWasteType(PickupStatus.COLLECTED, WasteType.ORGANIC);
    }

    private EnergyEstimate estimate(String label, double organicKg) {
        return EnergyEstimate.of(label, organicKg,
                factor(BIOGAS_M3_PER_KG), factor(KWH_PER_M3), factor(CO2_KG_PER_KWH));
    }

    private double factor(String name) {
        return factorRepository.findByName(name)
                .orElseThrow(() -> new IllegalStateException("Missing conversion factor: " + name))
                .getValue();
    }
}
