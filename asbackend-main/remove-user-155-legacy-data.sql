-- Remove Legacy Referral Bonus Data for User ID 155
-- This will clean up the old referral bonus system data that's causing the user app to show ₹50 instead of ₹100

-- First, let's see what legacy data exists for User ID 155
SELECT 'BEFORE CLEANUP - Legacy Data for User 155:' as info;

-- Check wallet transactions with REFERRAL_BONUS type for User 155
SELECT 
    wt.id,
    wt.amount,
    wt.type,
    wt.status,
    wt.remark,
    wt.created_at,
    u.user_id,
    u.email
FROM wallet_transactions wt
JOIN wallets w ON wt.wallet_id = w.id
JOIN users u ON w.user_id = u.user_id
WHERE u.user_id = 155 
AND wt.type = 'REFERRAL_BONUS';

-- Check referral table entries for User 155
SELECT 
    r.id,
    r.referrer_phone_number,
    r.bonus_amount,
    r.created_at
FROM referrals r
WHERE r.referrer_phone_number = (
    SELECT phone_number FROM users WHERE user_id = 155
);

-- Check wallet balance for User 155
SELECT 
    u.user_id,
    u.email,
    u.phone_number,
    w.wallet_balance
FROM users u
JOIN wallets w ON u.user_id = w.user_id
WHERE u.user_id = 155;

-- ===============================================
-- CLEANUP OPERATIONS
-- ===============================================

-- 1. Remove REFERRAL_BONUS wallet transactions for User 155
DELETE FROM wallet_transactions 
WHERE wallet_id IN (
    SELECT w.id 
    FROM wallets w 
    JOIN users u ON w.user_id = u.user_id 
    WHERE u.user_id = 155
)
AND type = 'REFERRAL_BONUS';

-- 2. Remove referral bonus entries from referrals table for User 155
DELETE FROM referrals 
WHERE referrer_phone_number = (
    SELECT phone_number FROM users WHERE user_id = 155
);

-- 3. Reset wallet balance to 0 for User 155 (since we're removing the bonus)
UPDATE wallets 
SET wallet_balance = 0.00
WHERE user_id = 155;

-- ===============================================
-- VERIFICATION QUERIES
-- ===============================================

SELECT 'AFTER CLEANUP - Verification:' as info;

-- Verify no REFERRAL_BONUS transactions remain for User 155
SELECT 
    COUNT(*) as remaining_referral_bonus_transactions
FROM wallet_transactions wt
JOIN wallets w ON wt.wallet_id = w.id
JOIN users u ON w.user_id = u.user_id
WHERE u.user_id = 155 
AND wt.type = 'REFERRAL_BONUS';

-- Verify no referral entries remain for User 155
SELECT 
    COUNT(*) as remaining_referral_entries
FROM referrals r
WHERE r.referrer_phone_number = (
    SELECT phone_number FROM users WHERE user_id = 155
);

-- Verify wallet balance is reset
SELECT 
    u.user_id,
    u.email,
    u.phone_number,
    w.wallet_balance
FROM users u
JOIN wallets w ON u.user_id = w.user_id
WHERE u.user_id = 155;

-- Show final status
SELECT 
    'User 155 Legacy Data Cleanup Complete' as status,
    'Legacy referral bonus data removed' as action,
    'User app will now show 0 until MLM commissions are created' as result;
