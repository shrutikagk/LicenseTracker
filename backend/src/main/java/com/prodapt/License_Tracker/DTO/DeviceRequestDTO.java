package com.prodapt.License_Tracker.DTO;

import jakarta.validation.constraints.NotBlank;

public class DeviceRequestDTO {

    @NotBlank(message = "Device ID is required")
    private String deviceId;

    @NotBlank(message = "IP Address is required")
    private String ipAddress;

    @NotBlank(message = "Device type is required")
    private String type;

    @NotBlank(message = "Location is required")
    private String location;

    private String model;

    @NotBlank(message = "Status is required")
    private String status;

    // ✅ Correct Getters and Setters

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
