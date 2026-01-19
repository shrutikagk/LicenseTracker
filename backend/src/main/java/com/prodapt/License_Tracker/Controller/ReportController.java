package com.prodapt.License_Tracker.Controller;

import com.prodapt.License_Tracker.Service.ReportService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasAnyRole('ADMIN','AUDITOR')")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/licenses/expiry")
    public void licenseExpiry(HttpServletResponse response) {
        reportService.generateLicenseExpiryReport(response);
    }

    @GetMapping("/licenses/usage")
    public void licenseUsage(HttpServletResponse response) {
        reportService.generateLicenseUsageReport(response);
    }

    @GetMapping("/devices/licenses")
    public void deviceLicense(HttpServletResponse response) {
        reportService.generateDeviceLicenseReport(response);
    }

    @GetMapping("/audit")
    public void audit(HttpServletResponse response) {
        reportService.generateAuditReport(response);
    }
}
