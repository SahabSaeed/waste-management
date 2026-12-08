package com.wastemgmt.service;

import com.wastemgmt.dto.AreaVolume;
import com.wastemgmt.dto.CityVolume;
import com.wastemgmt.model.Area;
import com.wastemgmt.model.City;
import com.wastemgmt.model.PickupStatus;
import com.wastemgmt.model.ReportStatus;
import com.wastemgmt.model.WasteType;
import com.wastemgmt.repository.AreaRepository;
import com.wastemgmt.repository.CityRepository;
import com.wastemgmt.repository.DumpingReportRepository;
import com.wastemgmt.repository.PickupRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class AnalyticsService {

    private final PickupRequestRepository pickupRequestRepository;
    private final AreaRepository areaRepository;
    private final CityRepository cityRepository;
    private final DumpingReportRepository reportRepository;

    public AnalyticsService(PickupRequestRepository pickupRequestRepository,
                            AreaRepository areaRepository,
                            CityRepository cityRepository,
                            DumpingReportRepository reportRepository) {
        this.pickupRequestRepository = pickupRequestRepository;
        this.areaRepository = areaRepository;
        this.cityRepository = cityRepository;
        this.reportRepository = reportRepository;
    }

    /** Collected waste per area. Only areas that have collected pickups are listed. */
    @Transactional(readOnly = true)
    public List<AreaVolume> getAreaVolumes() {
        Map<Long, Area> areasById = new HashMap<>();
        for (Area area : areaRepository.findAllWithCity()) {
            areasById.put(area.getId(), area);
        }

        // value = [total kg, organic kg, recyclable kg]
        Map<Long, double[]> totalsByArea = new HashMap<>();
        for (Object[] row : pickupRequestRepository.sumWeightByAreaAndType(PickupStatus.COLLECTED)) {
            Long areaId = ((Number) row[0]).longValue();
            WasteType type = (WasteType) row[1];
            double kg = ((Number) row[2]).doubleValue();

            double[] totals = totalsByArea.computeIfAbsent(areaId, k -> new double[3]);
            totals[0] += kg;
            if (type == WasteType.ORGANIC) {
                totals[1] += kg;
            } else {
                totals[2] += kg;
            }
        }

        return totalsByArea.entrySet().stream()
                .map(e -> {
                    Area area = areasById.get(e.getKey());
                    double[] t = e.getValue();
                    return new AreaVolume(area.getCity().getName(), area.getName(), t[0], t[1], t[2]);
                })
                .sorted(Comparator.comparing(AreaVolume::city).thenComparing(AreaVolume::area))
                .toList();
    }

    /** Collected waste per city. Every city is listed, even with zero collected waste. */
    @Transactional(readOnly = true)
    public List<CityVolume> getCityVolumes() {
        Map<String, double[]> perCity = new TreeMap<>();
        for (City city : cityRepository.findAllByOrderByNameAsc()) {
            perCity.put(city.getName(), new double[3]);
        }
        for (AreaVolume volume : getAreaVolumes()) {
            double[] totals = perCity.computeIfAbsent(volume.city(), k -> new double[3]);
            totals[0] += volume.totalKg();
            totals[1] += volume.organicKg();
            totals[2] += volume.recyclableKg();
        }
        return perCity.entrySet().stream()
                .map(e -> new CityVolume(e.getKey(), e.getValue()[0], e.getValue()[1], e.getValue()[2]))
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<ReportStatus, Long> getReportStatusCounts() {
        Map<ReportStatus, Long> counts = new EnumMap<>(ReportStatus.class);
        for (ReportStatus status : ReportStatus.values()) {
            counts.put(status, reportRepository.countByStatus(status));
        }
        return counts;
    }

    @Transactional(readOnly = true)
    public long getTotalPickups() {
        return pickupRequestRepository.count();
    }

    @Transactional(readOnly = true)
    public long getCollectedPickups() {
        return pickupRequestRepository.countByStatus(PickupStatus.COLLECTED);
    }
}
