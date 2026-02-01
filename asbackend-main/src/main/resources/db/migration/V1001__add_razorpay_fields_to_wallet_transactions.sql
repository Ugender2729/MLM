-- Add Razorpay transaction details columns to wallet_transactions table
-- These columns store Razorpay payment gateway transaction information

ALTER TABLE wallet_transactions 
ADD COLUMN razorpay_order_id VARCHAR(100),
ADD COLUMN razorpay_payment_id VARCHAR(100),
ADD COLUMN razorpay_signature VARCHAR(200);

-- Add comments to explain the columns
COMMENT ON COLUMN wallet_transactions.razorpay_order_id IS 'Razorpay order ID from payment gateway';
COMMENT ON COLUMN wallet_transactions.razorpay_payment_id IS 'Razorpay payment ID from payment gateway';
COMMENT ON COLUMN wallet_transactions.razorpay_signature IS 'Razorpay transaction signature for verification';

-- Create indexes for better query performance
CREATE INDEX idx_wallet_transactions_razorpay_order_id ON wallet_transactions(razorpay_order_id);
CREATE INDEX idx_wallet_transactions_razorpay_payment_id ON wallet_transactions(razorpay_payment_id);

