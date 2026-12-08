package com.wastemgmt.repository;

import com.wastemgmt.model.Area;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AreaRepository extends JpaRepository<Area, Long> {

    @Query("select a from Area a join fetch a.city c order by c.name, a.name")
    List<Area> findAllWithCity();
}
