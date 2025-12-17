-- Fix foreign key constraint for audit_logs.record_id
-- This allows health_records to be deleted even if audit_logs reference them
-- The record_id will be set to NULL when a health_record is deleted

USE health_records_db;

-- Drop the existing foreign key constraint
ALTER TABLE audit_logs 
DROP FOREIGN KEY IF EXISTS FKgw35r7ktci2m4y3f5j4g4c5lw;

-- Add the foreign key constraint with ON DELETE SET NULL
ALTER TABLE audit_logs 
ADD CONSTRAINT FK_audit_logs_record 
FOREIGN KEY (record_id) 
REFERENCES health_records(id) 
ON DELETE SET NULL;

-- Verify the constraint
SHOW CREATE TABLE audit_logs;

