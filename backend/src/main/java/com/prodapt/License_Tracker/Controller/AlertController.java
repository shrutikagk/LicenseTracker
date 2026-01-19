package com.prodapt.License_Tracker.Controller;

import com.prodapt.License_Tracker.Service.AlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
    @Autowired
    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @PostMapping("/send-email")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<?> sendEmailAlert(
            @RequestParam(defaultValue = "15") int days
    ) {
        alertService.sendExpiryEmail(days);
        return ResponseEntity.ok(
                Map.of("message", "Alert email sent successfully")
        );
    }
}
