package com.wastemgmt.config;

import com.wastemgmt.model.Area;
import com.wastemgmt.model.City;
import com.wastemgmt.model.Role;
import com.wastemgmt.model.User;
import com.wastemgmt.repository.AreaRepository;
import com.wastemgmt.repository.CityRepository;
import com.wastemgmt.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Runs once at startup and inserts cities, areas and a demo admin if the database is empty.
 * Demo admin login: admin@waste.com / Admin@123
 * The list covers major cities and well-known areas only; it is not every area of Pakistan.
 */
@Component
@Order(1)
public class DataInitializer implements CommandLineRunner {

    private final CityRepository cityRepository;
    private final AreaRepository areaRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(CityRepository cityRepository,
                           AreaRepository areaRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.cityRepository = cityRepository;
        this.areaRepository = areaRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (cityRepository.count() == 0) {
            for (Map.Entry<String, List<String>> entry : citiesAndAreas().entrySet()) {
                City city = cityRepository.save(new City(entry.getKey()));
                for (String areaName : entry.getValue()) {
                    areaRepository.save(new Area(city, areaName));
                }
            }
        }

        if (!userRepository.existsByEmail("admin@waste.com")) {
            userRepository.save(new User(
                    "System Admin",
                    "admin@waste.com",
                    passwordEncoder.encode("Admin@123"),
                    Role.ADMIN,
                    null));
        }
    }

    private Map<String, List<String>> citiesAndAreas() {
        Map<String, List<String>> data = new LinkedHashMap<>();
        data.put("Karachi", List.of("Saddar", "Clifton", "DHA", "Gulshan-e-Iqbal", "Gulistan-e-Johar",
                "North Nazimabad", "Korangi", "Malir", "Landhi"));
        data.put("Lahore", List.of("Gulberg", "Model Town", "Johar Town", "DHA Lahore", "Iqbal Town",
                "Shadman", "Samanabad", "Wapda Town", "Bahria Town Lahore"));
        data.put("Islamabad", List.of("Blue Area", "F-6", "F-7", "F-8", "G-9", "G-10", "G-11", "I-8", "E-11"));
        data.put("Rawalpindi", List.of("Saddar", "Satellite Town", "Chaklala", "Committee Chowk",
                "Raja Bazaar", "Bahria Town Rawalpindi", "Westridge", "Adiala Road"));
        data.put("Faisalabad", List.of("D Ground", "People's Colony", "Madina Town", "Samanabad",
                "Jinnah Colony", "Susan Road"));
        data.put("Multan", List.of("Multan Cantt", "Gulgasht Colony", "Shah Rukn-e-Alam Colony",
                "Bosan Road", "Nawan Shehr"));
        data.put("Peshawar", List.of("Hayatabad", "University Town", "Saddar", "Gulbahar",
                "Peshawar Cantt", "Dalazak Road"));
        data.put("Quetta", List.of("Satellite Town", "Jinnah Town", "Brewery Road", "Sariab Road",
                "Quetta Cantt"));
        data.put("Hyderabad", List.of("Qasimabad", "Latifabad", "Hirabad", "Autobhan Road",
                "Hyderabad Cantt"));
        data.put("Gujranwala", List.of("Model Town", "Satellite Town", "Citi Housing", "Wapda Town",
                "Gujranwala Cantt"));
        data.put("Sialkot", List.of("Sialkot Cantt", "Paris Road", "Kashmir Road", "Defence Road"));
        return data;
    }
}
