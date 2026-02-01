-- Fix existing users who don't have tier and level set
-- This script will set default BRONZE tier and level 1 for users with null tier/level

-- First, ensure we have the default tier and level
INSERT INTO tiers (name, description) 
SELECT 'BRONZE', 'Entry tier' 
WHERE NOT EXISTS (SELECT 1 FROM tiers WHERE name = 'BRONZE');

-- Get the tier ID
SET @bronze_tier_id = (SELECT tier_id FROM tiers WHERE name = 'BRONZE' LIMIT 1);

-- Create default level 1 for BRONZE tier if it doesn't exist
INSERT INTO levels (tier_id, level_number, required_referrals)
SELECT @bronze_tier_id, 1, 1
WHERE NOT EXISTS (
    SELECT 1 FROM levels l 
    JOIN tiers t ON l.tier_id = t.tier_id 
    WHERE t.name = 'BRONZE' AND l.level_number = 1
);

-- Get the level ID
SET @bronze_level_1_id = (
    SELECT l.level_id 
    FROM levels l 
    JOIN tiers t ON l.tier_id = t.tier_id 
    WHERE t.name = 'BRONZE' AND l.level_number = 1 
    LIMIT 1
);

-- Update users who don't have tier set
UPDATE users 
SET tier_id = @bronze_tier_id 
WHERE tier_id IS NULL;

-- Update users who don't have level set
UPDATE users 
SET level_id = @bronze_level_1_id 
WHERE level_id IS NULL;

-- Show the results
SELECT 
    u.user_id,
    u.email,
    u.name,
    t.name as tier_name,
    l.level_number,
    u.is_first_order,
    u.has_paid_activation
FROM users u
LEFT JOIN tiers t ON u.tier_id = t.tier_id
LEFT JOIN levels l ON u.level_id = l.level_id
ORDER BY u.user_id;
