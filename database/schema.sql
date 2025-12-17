-- Health Record Deduplication System Database Schema

CREATE DATABASE IF NOT EXISTS health_records_db;
USE health_records_db;

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('PATIENT', 'DOCTOR', 'ADMIN') NOT NULL DEFAULT 'PATIENT',
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    INDEX idx_email (email),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- HashIndex Table (for deduplication)
CREATE TABLE IF NOT EXISTS hash_index (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    file_hash VARCHAR(64) UNIQUE NOT NULL COMMENT 'SHA-256 hash',
    file_size BIGINT NOT NULL,
    storage_path VARCHAR(500) NOT NULL,
    reference_count INT DEFAULT 1 COMMENT 'Number of users referencing this file',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_hash (file_hash),
    INDEX idx_reference_count (reference_count)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- HealthRecords Table
CREATE TABLE IF NOT EXISTS health_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    hash_index_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(50) NOT NULL,
    original_size BIGINT NOT NULL,
    encrypted_size BIGINT,
    description TEXT,
    encryption_key TEXT COMMENT 'Base64 encoded encryption key (in production, use key management system)',
    upload_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_accessed TIMESTAMP,
    is_encrypted BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (hash_index_id) REFERENCES hash_index(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_hash_index_id (hash_index_id),
    INDEX idx_upload_date (upload_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- AccessPermissions Table
CREATE TABLE IF NOT EXISTS access_permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    record_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    granted_by BIGINT NOT NULL COMMENT 'User who granted permission',
    permission_type ENUM('VIEW', 'DOWNLOAD', 'FULL') DEFAULT 'VIEW',
    granted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NULL,
    is_active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (record_id) REFERENCES health_records(id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (granted_by) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_record_id (record_id),
    INDEX idx_doctor_id (doctor_id),
    UNIQUE KEY unique_doctor_record (record_id, doctor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- AuditLogs Table
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    action_type VARCHAR(50) NOT NULL COMMENT 'UPLOAD, DOWNLOAD, VIEW, DELETE, ACCESS_DENIED, etc.',
    record_id BIGINT,
    ip_address VARCHAR(45),
    user_agent TEXT,
    status VARCHAR(20) NOT NULL COMMENT 'SUCCESS, FAILED, DENIED',
    details TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (record_id) REFERENCES health_records(id) ON DELETE SET NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_action_type (action_type),
    INDEX idx_timestamp (timestamp),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert default admin user (password: admin123 - should be changed in production)
-- Password is bcrypt hashed: $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
INSERT INTO users (email, password, role, first_name, last_name) 
VALUES ('admin@healthrecord.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', 'Admin', 'User')
ON DUPLICATE KEY UPDATE email=email;

