package com.wastemgmt.controller;

import com.wastemgmt.dto.PickupRequestForm;
import com.wastemgmt.model.PickupRequest;
import com.wastemgmt.model.TimeSlot;
import com.wastemgmt.model.WasteType;
import com.wastemgmt.service.AreaService;
import com.wastemgmt.service.PickupService;
import com.wastemgmt.service.RewardService;
import com.wastemgmt.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/citizen")
public class CitizenController {

    private final UserService userService;
    private final PickupService pickupService;
    private final RewardService rewardService;
    private final AreaService areaService;

    public CitizenController(UserService userService,
                             PickupService pickupService,
                             RewardService rewardService,
                             AreaService areaService) {
        this.userService = userService;
        this.pickupService = pickupService;
        this.rewardService = rewardService;
        this.areaService = areaService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        model.addAttribute("user", userService.getByEmail(principal.getName()));
        model.addAttribute("requests", pickupService.getCitizenRequests(principal.getName()));
        model.addAttribute("points", rewardService.getTotalPoints(principal.getName()));
        return "citizen/dashboard";
    }

    @GetMapping("/rewards")
    public String rewards(Principal principal, Model model) {
        model.addAttribute("points", rewardService.getTotalPoints(principal.getName()));
        model.addAttribute("history", rewardService.getHistory(principal.getName()));
        return "citizen/rewards";
    }

    @GetMapping("/pickup/new")
    public String newPickupForm(Principal principal, Model model) {
        PickupRequestForm form = new PickupRequestForm();
        var ownArea = userService.getByEmail(principal.getName()).getArea();
        if (ownArea != null) {
            form.setAreaId(ownArea.getId()); // the citizen's own area is pre-selected
        }
        model.addAttribute("pickupRequestForm", form);
        addFormOptions(model, principal);
        return "citizen/pickup-form";
    }

    @PostMapping("/pickup")
    public String createPickup(@Valid @ModelAttribute("pickupRequestForm") PickupRequestForm form,
                               BindingResult result,
                               Principal principal,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        // A slot that has already finished today cannot be booked.
        if (!result.hasErrors() && form.getTimeSlot().hasEndedOn(form.getScheduledDate(), LocalDateTime.now())) {
            result.rejectValue("timeSlot", "timeSlot.ended",
                    "This time slot has already passed today. Choose a later slot or another date.");
        }
        if (result.hasErrors()) {
            addFormOptions(model, principal);
            return "citizen/pickup-form";
        }
        PickupRequest created;
        try {
            created = pickupService.createRequest(principal.getName(), form);
        } catch (IllegalArgumentException e) {
            result.rejectValue("areaId", "areaId.invalid", e.getMessage());
            addFormOptions(model, principal);
            return "citizen/pickup-form";
        }

        String message = created.getAssignedCollector() == null
                ? "Your request was submitted, but no collector is registered in "
                  + created.getArea().getFullName() + " yet. It will wait until one is available."
                : "Your pickup request has been submitted.";
        redirectAttributes.addFlashAttribute("success", message);
        return "redirect:/citizen/dashboard";
    }

    private void addFormOptions(Model model, Principal principal) {
        model.addAttribute("wasteTypes", WasteType.values());
        model.addAttribute("timeSlots", TimeSlot.values());
        var area = userService.getByEmail(principal.getName()).getArea();
        model.addAttribute("userCity", area == null ? null : area.getCity().getName());
        // Only the areas of the citizen's own city can be chosen.
        model.addAttribute("areas", area == null ? java.util.List.of()
                : areaService.findAll().stream()
                        .filter(a -> a.getCity().getId().equals(area.getCity().getId()))
                        .toList());
    }
}
