package com.wastemgmt.repository;

import com.wastemgmt.model.ConversionFactor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConversionFactorRepository extends JpaRepository<ConversionFactor, Long> {

    Optional<ConversionFactor> findByName(String name);

    List<ConversionFactor> findAllByOrderByIdAsc();
}
