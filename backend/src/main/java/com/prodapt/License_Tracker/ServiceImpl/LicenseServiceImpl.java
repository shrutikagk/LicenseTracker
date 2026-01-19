package com.prodapt.License_Tracker.ServiceImpl;

import com.prodapt.License_Tracker.DTO.*;
import com.prodapt.License_Tracker.Entity.*;
import com.prodapt.License_Tracker.Exception.ResourceNotFoundException;
import com.prodapt.License_Tracker.Repository.LicenseRepo;
import com.prodapt.License_Tracker.Service.LicenseService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LicenseServiceImpl implements LicenseService {

    private final LicenseRepo licenseRepo;

    public LicenseServiceImpl(LicenseRepo licenseRepo) {
        this.licenseRepo = licenseRepo;
    }

    @Override
    public LicenseResponseDTO createLicense(LicenseRequestDTO dto) {

        if (licenseRepo.existsByLicenseId(dto.getLicenseId())) {
            throw new IllegalArgumentException("License ID already exists");
        }

        if (licenseRepo.existsByLicenseKey(dto.getLicenseKey())) {
            throw new IllegalArgumentException("License key already exists");
        }

        if (dto.getValidTo().isBefore(dto.getValidFrom())) {
            throw new IllegalArgumentException("Valid To must be after Valid From");
        }

        License license = new License();

        // ✅ MANUAL ID
        license.setLicenseId(dto.getLicenseId());

        license.setLicenseKey(dto.getLicenseKey());
        license.setVendorName(dto.getVendorName());
        license.setSoftwareName(dto.getSoftwareName());

        license.setLicenseType(
            LicenseType.valueOf(dto.getLicenseType().trim().toUpperCase())
        );

        license.setValidFrom(dto.getValidFrom());
        license.setValidTo(dto.getValidTo());
        license.setMaxUsage(dto.getMaxUsage());

        license.setCurrentUsage(0);
        license.setStatus(
            LocalDate.now().isAfter(dto.getValidTo())
                ? LicenseStatus.EXPIRED
                : LicenseStatus.ACTIVE
        );

        return mapToResponse(licenseRepo.save(license));
    }

    @Override
    public LicenseResponseDTO updateLicense(String id, LicenseRequestDTO dto) {

        License license = licenseRepo.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("License not found: " + id)
            );

        license.setVendorName(dto.getVendorName());
        license.setSoftwareName(dto.getSoftwareName());
        license.setLicenseType(
            LicenseType.valueOf(dto.getLicenseType().trim().toUpperCase())
        );
        license.setValidFrom(dto.getValidFrom());
        license.setValidTo(dto.getValidTo());
        license.setMaxUsage(dto.getMaxUsage());

        return mapToResponse(licenseRepo.save(license));
    }

    @Override
    public LicenseResponseDTO getLicenseById(String id) {
        return mapToResponse(
            licenseRepo.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException("License not found: " + id)
                )
        );
    }

    @Override
    public List<LicenseResponseDTO> getAllLicenses() {
        return licenseRepo.findAll()
            .stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    @Override
    public void deleteLicense(String id) {
        licenseRepo.deleteById(id);
    }

    private LicenseResponseDTO mapToResponse(License l) {
        LicenseResponseDTO dto = new LicenseResponseDTO();
        dto.setLicenseId(l.getLicenseId());
        dto.setLicenseKey(l.getLicenseKey());
        dto.setVendorName(l.getVendorName());
        dto.setSoftwareName(l.getSoftwareName());
        dto.setLicenseType(l.getLicenseType().name());
        dto.setStatus(l.getStatus().name());
        dto.setValidFrom(l.getValidFrom());
        dto.setValidTo(l.getValidTo());
        dto.setMaxUsage(l.getMaxUsage());
        dto.setCurrentUsage(l.getCurrentUsage());
        return dto;
    }

	@Override
	public LicenseResponseDTO updateLicens(String id, LicenseRequestDTO dto) {
		// TODO Auto-generated method stub
		return null;
	}
}


