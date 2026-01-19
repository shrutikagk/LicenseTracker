package com.prodapt.License_Tracker.Repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.prodapt.License_Tracker.Entity.Device;
import com.prodapt.License_Tracker.Entity.DeviceStatus;

import java.util.List;

public interface DeviceRepo extends JpaRepository<Device, String> {

    List<Device> findByStatus(DeviceStatus status);

    boolean existsByIpAddress(String ipAddress);
}
