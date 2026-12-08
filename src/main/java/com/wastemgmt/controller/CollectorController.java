package com.wastemgmt.controller;

import com.wastemgmt.exception.InvalidStatusTransitionException;
import com.wastemgmt.exception.PickupNotFoundException;
import com.wastemgmt.service.PickupService;
import com.wastemgmt.service.UserService;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/collector")
public class CollectorController {

    private final UserService userService;
    private final PickupService pickupService;

    public CollectorController(UserService userService, PickupService pickupService) {
        this.userService = userService;
        this.pickupService = pickupService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        model.addAttribute("user", userService.getByEmail(principal.getName()));
        model.addAttribute("openRequests", pickupService.getOpenRequestsForCollector(principal.getName()));
        model.addAttribute("completedRequests", pickupService.getCompletedForCollector(principal.getName()));
        return "collector/dashboard";
    }

    @PostMapping("/requests/{id}/accept")
    public String accept(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        try {
            pickupService.acceptRequest(id, principal.getName());
            redirectAttributes.addFlashAttribute("success", "Request accepted.");
        } catch (ObjectOptimisticLockingFailureException e) {
            redirectAttributes.addFlashAttribute("error",
                    "Another collector has just accepted this request.");
        } catch (InvalidStatusTransitionException | PickupNotFoundException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/collector/dashboard";
    }

    @PostMapping("/requests/{id}/complete")
    public String complete(@PathVariable Long id,
                           @RequestParam double weightKg,
                           Principal principal,
                           RedirectAttributes redirectAttributes) {
        try {
            pickupService.completeRequest(id, principal.getName(), weightKg);
            redirectAttributes.addFlashAttribute("success", "Pickup marked as collected.");
        } catch (InvalidStatusTransitionException | PickupNotFoundException
                 | IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/collector/dashboard";
    }
}
