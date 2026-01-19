package com.prodapt.License_Tracker.Repository;

import com.prodapt.License_Tracker.Entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface LicenseRepo extends JpaRepository<License, String> {

    boolean existsByLicenseKey(String licenseKey);
    boolean existsByLicenseId(String licenseId);

    List<License> findByStatus(LicenseStatus status);
    List<License> findByValidToBetween(LocalDate start, LocalDate end);
}
