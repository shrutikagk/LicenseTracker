package com.prodapt.License_Tracker.Repository;

import com.prodapt.License_Tracker.Entity.AssignmentStatus;
import com.prodapt.License_Tracker.Entity.Device;
import com.prodapt.License_Tracker.Entity.DeviceLicense;
import com.prodapt.License_Tracker.Entity.License;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeviceLicenseRepo extends JpaRepository<DeviceLicense, Long> {

    // 🔹 Prevent duplicate ACTIVE assignment
    Optional<DeviceLicense> findByDeviceAndLicenseAndStatus(
            Device device,
            License license,
            AssignmentStatus status
    );

    // 🔹 Count active assignments for usage tracking
    long countByLicenseAndStatus(
            License license,
            AssignmentStatus status
    );

    // 🔹 Fetch assignments for reporting
    List<DeviceLicense> findByDevice(Device device);

    List<DeviceLicense> findByLicense(License license);
    List<DeviceLicense> findByDevice_DeviceId(String deviceId);

    long countByLicense_LicenseId(String licenseId);
}
