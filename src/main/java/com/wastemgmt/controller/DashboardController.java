package com.wastemgmt.controller;

import com.wastemgmt.model.User;
import com.wastemgmt.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class DashboardController {

    private final UserService userService;

    public DashboardController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    /** After login, send each user to the dashboard of their own role. */
    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {
        if (hasRole(authentication, "ROLE_ADMIN")) {
            return "redirect:/admin/dashboard";
        }
        if (hasRole(authentication, "ROLE_COLLECTOR")) {
            return "redirect:/collector/dashboard";
        }
        return "redirect:/citizen/dashboard";
    }

    @GetMapping("/citizen/dashboard")
    public String citizenDashboard(Principal principal, Model model) {
        model.addAttribute("user", userService.getByEmail(principal.getName()));
        return "citizen/dashboard";
    }

    @GetMapping("/collector/dashboard")
    public String collectorDashboard(Principal principal, Model model) {
        model.addAttribute("user", userService.getByEmail(principal.getName()));
        return "collector/dashboard";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Principal principal, Model model) {
        User user = userService.getByEmail(principal.getName());
        model.addAttribute("user", user);
        return "admin/dashboard";
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(role));
    }
}
