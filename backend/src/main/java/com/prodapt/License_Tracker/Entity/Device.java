package com.prodapt.License_Tracker.Entity;


import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "devices")
public class Device {

    @Id
    @Column(name = "device_id", length = 30)
    private String deviceId;

    @Column(name = "ip_address", nullable = false, unique = true)
    private String ipAddress;

    @Column(name = "type", nullable = false)
    private String type;

    @Column(name = "location", nullable = false)
    private String location;

    @Column(name = "model")
    private String model;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DeviceStatus status;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @OneToMany(
    	    mappedBy = "device",
    	    cascade = CascadeType.ALL,
    	    orphanRemoval = true
    	)
    	private List<DeviceLicense> deviceLicense = new ArrayList<>();

    // ✅ ADD THESE
    private String lifecycleNote;


    public Device() {
    }

    public Device(String deviceId, String ipAddress, String type,
                  String location, String model, DeviceStatus status) {
        this.deviceId = deviceId;
        this.ipAddress = ipAddress;
        this.type = type;
        this.location = location;
        this.model = model;
        this.status = status;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // 🔹 Getters and Setters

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

    public DeviceStatus getStatus() {
        return status;
    }

    public void setStatus(DeviceStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getLifecycleNote() {
        return lifecycleNote;
    }

    public void setLifecycleNote(String lifecycleNote) {
        this.lifecycleNote = lifecycleNote;
    }

}