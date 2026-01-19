package com.prodapt.License_Tracker.Repository;

import com.prodapt.License_Tracker.Entity.Action;
import com.prodapt.License_Tracker.Entity.AuditLog;
import com.prodapt.License_Tracker.Entity.EntityType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepo extends JpaRepository<AuditLog, Long> {

    // Find by username
    List<AuditLog> findByUsername(String username);

    // Find by entity type
    List<AuditLog> findByEntityType(EntityType entityType);

    // Find by entity type and entity ID
    List<AuditLog> findByEntityTypeAndEntityId(EntityType entityType, String entityId);

    // Find by action
    List<AuditLog> findByAction(Action action);

    // Find by date range
    @Query("SELECT a FROM AuditLog a WHERE a.timestamp BETWEEN :startDate AND :endDate ORDER BY a.timestamp DESC")
    List<AuditLog> findByDateRange(@Param("startDate") LocalDateTime startDate, 
                                    @Param("endDate") LocalDateTime endDate);

    // Find by username and date range
    @Query("SELECT a FROM AuditLog a WHERE a.username = :username AND a.timestamp BETWEEN :startDate AND :endDate ORDER BY a.timestamp DESC")
    List<AuditLog> findByUsernameAndDateRange(@Param("username") String username,
                                               @Param("startDate") LocalDateTime startDate,
                                               @Param("endDate") LocalDateTime endDate);

    // Find recent logs (last N records)
    List<AuditLog> findTop50ByOrderByTimestampDesc();

    // Find all ordered by timestamp descending
    List<AuditLog> findAllByOrderByTimestampDesc();
}