package com.wastemgmt.controller;

import com.wastemgmt.dto.RegistrationForm;
import com.wastemgmt.exception.EmailAlreadyExistsException;
import com.wastemgmt.service.AreaService;
import com.wastemgmt.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserService userService;
    private final AreaService areaService;

    public AuthController(UserService userService, AreaService areaService) {
        this.userService = userService;
        this.areaService = areaService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        addLocations(model);
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm form,
                           BindingResult result,
                           Model model) {
        if (!result.hasErrors()) {
            try {
                userService.register(form);
                return "redirect:/login?registered";
            } catch (EmailAlreadyExistsException e) {
                result.rejectValue("email", "email.duplicate", e.getMessage());
            } catch (IllegalArgumentException e) {
                result.reject("registration.invalid", e.getMessage());
            }
        }
        addLocations(model);
        return "register";
    }

    private void addLocations(Model model) {
        model.addAttribute("cities", areaService.findAllCities());
        model.addAttribute("areas", areaService.findAll());
    }
}
