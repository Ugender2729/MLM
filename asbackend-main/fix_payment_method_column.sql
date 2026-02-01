-- Fix payment_method column length to accommodate RAZORPAY enum value
-- This script should be run on the database to fix the column length issue

-- For MySQL/MariaDB
ALTER TABLE payments MODIFY COLUMN payment_method VARCHAR(20);

-- For PostgreSQL (if using PostgreSQL)
-- ALTER TABLE payments ALTER COLUMN payment_method TYPE VARCHAR(20);

-- For H2 Database (if using H2 for testing)
-- ALTER TABLE payments ALTER COLUMN payment_method VARCHAR(20);
