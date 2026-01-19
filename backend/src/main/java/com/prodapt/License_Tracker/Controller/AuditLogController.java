package com.prodapt.License_Tracker.Controller;

import com.prodapt.License_Tracker.Entity.Action;
import com.prodapt.License_Tracker.Entity.AuditLog;
import com.prodapt.License_Tracker.Entity.EntityType;
import com.prodapt.License_Tracker.ServiceImpl.AuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
@Tag(name = "Audit Logs", description = "APIs for viewing audit trails")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN', 'AUDITOR')")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    @Operation(summary = "Get all audit logs", description = "Retrieve all audit logs ordered by timestamp")
    public ResponseEntity<List<AuditLog>> getAllAuditLogs() {
        List<AuditLog> logs = auditLogService.getAllAuditLogs();
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/recent")
    @Operation(summary = "Get recent audit logs", description = "Retrieve last 50 audit logs")
    public ResponseEntity<List<AuditLog>> getRecentAuditLogs() {
        List<AuditLog> logs = auditLogService.getRecentAuditLogs();
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/user/{username}")
    @Operation(summary = "Get audit logs by username", description = "Retrieve audit logs for a specific user")
    public ResponseEntity<List<AuditLog>> getAuditLogsByUsername(@PathVariable String username) {
        List<AuditLog> logs = auditLogService.getAuditLogsByUsername(username);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/entity-type/{entityType}")
    @Operation(summary = "Get audit logs by entity type", description = "Retrieve audit logs for specific entity type (DEVICE, LICENSE, etc.)")
    public ResponseEntity<List<AuditLog>> getAuditLogsByEntityType(@PathVariable EntityType entityType) {
        List<AuditLog> logs = auditLogService.getAuditLogsByEntityType(entityType);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/entity/{entityType}/{entityId}")
    @Operation(summary = "Get audit logs for specific entity", description = "Retrieve audit logs for a specific device, license, etc.")
    public ResponseEntity<List<AuditLog>> getAuditLogsForEntity(
            @PathVariable EntityType entityType,
            @PathVariable String entityId) {
        List<AuditLog> logs = auditLogService.getAuditLogsForEntity(entityType, entityId);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/action/{action}")
    @Operation(summary = "Get audit logs by action", description = "Retrieve audit logs for specific action (CREATE, UPDATE, DELETE)")
    public ResponseEntity<List<AuditLog>> getAuditLogsByAction(@PathVariable Action action) {
        List<AuditLog> logs = auditLogService.getAuditLogsByAction(action);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/date-range")
    @Operation(summary = "Get audit logs by date range", description = "Retrieve audit logs between two dates")
    public ResponseEntity<List<AuditLog>> getAuditLogsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<AuditLog> logs = auditLogService.getAuditLogsByDateRange(startDate, endDate);
        return ResponseEntity.ok(logs);
    }
}