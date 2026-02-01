-- Fix payment_method column length to accommodate RAZORPAY enum value
-- This migration will be executed automatically by Flyway (if configured) or manually

-- For MySQL/MariaDB (Railway uses MySQL)
ALTER TABLE payments MODIFY COLUMN payment_method VARCHAR(20);

-- Ensure the column can handle all enum values: CASH, CARD, UPI, WALLET, RAZORPAY
-- RAZORPAY is the longest at 8 characters, so VARCHAR(20) provides plenty of room
