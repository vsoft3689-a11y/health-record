package com.healthrecord.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "health_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HealthRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hash_index_id", nullable = false)
    private HashIndex hashIndex;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "file_type", nullable = false, length = 50)
    private String fileType;

    @Column(name = "original_size", nullable = false)
    private Long originalSize;

    @Column(name = "encrypted_size")
    private Long encryptedSize;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "upload_date")
    private LocalDateTime uploadDate;

    @Column(name = "last_accessed")
    private LocalDateTime lastAccessed;

    @Column(name = "is_encrypted")
    private Boolean isEncrypted = true;

    @Column(name = "encryption_key", columnDefinition = "TEXT")
    private String encryptionKey; // Base64 encoded key (in production, use key management system)

    @PrePersist
    protected void onCreate() {
        uploadDate = LocalDateTime.now();
    }
}

