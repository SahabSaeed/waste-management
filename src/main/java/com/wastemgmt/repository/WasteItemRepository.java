package com.wastemgmt.repository;

import com.wastemgmt.model.WasteItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WasteItemRepository extends JpaRepository<WasteItem, Long> {

    List<WasteItem> findByNameContainingIgnoreCaseOrderByNameAsc(String name);

    List<WasteItem> findAllByOrderByNameAsc();
}
