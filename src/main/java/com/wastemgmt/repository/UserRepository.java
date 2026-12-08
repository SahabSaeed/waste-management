package com.wastemgmt.repository;

import com.wastemgmt.model.Area;
import com.wastemgmt.model.Role;
import com.wastemgmt.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRoleAndArea(Role role, Area area);
}
