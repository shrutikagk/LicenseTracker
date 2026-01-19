package com.prodapt.License_Tracker.ServiceImpl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.prodapt.License_Tracker.Entity.Action;
import com.prodapt.License_Tracker.Entity.AuditLog;
import com.prodapt.License_Tracker.Entity.EntityType;
import com.prodapt.License_Tracker.Repository.AuditLogRepo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AuditLogService {

    private final AuditLogRepo auditLogRepository;
    private final ObjectMapper objectMapper;

    public AuditLogService(AuditLogRepo auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Log an action to the audit log
     */
    public void logAction(EntityType entityType, String entityId, Action action, String details) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication != null ? authentication.getName() : "system";

            AuditLog auditLog = new AuditLog();
            auditLog.setUsername(username);
            auditLog.setEntityType(entityType);
            auditLog.setEntityId(entityId);
            auditLog.setAction(action);
            auditLog.setDetails(details);
            auditLog.setIpAddress(getClientIpAddress());
            auditLog.setTimestamp(LocalDateTime.now());

            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            // Log error but don't fail the main operation
            System.err.println("Failed to save audit log: " + e.getMessage());
        }
    }

    /**
     * Log action with object details (converts to JSON)
     */
    public void logAction(EntityType entityType, String entityId, Action action, Object object) {
        try {
            String details = objectMapper.writeValueAsString(object);
            logAction(entityType, entityId, action, details);
        } catch (JsonProcessingException e) {
            logAction(entityType, entityId, action, "Error serializing object: " + e.getMessage());
        }
    }

    /**
     * Log action with changes map
     */
    public void logActionWithChanges(EntityType entityType, String entityId, Action action, 
                                     Map<String, Object> changes) {
        logAction(entityType, entityId, action, changes);
    }

    /**
     * Get all audit logs
     */
    public List<AuditLog> getAllAuditLogs() {
        return auditLogRepository.findAllByOrderByTimestampDesc();
    }

    /**
     * Get audit logs by username
     */
    public List<AuditLog> getAuditLogsByUsername(String username) {
        return auditLogRepository.findByUsername(username);
    }

    /**
     * Get audit logs by entity type
     */
    public List<AuditLog> getAuditLogsByEntityType(EntityType entityType) {
        return auditLogRepository.findByEntityType(entityType);
    }

    /**
     * Get audit logs for specific entity
     */
    public List<AuditLog> getAuditLogsForEntity(EntityType entityType, String entityId) {
        return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId);
    }

    /**
     * Get audit logs by action
     */
    public List<AuditLog> getAuditLogsByAction(Action action) {
        return auditLogRepository.findByAction(action);
    }

    /**
     * Get audit logs by date range
     */
    public List<AuditLog> getAuditLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return auditLogRepository.findByDateRange(startDate, endDate);
    }

    /**
     * Get recent audit logs (last 50)
     */
    public List<AuditLog> getRecentAuditLogs() {
        return auditLogRepository.findTop50ByOrderByTimestampDesc();
    }

    /**
     * Get client IP address from request
     */
    private String getClientIpAddress() {
        try {
            ServletRequestAttributes attributes = 
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String xForwardedFor = request.getHeader("X-Forwarded-For");
                if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                    return xForwardedFor.split(",")[0].trim();
                }
                return request.getRemoteAddr();
            }
        } catch (Exception e) {
            // Ignore
        }
        return "unknown";
    }

    /**
     * Create a changes map for tracking updates
     */
    public Map<String, Object> createChangesMap(String field, Object oldValue, Object newValue) {
        Map<String, Object> changes = new HashMap<>();
        changes.put("field", field);
        changes.put("oldValue", oldValue);
        changes.put("newValue", newValue);
        return changes;
    }
}