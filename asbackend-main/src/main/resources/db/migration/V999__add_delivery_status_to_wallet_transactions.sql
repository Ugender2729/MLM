-- Add delivery_status column to wallet_transactions table
-- This column tracks the delivery status for ORDER_PAYMENT transactions

ALTER TABLE wallet_transactions 
ADD COLUMN delivery_status VARCHAR(50);

-- Add comment to explain the column
COMMENT ON COLUMN wallet_transactions.delivery_status IS 'Delivery status for ORDER_PAYMENT transactions. Values: PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED';

-- Create index for better query performance
CREATE INDEX idx_wallet_transactions_delivery_status ON wallet_transactions(delivery_status);

-- Optional: Update existing ORDER_PAYMENT transactions to have PENDING status
UPDATE wallet_transactions 
SET delivery_status = 'PENDING' 
WHERE type = 'ORDER_PAYMENT' AND delivery_status IS NULL;

