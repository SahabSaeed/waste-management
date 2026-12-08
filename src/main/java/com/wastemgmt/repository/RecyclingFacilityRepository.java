package com.wastemgmt.repository;

import com.wastemgmt.model.City;
import com.wastemgmt.model.RecyclingFacility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RecyclingFacilityRepository extends JpaRepository<RecyclingFacility, Long> {

    @Query("""
            select f from RecyclingFacility f
            join fetch f.area a join fetch a.city c
            order by c.name, a.name, f.name
            """)
    List<RecyclingFacility> findAllWithArea();

    @Query("""
            select f from RecyclingFacility f
            join fetch f.area a join fetch a.city c
            where c = :city
            order by a.name, f.name
            """)
    List<RecyclingFacility> findByCity(@Param("city") City city);
}
