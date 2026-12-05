package com.wastemgmt.service;

import com.wastemgmt.dto.RegistrationForm;
import com.wastemgmt.exception.EmailAlreadyExistsException;
import com.wastemgmt.model.Area;
import com.wastemgmt.model.Role;
import com.wastemgmt.model.User;
import com.wastemgmt.repository.AreaRepository;
import com.wastemgmt.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AreaRepository areaRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       AreaRepository areaRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.areaRepository = areaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegistrationForm form) {
        // Admin accounts are created by the system only, never through the public form.
        if (form.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Admin accounts cannot be self-registered");
        }

        String email = form.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email);
        }

        Area area = areaRepository.findById(form.getAreaId())
                .orElseThrow(() -> new IllegalArgumentException("Selected area does not exist"));

        String hashedPassword = passwordEncoder.encode(form.getPassword());
        User user = new User(form.getFullName().trim(), email, hashedPassword, form.getRole(), area);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Logged-in user not found: " + email));
    }
}
