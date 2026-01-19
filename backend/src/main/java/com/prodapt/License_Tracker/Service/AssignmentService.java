package com.prodapt.License_Tracker.Service;

import com.prodapt.License_Tracker.DTO.AssignmentRequestDTO;
import com.prodapt.License_Tracker.DTO.AssignmentResponseDTO;

import java.util.List;

import org.jspecify.annotations.Nullable;

public interface AssignmentService {

    AssignmentResponseDTO assignLicenseToDevice(AssignmentRequestDTO dto);

    AssignmentResponseDTO releaseLicenseFromDevice(Long assignmentId);

    List<AssignmentResponseDTO> getAssignmentsByDevice(String deviceId);

    List<AssignmentResponseDTO> getAssignmentsByLicense(String licenseId);
    void deleteAssignment(Long assignmentId);

    List<AssignmentResponseDTO> getAllAssignments();

}
