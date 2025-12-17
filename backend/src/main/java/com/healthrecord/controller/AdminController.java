package com.healthrecord.controller;

import com.healthrecord.model.AuditLog;
import com.healthrecord.model.User;
import com.healthrecord.repository.AuditLogRepository;
import com.healthrecord.repository.HealthRecordRepository;
import com.healthrecord.repository.HashIndexRepository;
import com.healthrecord.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HealthRecordRepository healthRecordRepository;

    @Autowired
    private HashIndexRepository hashIndexRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalUsers = userRepository.count();
        long totalRecords = healthRecordRepository.count();
        long totalLogs = auditLogRepository.count();
        
        // Calculate duplicate ratio
        long uniqueFiles = hashIndexRepository.count();
        double duplicateRatio = totalRecords > 0 ? 
            ((double)(totalRecords - uniqueFiles) / totalRecords) * 100 : 0;
        
        stats.put("totalUsers", totalUsers);
        stats.put("totalRecords", totalRecords);
        stats.put("uniqueFiles", uniqueFiles);
        stats.put("duplicateRatio", String.format("%.2f%%", duplicateRatio));
        stats.put("totalLogs", totalLogs);
        
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userRepository.findAll();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/logs")
    public ResponseEntity<List<AuditLog>> getAuditLogs(
            @RequestParam(value = "limit", defaultValue = "100") int limit) {
        List<AuditLog> logs = auditLogRepository.findAll()
                .stream()
                .limit(limit)
                .toList();
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/logs/{userId}")
    public ResponseEntity<List<AuditLog>> getUserLogs(@PathVariable Long userId) {
        List<AuditLog> logs = auditLogRepository.findByUserId(userId);
        return ResponseEntity.ok(logs);
    }
}

