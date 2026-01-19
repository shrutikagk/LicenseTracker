package com.prodapt.License_Tracker.DTO;

import java.time.LocalDateTime;

public class DeviceResponseDTO {
    private String deviceId;
    private String type;
    private String ipAddress;
    private String location;
    private String model;
    private String status;
    private LocalDateTime createdAt;

    // Getters and Setters
    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

}