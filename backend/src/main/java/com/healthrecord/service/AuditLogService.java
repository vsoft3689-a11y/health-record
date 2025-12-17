package com.healthrecord.service;

import com.healthrecord.model.AuditLog;
import com.healthrecord.model.HealthRecord;
import com.healthrecord.model.User;
import com.healthrecord.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuditLogService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Transactional
    public void logAction(User user, String actionType, HealthRecord record, 
                         String status, String details, HttpServletRequest request) {
        AuditLog auditLog = new AuditLog();
        auditLog.setUser(user);
        auditLog.setActionType(actionType);
        auditLog.setRecord(record);
        auditLog.setStatus(status);
        auditLog.setDetails(details);
        auditLog.setTimestamp(LocalDateTime.now());

        if (request != null) {
            auditLog.setIpAddress(getClientIpAddress(request));
            auditLog.setUserAgent(request.getHeader("User-Agent"));
        }

        auditLogRepository.save(auditLog);
    }

    @Transactional
    public void logAction(User user, String actionType, String status, 
                         String details, HttpServletRequest request) {
        logAction(user, actionType, null, status, details, request);
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }
}

