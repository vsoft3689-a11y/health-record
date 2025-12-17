package com.healthrecord.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HealthRecordDTO {
    private Long id;
    private String fileName;
    private String fileType;
    private Long originalSize;
    private Long encryptedSize;
    private String description;
    private LocalDateTime uploadDate;
    private LocalDateTime lastAccessed;
    private Boolean isEncrypted;
    private String fileHash;
}

