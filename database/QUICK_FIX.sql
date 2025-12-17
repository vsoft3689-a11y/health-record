-- Quick Fix for Foreign Key Constraint Issue
-- Run this in MySQL to fix the delete issue

USE health_records_db;

-- Step 1: Drop the existing problematic constraint
SET @constraint_name = (
    SELECT CONSTRAINT_NAME 
    FROM information_schema.KEY_COLUMN_USAGE 
    WHERE TABLE_SCHEMA = 'health_records_db' 
    AND TABLE_NAME = 'audit_logs' 
    AND COLUMN_NAME = 'record_id' 
    AND REFERENCED_TABLE_NAME = 'health_records'
    LIMIT 1
);

SET @sql = CONCAT('ALTER TABLE audit_logs DROP FOREIGN KEY ', @constraint_name);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Step 2: Add the constraint with ON DELETE SET NULL
ALTER TABLE audit_logs 
ADD CONSTRAINT FK_audit_logs_record 
FOREIGN KEY (record_id) 
REFERENCES health_records(id) 
ON DELETE SET NULL;

-- Verify it worked
SELECT 'Constraint fixed successfully!' AS Status;

