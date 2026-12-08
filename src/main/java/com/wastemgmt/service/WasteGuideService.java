package com.wastemgmt.service;

import com.wastemgmt.model.WasteItem;
import com.wastemgmt.repository.WasteItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WasteGuideService {

    private final WasteItemRepository wasteItemRepository;

    public WasteGuideService(WasteItemRepository wasteItemRepository) {
        this.wasteItemRepository = wasteItemRepository;
    }

    /** Rule-based lookup: a blank query lists every item, otherwise match by name. */
    @Transactional(readOnly = true)
    public List<WasteItem> search(String query) {
        if (query == null || query.isBlank()) {
            return wasteItemRepository.findAllByOrderByNameAsc();
        }
        return wasteItemRepository.findByNameContainingIgnoreCaseOrderByNameAsc(query.trim());
    }
}
