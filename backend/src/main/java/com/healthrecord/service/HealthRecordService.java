package com.healthrecord.service;

import com.healthrecord.dto.HealthRecordDTO;
import com.healthrecord.model.*;
import com.healthrecord.repository.AccessPermissionRepository;
import com.healthrecord.repository.AuditLogRepository;
import com.healthrecord.repository.HealthRecordRepository;
import com.healthrecord.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class HealthRecordService {

    @Autowired
    private HealthRecordRepository healthRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DeduplicationService deduplicationService;

    @Autowired
    private EncryptionService encryptionService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private AccessPermissionRepository accessPermissionRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    private User getCurrentUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                throw new RuntimeException("User not authenticated");
            }
            String email = authentication.getName();
            if (email == null || email.isEmpty()) {
                throw new RuntimeException("User email not found in authentication");
            }
            return userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
        } catch (Exception e) {
            System.err.println("Error getting current user: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to get current user: " + e.getMessage(), e);
        }
    }

    @Transactional
    public HealthRecordDTO uploadHealthRecord(MultipartFile file, String description, HttpServletRequest request) {
        User currentUser = getCurrentUser();
        
        try {
            // Calculate SHA-256 hash
            String fileHash = deduplicationService.calculateSHA256(file.getInputStream());
            byte[] fileBytes = file.getBytes();
            
            // Check for duplicate
            Optional<HashIndex> existingHash = deduplicationService.findDuplicate(fileHash);
            HashIndex hashIndex;
            String storagePath;
            Long encryptedSize = null;
            String encryptionKey = null;

            if (existingHash.isPresent()) {
                // Duplicate found - just increment reference count
                hashIndex = deduplicationService.incrementReferenceCount(existingHash.get());
                storagePath = hashIndex.getStoragePath();
                
                auditLogService.logAction(currentUser, "UPLOAD", null, "SUCCESS", 
                    "Duplicate file detected, reference count incremented", request);
            } else {
                // New file - encrypt and store
                SecretKey secretKey = encryptionService.generateKey();
                byte[] encryptedData = encryptionService.encryptBytes(fileBytes, secretKey);
                encryptionKey = java.util.Base64.getEncoder().encodeToString(secretKey.getEncoded());
                
                storagePath = fileStorageService.storeEncryptedFile(encryptedData, file.getOriginalFilename());
                encryptedSize = (long) encryptedData.length;
                
                // Create new hash index
                hashIndex = deduplicationService.createHashIndex(fileHash, file.getSize(), storagePath);
                
                auditLogService.logAction(currentUser, "UPLOAD", null, "SUCCESS", 
                    "New file uploaded and encrypted", request);
            }

            // Create health record entry
            HealthRecord healthRecord = new HealthRecord();
            healthRecord.setUser(currentUser);
            healthRecord.setHashIndex(hashIndex);
            healthRecord.setFileName(file.getOriginalFilename());
            healthRecord.setFileType(file.getContentType());
            healthRecord.setOriginalSize(file.getSize());
            healthRecord.setEncryptedSize(encryptedSize);
            healthRecord.setDescription(description);
            healthRecord.setIsEncrypted(true);
            healthRecord.setEncryptionKey(encryptionKey); // Store encryption key

            healthRecord = healthRecordRepository.save(healthRecord);

            // Log successful upload
            auditLogService.logAction(currentUser, "UPLOAD", healthRecord, "SUCCESS", 
                "File uploaded: " + file.getOriginalFilename(), request);

            return convertToDTO(healthRecord, hashIndex.getFileHash());

        } catch (Exception e) {
            auditLogService.logAction(currentUser, "UPLOAD", null, "FAILED", 
                "Upload failed: " + e.getMessage(), request);
            throw new RuntimeException("Failed to upload health record: " + e.getMessage(), e);
        }
    }

    public List<HealthRecordDTO> getUserHealthRecords() {
        User currentUser = getCurrentUser();
        List<HealthRecord> records;
        
        if (currentUser.getRole() == User.Role.ADMIN) {
            // Admin can see all records
            records = healthRecordRepository.findAll();
        } else if (currentUser.getRole() == User.Role.DOCTOR) {
            // Doctors can see:
            // 1. Records they own (if any)
            // 2. Records they have permission to access
            // 3. All patient records (for demo purposes - can be restricted later)
            List<HealthRecord> ownedRecords = healthRecordRepository.findByUser(currentUser);
            
            // Get records with active permissions for this doctor
            List<AccessPermission> permissions = accessPermissionRepository.findByDoctorAndIsActiveTrue(currentUser);
            List<HealthRecord> accessibleRecords = permissions.stream()
                    .map(AccessPermission::getRecord)
                    .collect(Collectors.toList());
            
            // Get all patient records (for demo - remove this if you want strict permission-based access)
            List<HealthRecord> allPatientRecords = healthRecordRepository.findAll().stream()
                    .filter(record -> record.getUser().getRole() == User.Role.PATIENT)
                    .collect(Collectors.toList());
            
            // Combine and remove duplicates
            records = new java.util.ArrayList<>(ownedRecords);
            for (HealthRecord record : accessibleRecords) {
                if (!records.contains(record)) {
                    records.add(record);
                }
            }
            for (HealthRecord record : allPatientRecords) {
                if (!records.contains(record)) {
                    records.add(record);
                }
            }
        } else {
            // Patients only see their own records
            records = healthRecordRepository.findByUser(currentUser);
        }
        
        return records.stream()
                .map(record -> convertToDTO(record, record.getHashIndex().getFileHash()))
                .collect(Collectors.toList());
    }

    public HealthRecordDTO getHealthRecord(Long id) {
        User currentUser = getCurrentUser();
        HealthRecord record = healthRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Health record not found"));

        // Check access permission
        if (!hasAccess(record, currentUser)) {
            throw new RuntimeException("Access denied to this health record");
        }

        record.setLastAccessed(LocalDateTime.now());
        healthRecordRepository.save(record);

        return convertToDTO(record, record.getHashIndex().getFileHash());
    }

    public byte[] downloadHealthRecord(Long id, HttpServletRequest request) {
        User currentUser = getCurrentUser();
        HealthRecord record = healthRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Health record not found"));

        // Check access permission
        if (!hasAccess(record, currentUser)) {
            auditLogService.logAction(currentUser, "DOWNLOAD", record, "DENIED", 
                "Unauthorized access attempt", request);
            throw new RuntimeException("Access denied");
        }

        try {
            byte[] encryptedData = fileStorageService.loadFile(record.getHashIndex().getStoragePath());
            
            // Decrypt the file if encryption key is available
            if (record.getEncryptionKey() != null && record.getIsEncrypted()) {
                try {
                    byte[] decodedKey = java.util.Base64.getDecoder().decode(record.getEncryptionKey());
                    javax.crypto.spec.SecretKeySpec secretKey = new javax.crypto.spec.SecretKeySpec(decodedKey, "AES");
                    encryptedData = encryptionService.decryptBytes(encryptedData, secretKey);
                } catch (Exception e) {
                    // If decryption fails, return encrypted data
                    auditLogService.logAction(currentUser, "DOWNLOAD", record, "FAILED", 
                        "Decryption failed: " + e.getMessage(), request);
                }
            }
            
            auditLogService.logAction(currentUser, "DOWNLOAD", record, "SUCCESS", 
                "File downloaded: " + record.getFileName(), request);

            record.setLastAccessed(LocalDateTime.now());
            healthRecordRepository.save(record);

            return encryptedData;
        } catch (Exception e) {
            auditLogService.logAction(currentUser, "DOWNLOAD", record, "FAILED", 
                "Download failed: " + e.getMessage(), request);
            throw new RuntimeException("Failed to download health record", e);
        }
    }

    @Transactional
    public void deleteHealthRecord(Long id, HttpServletRequest request) {
        try {
            User currentUser = getCurrentUser();
            HealthRecord record = healthRecordRepository.findByIdAndUser(id, currentUser)
                    .orElseThrow(() -> new RuntimeException("Health record not found or access denied"));

            // Log the delete action BEFORE deleting the record
            auditLogService.logAction(currentUser, "DELETE", record, "SUCCESS", 
                "File deleted: " + record.getFileName(), request);

            HashIndex hashIndex = record.getHashIndex();
            
            // Manually set audit log record_id to NULL to avoid foreign key constraint
            // This is a workaround if the database constraint isn't fixed yet
            try {
                // Get all audit logs for this record and set record_id to NULL
                List<com.healthrecord.model.AuditLog> auditLogs = auditLogRepository.findByRecordId(id);
                for (com.healthrecord.model.AuditLog log : auditLogs) {
                    log.setRecord(null);
                    auditLogRepository.save(log);
                }
            } catch (Exception e) {
                // If this fails, try to proceed anyway - the constraint might already be fixed
                System.err.println("Warning: Could not update audit logs: " + e.getMessage());
            }
            
            // Now delete the record
            healthRecordRepository.delete(record);

            // Decrement reference count or delete file if no more references
            deduplicationService.decrementReferenceCount(hashIndex);
        } catch (RuntimeException e) {
            // Log the error for debugging
            System.err.println("Delete failed: " + e.getMessage());
            e.printStackTrace();
            throw e;
        } catch (Exception e) {
            System.err.println("Unexpected error during delete: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to delete health record: " + e.getMessage(), e);
        }
    }

    private boolean hasAccess(HealthRecord record, User user) {
        // Owner has access
        if (record.getUser().getId().equals(user.getId())) {
            return true;
        }

        // Admin has access
        if (user.getRole() == User.Role.ADMIN) {
            return true;
        }

        // Doctor has access if:
        // 1. They have explicit permission, OR
        // 2. The record belongs to a patient (for demo purposes)
        if (user.getRole() == User.Role.DOCTOR) {
            // Check if doctor has explicit permission
            if (accessPermissionRepository.existsByRecordAndDoctorAndIsActiveTrue(record, user)) {
                return true;
            }
            // For demo: doctors can access all patient records
            // Remove this if you want strict permission-based access
            if (record.getUser().getRole() == User.Role.PATIENT) {
                return true;
            }
        }

        return false;
    }

    private HealthRecordDTO convertToDTO(HealthRecord record, String fileHash) {
        HealthRecordDTO dto = new HealthRecordDTO();
        dto.setId(record.getId());
        dto.setFileName(record.getFileName());
        dto.setFileType(record.getFileType());
        dto.setOriginalSize(record.getOriginalSize());
        dto.setEncryptedSize(record.getEncryptedSize());
        dto.setDescription(record.getDescription());
        dto.setUploadDate(record.getUploadDate());
        dto.setLastAccessed(record.getLastAccessed());
        dto.setIsEncrypted(record.getIsEncrypted());
        dto.setFileHash(fileHash);
        return dto;
    }
}

