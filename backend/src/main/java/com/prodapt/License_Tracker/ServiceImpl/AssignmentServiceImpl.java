package com.prodapt.License_Tracker.ServiceImpl;

import com.prodapt.License_Tracker.DTO.AssignmentRequestDTO;
import com.prodapt.License_Tracker.DTO.AssignmentResponseDTO;
import com.prodapt.License_Tracker.Entity.*;
import com.prodapt.License_Tracker.Exception.ResourceNotFoundException;
import com.prodapt.License_Tracker.Repository.DeviceLicenseRepo;
import com.prodapt.License_Tracker.Repository.DeviceRepo;
import com.prodapt.License_Tracker.Repository.LicenseRepo;
import com.prodapt.License_Tracker.Service.AssignmentService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AssignmentServiceImpl implements AssignmentService {

    private final DeviceRepo deviceRepo;
    private final LicenseRepo licenseRepo;
    private final DeviceLicenseRepo deviceLicenseRepo;

    public AssignmentServiceImpl(
            DeviceRepo deviceRepo,
            LicenseRepo licenseRepo,
            DeviceLicenseRepo deviceLicenseRepo) {

        this.deviceRepo = deviceRepo;
        this.licenseRepo = licenseRepo;
        this.deviceLicenseRepo = deviceLicenseRepo;
    }

    // ================= ASSIGN =================
    @Override
    public AssignmentResponseDTO assignLicenseToDevice(AssignmentRequestDTO dto) {

        Device device = deviceRepo.findById(dto.getDeviceId())
                .orElseThrow(() -> new ResourceNotFoundException("Device not found"));

        License license = licenseRepo.findById(dto.getLicenseId())
                .orElseThrow(() -> new ResourceNotFoundException("License not found"));

        if (deviceLicenseRepo.findByDeviceAndLicenseAndStatus(
                device, license, AssignmentStatus.ACTIVE).isPresent()) {
            throw new IllegalArgumentException("Already assigned");
        }

        long usage = deviceLicenseRepo.countByLicenseAndStatus(
                license, AssignmentStatus.ACTIVE);

        if (usage >= license.getMaxUsage()) {
            throw new IllegalArgumentException("Usage limit exceeded");
        }

        DeviceLicense dl = new DeviceLicense();
        dl.setDevice(device);
        dl.setLicense(license);
        dl.setAssignedAt(LocalDateTime.now());
        dl.setStatus(AssignmentStatus.ACTIVE);

        deviceLicenseRepo.save(dl);

        license.setCurrentUsage(license.getCurrentUsage() + 1);
        licenseRepo.save(license);

        return mapToResponseDTO(dl);
    }

    // ================= RELEASE =================
    @Override
    public AssignmentResponseDTO releaseLicenseFromDevice(Long id) {

        DeviceLicense dl = deviceLicenseRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        if (dl.getStatus() == AssignmentStatus.RELEASED) {
            throw new IllegalArgumentException("Already released");
        }

        dl.setStatus(AssignmentStatus.RELEASED);
        dl.setReleasedAt(LocalDateTime.now());

        License license = dl.getLicense();
        license.setCurrentUsage(Math.max(0, license.getCurrentUsage() - 1));

        licenseRepo.save(license);
        deviceLicenseRepo.save(dl);

        return mapToResponseDTO(dl);
    }

    // ================= DELETE =================
    @Override
    @Transactional
    public void deleteAssignment(Long id) {

        DeviceLicense dl = deviceLicenseRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        if (dl.getStatus() == AssignmentStatus.ACTIVE) {
            License license = dl.getLicense();
            license.setCurrentUsage(
                    Math.max(0, license.getCurrentUsage() - 1)
            );
            licenseRepo.save(license);
        }

        deviceLicenseRepo.delete(dl);
    }

    // ================= GET BY DEVICE =================
    @Override
    public List<AssignmentResponseDTO> getAssignmentsByDevice(String deviceId) {

        Device device = deviceRepo.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found"));

        return deviceLicenseRepo.findByDevice(device)
                .stream()
                .map(dl -> mapToResponseDTO(dl))
                .toList();
    }

    // ================= GET BY LICENSE =================
    @Override
    public List<AssignmentResponseDTO> getAssignmentsByLicense(String licenseId) {

        License license = licenseRepo.findById(licenseId)
                .orElseThrow(() -> new ResourceNotFoundException("License not found"));

        return deviceLicenseRepo.findByLicense(license)
                .stream()
                .map(dl -> mapToResponseDTO(dl))
                .toList();
    }

    // ================= GET ALL =================
    @Override
    public List<AssignmentResponseDTO> getAllAssignments() {
        return deviceLicenseRepo.findAll()
                .stream()
                .map(dl -> mapToResponseDTO(dl))
                .toList();
    }

    // ================= MAPPER =================
    private AssignmentResponseDTO mapToResponseDTO(DeviceLicense dl) {

        AssignmentResponseDTO dto = new AssignmentResponseDTO();
        dto.setAssignmentId(dl.getId());
        dto.setDeviceId(dl.getDevice().getDeviceId());
        dto.setLicenseId(dl.getLicense().getLicenseId());
        dto.setStatus(dl.getStatus().name());
        dto.setAssignedAt(dl.getAssignedAt().toString());

        if (dl.getReleasedAt() != null) {
            dto.setReleasedAt(dl.getReleasedAt().toString());
        }

        return dto;
    }
}
