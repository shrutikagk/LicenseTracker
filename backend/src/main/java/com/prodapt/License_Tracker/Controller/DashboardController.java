package com.prodapt.License_Tracker.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @GetMapping("/summary")
    public Map<String, Object> getDashboardSummary() {

        // TEMP hardcoded data (we'll wire real services later)
        return Map.of(
            "totalDevices", 10,
            "totalLicenses", 5,
            "expiringLicenses", 2,
            "nonCompliantDevices", 1
        );
    }
}
