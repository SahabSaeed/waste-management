package com.wastemgmt.controller;

import com.wastemgmt.dto.EnergyEstimate;
import com.wastemgmt.service.EnergyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;
import java.util.List;

/** Waste-to-energy potential dashboard (Feature 4), visible to every logged-in user. */
@Controller
@RequestMapping("/energy")
public class EnergyController {

    private final EnergyService energyService;

    public EnergyController(EnergyService energyService) {
        this.energyService = energyService;
    }

    @GetMapping
    public String dashboard(Principal principal, Model model) {
        List<EnergyEstimate> monthRows = energyService.byMonth();

        model.addAttribute("total", energyService.total());
        model.addAttribute("areaRows", energyService.byArea());
        model.addAttribute("monthRows", monthRows);
        model.addAttribute("monthLabels", monthRows.stream().map(EnergyEstimate::label).toList());
        model.addAttribute("monthBiogas",
                monthRows.stream().map(r -> Math.round(r.biogasM3() * 100) / 100.0).toList());
        model.addAttribute("factors", energyService.getFactors());
        model.addAttribute("facilities", energyService.facilitiesFor(principal.getName()));
        return "energy/dashboard";
    }
}
