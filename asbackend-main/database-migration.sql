-- Database Migration Script for Railway MySQL Database
-- Add missing expires_at columns to pending_users and otp_verifications tables

-- Check if expires_at column exists in pending_users table
SET @sql = (SELECT IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
     WHERE TABLE_SCHEMA = DATABASE() 
     AND TABLE_NAME = 'pending_users' 
     AND COLUMN_NAME = 'expires_at') = 0,
    'ALTER TABLE pending_users ADD COLUMN expires_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP',
    'SELECT "expires_at column already exists in pending_users table" as message'
));
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Check if expires_at column exists in otp_verifications table
SET @sql = (SELECT IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
     WHERE TABLE_SCHEMA = DATABASE() 
     AND TABLE_NAME = 'otp_verifications' 
     AND COLUMN_NAME = 'expires_at') = 0,
    'ALTER TABLE otp_verifications ADD COLUMN expires_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP',
    'SELECT "expires_at column already exists in otp_verifications table" as message'
));
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Update existing records to have proper expiry times
-- For pending_users: Set expires_at to 4 hours from created_at
UPDATE pending_users 
SET expires_at = DATE_ADD(created_at, INTERVAL 4 HOUR) 
WHERE expires_at = created_at;

-- For otp_verifications: Set expires_at to 10 minutes from created_at
UPDATE otp_verifications 
SET expires_at = DATE_ADD(created_at, INTERVAL 10 MINUTE) 
WHERE expires_at = created_at;

-- Verify the changes
SELECT 'pending_users table structure:' as info;
DESCRIBE pending_users;

SELECT 'otp_verifications table structure:' as info;
DESCRIBE otp_verifications;

SELECT 'Migration completed successfully!' as result;
