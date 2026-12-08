package com.wastemgmt.controller;

import com.wastemgmt.dto.DumpingReportForm;
import com.wastemgmt.service.DumpingReportService;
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

/** Citizen side of illegal dumping reports (Feature 5). */
@Controller
@RequestMapping("/citizen/reports")
public class DumpingReportController {

    private final DumpingReportService reportService;
    private final UserService userService;

    public DumpingReportController(DumpingReportService reportService, UserService userService) {
        this.reportService = reportService;
        this.userService = userService;
    }

    @GetMapping
    public String myReports(Principal principal, Model model) {
        model.addAttribute("reports", reportService.listForReporter(principal.getName()));
        return "citizen/my-reports";
    }

    @GetMapping("/new")
    public String newReportForm(Principal principal, Model model) {
        model.addAttribute("dumpingReportForm", new DumpingReportForm());
        addCity(model, principal);
        return "citizen/report-form";
    }

    @PostMapping
    public String submit(@Valid @ModelAttribute("dumpingReportForm") DumpingReportForm form,
                         BindingResult result,
                         Principal principal,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            addCity(model, principal);
            return "citizen/report-form";
        }
        reportService.submit(principal.getName(), form);
        redirectAttributes.addFlashAttribute("success", "Thank you. Your report has been sent to the admin.");
        return "redirect:/citizen/reports";
    }

    private void addCity(Model model, Principal principal) {
        var area = userService.getByEmail(principal.getName()).getArea();
        model.addAttribute("userCity", area == null ? null : area.getCity().getName());
    }
}
