-- Check user level and referral data
-- This script will help identify why a user might be showing incorrect level

-- 1. Check the specific user's current status
SELECT 
    u.user_id,
    u.email,
    u.name,
    u.referral_count as db_referral_count,
    u.is_first_order,
    u.has_paid_activation,
    t.name as tier_name,
    l.level_number,
    l.required_referrals,
    r.reward_name
FROM users u
LEFT JOIN tiers t ON u.tier_id = t.tier_id
LEFT JOIN levels l ON u.level_id = l.level_id
LEFT JOIN rewards r ON l.reward_id = r.reward_id
WHERE u.user_id = 1223931; -- Replace with actual user ID

-- 2. Check how many paid referrals this user actually has
SELECT 
    COUNT(*) as actual_paid_referrals
FROM users u
WHERE u.referred_by_user_id = 1223931 -- Replace with actual user ID
AND u.has_paid_activation = true;

-- 3. Check all referrals for this user (paid and unpaid)
SELECT 
    u.user_id,
    u.email,
    u.name,
    u.has_paid_activation,
    u.is_first_order,
    u.created_at as referral_joined_date
FROM users u
WHERE u.referred_by_user_id = 1223931 -- Replace with actual user ID
ORDER BY u.created_at DESC;

-- 4. Check level requirements for Bronze tier
SELECT 
    t.name as tier_name,
    l.level_number,
    l.required_referrals,
    r.reward_name
FROM tiers t
JOIN levels l ON t.tier_id = l.tier_id
LEFT JOIN rewards r ON l.reward_id = r.reward_id
WHERE t.name = 'BRONZE'
ORDER BY l.level_number;

-- 5. Check if user should be at a different level
-- (This will show what level the user should be based on their actual paid referrals)
SELECT 
    'User has ' || COUNT(*) || ' paid referrals' as referral_summary,
    CASE 
        WHEN COUNT(*) >= 8 THEN 'Should be Gold Level 1 (8 referrals)'
        WHEN COUNT(*) >= 7 THEN 'Should be Silver Level 3 (7 referrals)'
        WHEN COUNT(*) >= 6 THEN 'Should be Silver Level 2 (6 referrals)'
        WHEN COUNT(*) >= 5 THEN 'Should be Silver Level 1 (5 referrals)'
        WHEN COUNT(*) >= 4 THEN 'Should be Bronze Level 4 (4 referrals)'
        WHEN COUNT(*) >= 3 THEN 'Should be Bronze Level 3 (3 referrals)'
        WHEN COUNT(*) >= 2 THEN 'Should be Bronze Level 2 (2 referrals)'
        WHEN COUNT(*) >= 1 THEN 'Should be Bronze Level 1 (1 referral)'
        ELSE 'Should be Bronze Level 1 (no referrals yet)'
    END as recommended_level
FROM users u
WHERE u.referred_by_user_id = 1223931 -- Replace with actual user ID
AND u.has_paid_activation = true;
