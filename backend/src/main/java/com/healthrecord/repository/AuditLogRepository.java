package com.healthrecord.repository;

import com.healthrecord.model.AuditLog;
import com.healthrecord.model.HealthRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByUserId(Long userId);
    List<AuditLog> findByActionType(String actionType);
    List<AuditLog> findByTimestampBetween(LocalDateTime start, LocalDateTime end);
    List<AuditLog> findByRecord(HealthRecord record);
    
    @Query("SELECT a FROM AuditLog a WHERE a.record.id = :recordId")
    List<AuditLog> findByRecordId(@Param("recordId") Long recordId);
    
    long count();
}

