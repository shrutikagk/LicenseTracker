package com.prodapt.License_Tracker.Controller;

import com.prodapt.License_Tracker.DTO.*;
import com.prodapt.License_Tracker.Service.LicenseService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/licenses")
public class LicenseController {

    private final LicenseService licenseService;

    public LicenseController(LicenseService licenseService) {
        this.licenseService = licenseService;
    }

    @GetMapping
    public List<LicenseResponseDTO> getAll() {
        return licenseService.getAllLicenses();
    }

    @GetMapping("/{id}")
    public LicenseResponseDTO getById(@PathVariable String id) {
        return licenseService.getLicenseById(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public LicenseResponseDTO create(@Valid @RequestBody LicenseRequestDTO dto) {
        return licenseService.createLicense(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public LicenseResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody LicenseRequestDTO dto) {
        return licenseService.updateLicense(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public void delete(@PathVariable String id) {
        licenseService.deleteLicense(id);
    }
}
