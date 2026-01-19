package com.prodapt.License_Tracker.DTO;

import jakarta.validation.constraints.NotBlank;

public class AssignmentRequestDTO {

    @NotBlank(message = "Device ID is required")
    private String deviceId;

    @NotBlank(message = "License ID is required")
    private String licenseId;

    // ---- getters & setters ----

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getLicenseId() {
        return licenseId;
    }

    public void setLicenseId(String licenseId) {
        this.licenseId = licenseId;
    }
}
