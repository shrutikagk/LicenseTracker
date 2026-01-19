package com.prodapt.License_Tracker.Controller;

import com.prodapt.License_Tracker.DTO.AssignmentRequestDTO;
import com.prodapt.License_Tracker.DTO.AssignmentResponseDTO;
import com.prodapt.License_Tracker.Service.AssignmentService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @PostMapping
    public ResponseEntity<AssignmentResponseDTO> assignLicense(
            @Valid @RequestBody AssignmentRequestDTO dto) {
        return new ResponseEntity<>(
                assignmentService.assignLicenseToDevice(dto),
                HttpStatus.CREATED
        );
    }

    @PutMapping("/release/{assignmentId}")
    public ResponseEntity<AssignmentResponseDTO> releaseLicense(
            @PathVariable Long assignmentId) {
        return ResponseEntity.ok(
                assignmentService.releaseLicenseFromDevice(assignmentId)
        );
    }

    @GetMapping("/device/{deviceId}")
    public ResponseEntity<List<AssignmentResponseDTO>> getByDevice(
            @PathVariable String deviceId) {
        return ResponseEntity.ok(
                assignmentService.getAssignmentsByDevice(deviceId)
        );
    }

    @GetMapping("/license/{licenseId}")
    public ResponseEntity<List<AssignmentResponseDTO>> getByLicense(
            @PathVariable String licenseId) {
        return ResponseEntity.ok(
                assignmentService.getAssignmentsByLicense(licenseId)
        );
    }

    // ✅ THIS IS THE MISSING PIECE
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER','AUDITOR')")
    public ResponseEntity<List<AssignmentResponseDTO>> getAllAssignments() {
        return ResponseEntity.ok(
                assignmentService.getAllAssignments()
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<Void> deleteAssignment(@PathVariable Long id) {
        assignmentService.deleteAssignment(id);
        return ResponseEntity.noContent().build();
    }
}
