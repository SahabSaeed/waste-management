package com.wastemgmt.service;

import com.wastemgmt.model.Area;
import com.wastemgmt.model.City;
import com.wastemgmt.repository.AreaRepository;
import com.wastemgmt.repository.CityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AreaService {

    private final AreaRepository areaRepository;
    private final CityRepository cityRepository;

    public AreaService(AreaRepository areaRepository, CityRepository cityRepository) {
        this.areaRepository = areaRepository;
        this.cityRepository = cityRepository;
    }

    @Transactional(readOnly = true)
    public List<Area> findAll() {
        return areaRepository.findAllWithCity();
    }

    @Transactional(readOnly = true)
    public List<City> findAllCities() {
        return cityRepository.findAllByOrderByNameAsc();
    }
}
