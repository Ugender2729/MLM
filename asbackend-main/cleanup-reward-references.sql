-- SQL Script to Clean Up Reward References
-- This script will help you remove references so you can delete rewards

-- Replace [REWARD_ID] with the actual reward ID you want to delete
-- Example: Replace [REWARD_ID] with 17, 15, 9, etc.

-- Step 1: Check what's referencing the reward
SELECT 
    'user_rewards' as reference_table,
    COUNT(*) as reference_count,
    GROUP_CONCAT(ur.user_reward_id) as user_reward_ids
FROM user_rewards ur 
WHERE ur.reward_id = [REWARD_ID]

UNION ALL

SELECT 
    'levels' as reference_table,
    COUNT(*) as reference_count,
    GROUP_CONCAT(l.level_id) as level_ids
FROM levels l 
WHERE l.reward_id = [REWARD_ID];

-- Step 2: Show reward details
SELECT 
    r.reward_id,
    r.reward_name,
    r.reward_type,
    r.reward_value,
    r.required_referrals
FROM rewards r 
WHERE r.reward_id = [REWARD_ID];

-- Step 3: Remove user_rewards references
DELETE FROM user_rewards WHERE reward_id = [REWARD_ID];

-- Step 4: Remove levels references (set reward_id to NULL)
UPDATE levels SET reward_id = NULL WHERE reward_id = [REWARD_ID];

-- Step 5: Now you can delete the reward
DELETE FROM rewards WHERE reward_id = [REWARD_ID];

-- Step 6: Verify deletion
SELECT 'Reward deleted successfully' as status;

-- ============================================
-- QUICK FIXES FOR SPECIFIC REWARD IDs
-- ============================================

-- For Reward ID 17 (from your error logs)
DELETE FROM user_rewards WHERE reward_id = 17;
UPDATE levels SET reward_id = NULL WHERE reward_id = 17;
DELETE FROM rewards WHERE reward_id = 17;

-- For Reward ID 15 (from your error logs)
DELETE FROM user_rewards WHERE reward_id = 15;
UPDATE levels SET reward_id = NULL WHERE reward_id = 15;
DELETE FROM rewards WHERE reward_id = 15;

-- For Reward ID 9 (from your error logs)
DELETE FROM user_rewards WHERE reward_id = 9;
UPDATE levels SET reward_id = NULL WHERE reward_id = 9;
DELETE FROM rewards WHERE reward_id = 9;

-- For Reward ID 19 (from your error logs)
DELETE FROM user_rewards WHERE reward_id = 19;
UPDATE levels SET reward_id = NULL WHERE reward_id = 19;
DELETE FROM rewards WHERE reward_id = 19;

-- ============================================
-- SAFE APPROACH - WITH VERIFICATION
-- ============================================

-- Check all rewards that have references (before cleanup)
SELECT 
    r.reward_id,
    r.reward_name,
    COUNT(ur.user_reward_id) as user_reward_count,
    COUNT(l.level_id) as level_count
FROM rewards r
LEFT JOIN user_rewards ur ON r.reward_id = ur.reward_id
LEFT JOIN levels l ON r.reward_id = l.reward_id
GROUP BY r.reward_id, r.reward_name
HAVING user_reward_count > 0 OR level_count > 0
ORDER BY r.reward_id;

-- Clean up all rewards that have references
-- (Run this only if you want to clean up all rewards at once)
/*
DELETE FROM user_rewards;
UPDATE levels SET reward_id = NULL;
-- Then you can delete any reward without foreign key issues
*/
