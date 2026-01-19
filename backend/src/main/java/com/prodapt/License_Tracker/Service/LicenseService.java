package com.prodapt.License_Tracker.Service;

import java.util.List;

import com.prodapt.License_Tracker.DTO.LicenseRequestDTO;
import com.prodapt.License_Tracker.DTO.LicenseResponseDTO;

public interface LicenseService {

    LicenseResponseDTO createLicense(LicenseRequestDTO dto);

    LicenseResponseDTO updateLicens(String id, LicenseRequestDTO dto);

    LicenseResponseDTO getLicenseById(String licenseId);

    List<LicenseResponseDTO> getAllLicenses();

    void deleteLicense(String licenseId);

	LicenseResponseDTO updateLicense(String id, LicenseRequestDTO dto);
}
