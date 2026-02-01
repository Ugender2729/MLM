-- Add required_referrals column to rewards table
-- This script adds the new column and updates existing rewards with default values

-- Add the new column
ALTER TABLE rewards ADD COLUMN required_referrals INT DEFAULT NULL;

-- Update existing rewards with appropriate referral requirements based on their typical tier/level mapping
-- Bronze Tier Rewards (Levels 1-4)
UPDATE rewards SET required_referrals = 1 WHERE reward_name = 'Earbuds';
UPDATE rewards SET required_referrals = 2 WHERE reward_name = 'Watch';
UPDATE rewards SET required_referrals = 3 WHERE reward_name = 'TAB';
UPDATE rewards SET required_referrals = 4 WHERE reward_name = 'Smart Watch';

-- Silver Tier Rewards (Levels 1-3)
UPDATE rewards SET required_referrals = 5 WHERE reward_name = 'Camera';
UPDATE rewards SET required_referrals = 6 WHERE reward_name = 'Royal Enfield';
UPDATE rewards SET required_referrals = 7 WHERE reward_name = 'MacBook';

-- Gold Tier Rewards (Level 1)
UPDATE rewards SET required_referrals = 8 WHERE reward_name = '2BHK';

-- Verify the updates
SELECT 
    reward_id,
    reward_name,
    reward_type,
    reward_value,
    required_referrals,
    description
FROM rewards 
ORDER BY required_referrals ASC, reward_name ASC;
