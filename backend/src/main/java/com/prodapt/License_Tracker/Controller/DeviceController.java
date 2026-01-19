package com.prodapt.License_Tracker.Controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.prodapt.License_Tracker.DTO.LifecycleUpdateRequestDTO;
import com.prodapt.License_Tracker.Entity.AuditLog;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.prodapt.License_Tracker.DTO.DeviceRequestDTO;
import com.prodapt.License_Tracker.DTO.DeviceResponseDTO;
import com.prodapt.License_Tracker.Entity.Action;
import com.prodapt.License_Tracker.Entity.EntityType;
import com.prodapt.License_Tracker.ServiceImpl.AuditLogService;
import com.prodapt.License_Tracker.Service.DeviceService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
@RestController
@RequestMapping("/api/devices")
@Tag(name = "Device Management", description = "APIs for managing network devices")
@SecurityRequirement(name = "bearerAuth")
public class DeviceController {

    private final DeviceService deviceService;
    private final AuditLogService auditLogService;

    public DeviceController(DeviceService deviceService, AuditLogService auditLogService) {
        this.deviceService = deviceService;
        this.auditLogService = auditLogService;
    }

    @GetMapping
    @Operation(summary = "Get all devices", description = "Retrieve all network devices")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'AUDITOR')")
    public ResponseEntity<List<DeviceResponseDTO>> getAllDevices() {
        List<DeviceResponseDTO> devices = deviceService.getAllDevices();
        return ResponseEntity.ok(devices);
    }

    @GetMapping("/{deviceId}")
    @Operation(summary = "Get device by ID", description = "Retrieve a specific device by its ID")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'AUDITOR')")
    public ResponseEntity<DeviceResponseDTO> getDeviceById(@PathVariable String deviceId) {
        DeviceResponseDTO device = deviceService.getDeviceById(deviceId);
        return ResponseEntity.ok(device);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get devices by status", description = "Retrieve devices filtered by status (ACTIVE, MAINTENANCE, OBSOLETE, DECOMMISSIONED)")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'AUDITOR')")
    public ResponseEntity<List<DeviceResponseDTO>> getDevicesByStatus(@PathVariable String status) {
        List<DeviceResponseDTO> devices = deviceService.getDevicesByStatus(status);
        return ResponseEntity.ok(devices);
    }

    @PostMapping
    @Operation(summary = "Add new device", description = "Create a new network device. Requires ADMIN or USER role.")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<DeviceResponseDTO> addDevice(@Valid @RequestBody DeviceRequestDTO request) {
        DeviceResponseDTO savedDevice = deviceService.addDevice(request);

        // Audit log - CREATE
        auditLogService.logAction(
                EntityType.DEVICE,
                savedDevice.getDeviceId(),
                Action.CREATE,
                savedDevice
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(savedDevice);
    }

    @PutMapping("/{deviceId}")
    @Operation(
            summary = "Update device",
            description = "Update an existing device. Requires ADMIN or USER role."
    )
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<DeviceResponseDTO> updateDevice(
            @PathVariable String deviceId,
            @Valid @RequestBody DeviceRequestDTO request) {

        // 1️⃣ Fetch existing device (DTO, safe)
        DeviceResponseDTO existingDevice = deviceService.getDeviceById(deviceId);

        // 2️⃣ Update device
        DeviceResponseDTO updatedDevice = deviceService.updateDevice(deviceId, request);

        // 3️⃣ Track changes (NULL-SAFE)
        Map<String, Object> changes = new HashMap<>();

        if (!Objects.equals(existingDevice.getStatus(), updatedDevice.getStatus())) {
            changes.put("status", Map.of(
                    "old", existingDevice.getStatus(),
                    "new", updatedDevice.getStatus()
            ));
        }

        if (!Objects.equals(existingDevice.getLocation(), updatedDevice.getLocation())) {
            changes.put("location", Map.of(
                    "old", existingDevice.getLocation(),
                    "new", updatedDevice.getLocation()
            ));
        }

        if (!Objects.equals(existingDevice.getIpAddress(), updatedDevice.getIpAddress())) {
            changes.put("ipAddress", Map.of(
                    "old", existingDevice.getIpAddress(),
                    "new", updatedDevice.getIpAddress()
            ));
        }

        if (!Objects.equals(existingDevice.getType(), updatedDevice.getType())) {
            changes.put("type", Map.of(
                    "old", existingDevice.getType(),
                    "new", updatedDevice.getType()
            ));
        }

        if (!Objects.equals(existingDevice.getModel(), updatedDevice.getModel())) {
            changes.put("model", Map.of(
                    "old", existingDevice.getModel(),
                    "new", updatedDevice.getModel()
            ));
        }

        // 4️⃣ Audit log (safe even if no changes)
        auditLogService.logAction(
                EntityType.DEVICE,
                deviceId,
                Action.UPDATE,
                changes.isEmpty() ? "No changes detected" : changes
        );

        // 5️⃣ Return updated device
        return ResponseEntity.ok(updatedDevice);
    }

    @DeleteMapping("/{deviceId}")
    @Operation(summary = "Delete device", description = "Remove a device from the system. Requires ADMIN or USER role.")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Map<String, String>> deleteDevice(@PathVariable String deviceId) {
        // Get device info before deletion
        DeviceResponseDTO device = deviceService.getDeviceById(deviceId);

        // Delete the device
        deviceService.deleteDevice(deviceId);

        // Audit log - DELETE
        auditLogService.logAction(
                EntityType.DEVICE,
                deviceId,
                Action.DELETE,
                "Deleted device: " + device.getDeviceId() +
                        " (Type: " + device.getType() +
                        ", Location: " + device.getLocation() + ")"
        );

        Map<String, String> response = new HashMap<>();
        response.put("message", "Device deleted successfully");
        response.put("deviceId", deviceId);

        return ResponseEntity.ok(response);
    }
    @GetMapping("/{deviceId}/lifecycle-history")
    @PreAuthorize("hasAnyRole('ADMIN','USER','AUDITOR')")
    public ResponseEntity<List<AuditLog>> getLifecycleHistory(
            @PathVariable String deviceId
    ) {
        return ResponseEntity.ok(
                auditLogService.getAuditLogsForEntity(EntityType.DEVICE, deviceId)
        );
    }

    @PutMapping("/{id}/lifecycle")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateLifecycle(
            @PathVariable String id,
            @RequestBody LifecycleUpdateRequestDTO request
    ) {
        deviceService.updateLifecycle(id, request);

        auditLogService.logAction(
                EntityType.DEVICE,
                id,
                Action.UPDATE,
                Map.of(
                        "lifecycle", Map.of(
                                "new", request.getLifecycle()
                        ),
                        "note", request.getNote()
                )
        );

        return ResponseEntity.ok().build();
    }


}