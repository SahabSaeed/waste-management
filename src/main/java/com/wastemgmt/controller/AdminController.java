package com.wastemgmt.controller;

import com.wastemgmt.dto.CityVolume;
import com.wastemgmt.exception.InvalidReportTransitionException;
import com.wastemgmt.exception.ReportNotFoundException;
import com.wastemgmt.service.AnalyticsService;
import com.wastemgmt.service.DumpingReportService;
import com.wastemgmt.service.EnergyService;
import com.wastemgmt.service.UserService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final AnalyticsService analyticsService;
    private final DumpingReportService reportService;
    private final EnergyService energyService;

    public AdminController(UserService userService,
                           AnalyticsService analyticsService,
                           DumpingReportService reportService,
                           EnergyService energyService) {
        this.userService = userService;
        this.analyticsService = analyticsService;
        this.reportService = reportService;
        this.energyService = energyService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        List<CityVolume> cityVolumes = analyticsService.getCityVolumes();
        double totalKg = cityVolumes.stream().mapToDouble(CityVolume::totalKg).sum();

        model.addAttribute("user", userService.getByEmail(principal.getName()));
        model.addAttribute("cityVolumes", cityVolumes);
        model.addAttribute("areaVolumes", analyticsService.getAreaVolumes());
        model.addAttribute("totalKg", totalKg);
        model.addAttribute("totalPickups", analyticsService.getTotalPickups());
        model.addAttribute("collectedPickups", analyticsService.getCollectedPickups());
        model.addAttribute("reportCounts", analyticsService.getReportStatusCounts());
        return "admin/dashboard";
    }

    // ---------- dumping reports ----------

    @GetMapping("/reports")
    public String reports(Model model) {
        model.addAttribute("reports", reportService.listAll());
        return "admin/reports";
    }

    @PostMapping("/reports/{id}/verify")
    public String verify(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            reportService.verify(id);
            redirectAttributes.addFlashAttribute("success", "Report verified.");
        } catch (InvalidReportTransitionException | ReportNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/reports";
    }

    @PostMapping("/reports/{id}/resolve")
    public String resolve(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            reportService.resolve(id);
            redirectAttributes.addFlashAttribute("success", "Report marked as resolved.");
        } catch (InvalidReportTransitionException | ReportNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/reports";
    }

    @PostMapping("/reports/{id}/reject")
    public String reject(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            reportService.reject(id);
            redirectAttributes.addFlashAttribute("success", "Report rejected.");
        } catch (InvalidReportTransitionException | ReportNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/reports";
    }

    @GetMapping("/reports/export.csv")
    public ResponseEntity<byte[]> exportCsv() {
        byte[] body = reportService.exportCsv().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=dumping-reports.csv")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(body);
    }

    // ---------- energy conversion factors ----------

    @GetMapping("/factors")
    public String factors(Model model) {
        model.addAttribute("factors", energyService.getFactors());
        return "admin/factors";
    }

    @PostMapping("/factors/{id}")
    public String updateFactor(@PathVariable Long id,
                               @RequestParam double value,
                               RedirectAttributes redirectAttributes) {
        try {
            energyService.updateFactor(id, value);
            redirectAttributes.addFlashAttribute("success", "Conversion factor updated.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/factors";
    }
}
