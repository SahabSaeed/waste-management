package com.wastemgmt.controller;

import com.wastemgmt.service.WasteGuideService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/guide")
public class GuideController {

    private final WasteGuideService wasteGuideService;

    public GuideController(WasteGuideService wasteGuideService) {
        this.wasteGuideService = wasteGuideService;
    }

    @GetMapping
    public String search(@RequestParam(name = "q", required = false) String query, Model model) {
        model.addAttribute("q", query == null ? "" : query);
        model.addAttribute("items", wasteGuideService.search(query));
        return "guide/search";
    }
}
