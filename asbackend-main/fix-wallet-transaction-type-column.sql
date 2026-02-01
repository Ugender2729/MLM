-- Fix wallet_transactions type column size
-- The type column needs to be large enough for enum values like 'ORDER_PAYMENT'

ALTER TABLE wallet_transactions 
MODIFY COLUMN type VARCHAR(50) NOT NULL;

-- Also ensure status column is large enough
ALTER TABLE wallet_transactions 
MODIFY COLUMN status VARCHAR(50) NOT NULL;

-- Verify the changes
DESCRIBE wallet_transactions;
