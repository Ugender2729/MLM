-- Add shipping details columns to wallet_transactions table
-- These columns store shipping information for ORDER_PAYMENT transactions

ALTER TABLE wallet_transactions 
ADD COLUMN shipping_name VARCHAR(100),
ADD COLUMN shipping_phone VARCHAR(20),
ADD COLUMN shipping_address VARCHAR(500),
ADD COLUMN shipping_city VARCHAR(100),
ADD COLUMN shipping_state VARCHAR(100),
ADD COLUMN shipping_pincode VARCHAR(10);

-- Add comments to explain the columns
COMMENT ON COLUMN wallet_transactions.shipping_name IS 'Recipient name for delivery';
COMMENT ON COLUMN wallet_transactions.shipping_phone IS 'Recipient phone number for delivery';
COMMENT ON COLUMN wallet_transactions.shipping_address IS 'Full delivery address';
COMMENT ON COLUMN wallet_transactions.shipping_city IS 'Delivery city';
COMMENT ON COLUMN wallet_transactions.shipping_state IS 'Delivery state';
COMMENT ON COLUMN wallet_transactions.shipping_pincode IS 'Delivery pincode';

-- Create indexes for better query performance
CREATE INDEX idx_wallet_transactions_shipping_phone ON wallet_transactions(shipping_phone);
CREATE INDEX idx_wallet_transactions_shipping_city ON wallet_transactions(shipping_city);
CREATE INDEX idx_wallet_transactions_shipping_state ON wallet_transactions(shipping_state);

