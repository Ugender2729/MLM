-- 🚨 AUTOMATIC ORDER CANCELLATION DATABASE MIGRATION
-- This script ensures the database has all necessary columns for automatic order cancellation

-- 1️⃣ Ensure delivery_status column exists in wallet_transactions table
-- (This should already exist based on the entity definition, but let's make sure)

-- Check if delivery_status column exists, if not add it
SET @column_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 'wallet_transactions' 
    AND COLUMN_NAME = 'delivery_status'
);

-- Add delivery_status column if it doesn't exist
SET @sql = IF(@column_exists = 0, 
    'ALTER TABLE wallet_transactions ADD COLUMN delivery_status VARCHAR(50) DEFAULT NULL',
    'SELECT "delivery_status column already exists" as message'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2️⃣ Add index on delivery_status for better query performance
CREATE INDEX IF NOT EXISTS idx_wallet_transactions_delivery_status 
ON wallet_transactions(delivery_status);

-- 3️⃣ Add index on status for better query performance
CREATE INDEX IF NOT EXISTS idx_wallet_transactions_status 
ON wallet_transactions(status);

-- 4️⃣ Add index on type for better query performance
CREATE INDEX IF NOT EXISTS idx_wallet_transactions_type 
ON wallet_transactions(type);

-- 5️⃣ Add composite index for order cancellation queries
CREATE INDEX IF NOT EXISTS idx_wallet_transactions_order_cancellation 
ON wallet_transactions(type, status, delivery_status);

-- 6️⃣ Add index on created_at for expiration queries
CREATE INDEX IF NOT EXISTS idx_wallet_transactions_created_at 
ON wallet_transactions(created_at);

-- 7️⃣ Add index on razorpay_order_id for payment failure queries
CREATE INDEX IF NOT EXISTS idx_wallet_transactions_razorpay_order_id 
ON wallet_transactions(razorpay_order_id);

-- 8️⃣ Verify the migration
SELECT 
    'Migration completed successfully' as status,
    'wallet_transactions table ready for automatic order cancellation' as message,
    COUNT(*) as total_transactions
FROM wallet_transactions;

-- 9️⃣ Show current delivery status distribution
SELECT 
    delivery_status,
    COUNT(*) as count
FROM wallet_transactions 
WHERE type = 'ORDER_PAYMENT'
GROUP BY delivery_status;

-- 🔟 Show current transaction status distribution for ORDER_PAYMENT
SELECT 
    status,
    COUNT(*) as count
FROM wallet_transactions 
WHERE type = 'ORDER_PAYMENT'
GROUP BY status;
