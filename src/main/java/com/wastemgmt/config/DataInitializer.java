package com.wastemgmt.config;

import com.wastemgmt.model.Area;
import com.wastemgmt.model.Role;
import com.wastemgmt.model.User;
import com.wastemgmt.repository.AreaRepository;
import com.wastemgmt.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Runs once at startup and inserts demo data if the database is empty.
 * Demo admin login: admin@waste.com / Admin@123
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final AreaRepository areaRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AreaRepository areaRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.areaRepository = areaRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (areaRepository.count() == 0) {
            for (String name : List.of("Zone A", "Zone B", "Zone C", "Zone D")) {
                areaRepository.save(new Area(name));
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
}
