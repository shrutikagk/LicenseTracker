package com.prodapt.License_Tracker.ServiceImpl;

import com.prodapt.License_Tracker.DTO.DeviceRequestDTO;
import com.prodapt.License_Tracker.DTO.DeviceResponseDTO;
import com.prodapt.License_Tracker.DTO.LifecycleUpdateRequestDTO;
import com.prodapt.License_Tracker.Entity.Device;
import com.prodapt.License_Tracker.Entity.DeviceStatus;
import com.prodapt.License_Tracker.Entity.LifeCycleStatus;
import com.prodapt.License_Tracker.Entity.LifecycleRules;
import com.prodapt.License_Tracker.Exception.ResourceNotFoundException;
import com.prodapt.License_Tracker.Repository.DeviceRepo;
import com.prodapt.License_Tracker.Service.DeviceService;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepo deviceRepository;

    public DeviceServiceImpl(DeviceRepo deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    @Override
    public DeviceResponseDTO addDevice(@Valid DeviceRequestDTO dto) {

        if (dto.getIpAddress() == null || dto.getIpAddress().isBlank()) {
            throw new IllegalArgumentException("IP address must not be null");
        }

        if (dto.getStatus() == null || dto.getStatus().isBlank()) {
            throw new IllegalArgumentException("Device status must not be null");
        }

        if (deviceRepository.existsByIpAddress(dto.getIpAddress())) {
            throw new IllegalArgumentException("Device with this IP already exists");
        }

        Device device = new Device();
        device.setDeviceId(dto.getDeviceId());
        device.setIpAddress(dto.getIpAddress());
        device.setType(dto.getType());
        device.setLocation(dto.getLocation());
        device.setModel(dto.getModel());
        device.setStatus(DeviceStatus.valueOf(dto.getStatus().toUpperCase()));

        return mapToResponseDTO(deviceRepository.save(device));
    }

    @Override
    public DeviceResponseDTO updateDevice(String deviceId, @Valid DeviceRequestDTO dto) {

        Device device = getDeviceEntity(deviceId);
        
        if (dto.getStatus() == null || dto.getStatus().isBlank()) {
            throw new IllegalArgumentException("Device status must not be null");
        }

        // Update all fields
        device.setIpAddress(dto.getIpAddress());
        device.setType(dto.getType());
        device.setLocation(dto.getLocation());
        device.setModel(dto.getModel());
        device.setStatus(DeviceStatus.valueOf(dto.getStatus().toUpperCase()));

        return mapToResponseDTO(deviceRepository.save(device));
    }

    @Override
    public DeviceResponseDTO getDeviceById(String deviceId) {
        return mapToResponseDTO(getDeviceEntity(deviceId));
    }

    @Override
    public List<DeviceResponseDTO> getAllDevices() {
        List<Device> devices = deviceRepository.findAll();
        List<DeviceResponseDTO> response = new ArrayList<>();

        for (Device d : devices) {
            response.add(mapToResponseDTO(d));
        }

        return response;
    }

    @Override
    public List<DeviceResponseDTO> getDevicesByStatus(String status) {
        List<Device> devices = deviceRepository.findByStatus(DeviceStatus.valueOf(status.toUpperCase()));
        List<DeviceResponseDTO> response = new ArrayList<>();

        for (Device d : devices) {
            response.add(mapToResponseDTO(d));
        }

        return response;
    }

    @Override
    public void deleteDevice(String deviceId) {
        Device device = getDeviceEntity(deviceId);
        deviceRepository.delete(device);
    }

    // Helper methods
    private Device getDeviceEntity(String deviceId) {
        return deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found: " + deviceId));
    }

    private DeviceResponseDTO mapToResponseDTO(Device device) {
        DeviceResponseDTO dto = new DeviceResponseDTO();
        dto.setDeviceId(device.getDeviceId());
        dto.setIpAddress(device.getIpAddress());
        dto.setType(device.getType());
        dto.setLocation(device.getLocation());
        dto.setModel(device.getModel());
        dto.setStatus(device.getStatus().name());
        dto.setCreatedAt(LocalDateTime.parse(device.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)));

        return dto;
    }
    @Transactional
    public void updateLifecycle(String deviceId, LifecycleUpdateRequestDTO req) {

        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new RuntimeException("Device not found"));

        DeviceStatus oldStatus = device.getStatus();
        DeviceStatus newStatus = DeviceStatus.valueOf(req.getLifecycle());

        if (!LifecycleRules.isValid(oldStatus, newStatus)) {
            throw new IllegalStateException(
                    "Invalid lifecycle transition: " + oldStatus + " → " + newStatus
            );
        }

        device.setStatus(newStatus);
        device.setLifecycleNote(req.getNote());

        deviceRepository.save(device);
    }


}