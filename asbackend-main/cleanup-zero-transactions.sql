-- Cleanup ₹0 Duplicate Transactions
-- This script removes redundant ₹0 "Payment" transactions

-- Step 1: Check current state
SELECT 
    'Before Cleanup' as status,
    COUNT(*) as total_transactions,
    SUM(CASE WHEN amount = 0 THEN 1 ELSE 0 END) as zero_amount_transactions
FROM wallet_transactions;

-- Step 2: Show what we're about to delete
SELECT 
    'Transactions to be deleted' as action,
    COUNT(*) as count
FROM wallet_transactions 
WHERE amount = 0 
  AND type IN ('DEPOSIT', 'ORDER_PAYMENT');

-- Step 3: Delete ₹0 duplicate transactions
DELETE FROM wallet_transactions 
WHERE amount = 0 
  AND type IN ('DEPOSIT', 'ORDER_PAYMENT');

-- Step 4: Verify cleanup results
SELECT 
    'After Cleanup' as status,
    COUNT(*) as total_transactions,
    SUM(CASE WHEN amount = 0 THEN 1 ELSE 0 END) as zero_amount_remaining
FROM wallet_transactions;

-- Step 5: Show remaining transactions by type
SELECT 
    type,
    amount,
    status,
    COUNT(*) as count
FROM wallet_transactions 
GROUP BY type, amount, status
ORDER BY type, amount DESC;
