package com.prodapt.License_Tracker.Service;

import com.prodapt.License_Tracker.DTO.DeviceRequestDTO;
import com.prodapt.License_Tracker.DTO.DeviceResponseDTO;

import com.prodapt.License_Tracker.DTO.LifecycleUpdateRequestDTO;
import jakarta.validation.Valid;

import java.util.List;

public interface DeviceService {

    DeviceResponseDTO addDevice(@Valid DeviceRequestDTO dto);

    DeviceResponseDTO updateDevice(String deviceId, @Valid DeviceRequestDTO dto);

    DeviceResponseDTO getDeviceById(String deviceId);

    List<DeviceResponseDTO> getAllDevices();

    List<DeviceResponseDTO> getDevicesByStatus(String status);

    void deleteDevice(String deviceId);

    void updateLifecycle(String id, LifecycleUpdateRequestDTO request);
}