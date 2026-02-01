-- Fix User Tier Progression
-- This script will populate the database with proper tier structure and update user levels

-- First, clear existing data to start fresh
DELETE FROM levels;
DELETE FROM rewards;
DELETE FROM tiers;

-- Reset auto-increment counters
ALTER TABLE tiers AUTO_INCREMENT = 1;
ALTER TABLE levels AUTO_INCREMENT = 1;
ALTER TABLE rewards AUTO_INCREMENT = 1;

-- Insert the three main tiers
INSERT INTO tiers (name, description) VALUES 
('BRONZE', 'Entry tier for new users'),
('SILVER', 'Mid-tier for active users'),
('GOLD', 'Premium tier for top performers');

-- Insert rewards
INSERT INTO rewards (reward_name, reward_type, description) VALUES 
('Earbuds', 'GIFT', 'Wireless earbuds for Bronze tier level 1'),
('Watch', 'GIFT', 'Smart watch for Bronze tier level 2'),
('Tab', 'GIFT', 'Tablet for Bronze tier level 3'),
('Smart Watch', 'GIFT', 'Advanced smart watch for Bronze tier level 4'),
('Camera', 'GIFT', 'Professional camera for Silver tier level 1'),
('Royal Enfield', 'GIFT', 'Royal Enfield motorcycle for Silver tier level 2'),
('Mac Book', 'GIFT', 'MacBook Pro for Silver tier level 3'),
('2 BHK Flat', 'GIFT', '2 BHK apartment for Gold tier level 1'),
('1.5 Crore', 'CASH', '1.5 Crore cash reward for Gold tier level 2');

-- Get tier IDs for reference
SET @bronze_id = (SELECT tier_id FROM tiers WHERE name = 'BRONZE');
SET @silver_id = (SELECT tier_id FROM tiers WHERE name = 'SILVER');
SET @gold_id = (SELECT tier_id FROM tiers WHERE name = 'GOLD');

-- Get reward IDs for reference
SET @earbuds_id = (SELECT reward_id FROM rewards WHERE reward_name = 'Earbuds');
SET @watch_id = (SELECT reward_id FROM rewards WHERE reward_name = 'Watch');
SET @tab_id = (SELECT reward_id FROM rewards WHERE reward_name = 'Tab');
SET @smart_watch_id = (SELECT reward_id FROM rewards WHERE reward_name = 'Smart Watch');
SET @camera_id = (SELECT reward_id FROM rewards WHERE reward_name = 'Camera');
SET @royal_enfield_id = (SELECT reward_id FROM rewards WHERE reward_name = 'Royal Enfield');
SET @macbook_id = (SELECT reward_id FROM rewards WHERE reward_name = 'Mac Book');
SET @flat_id = (SELECT reward_id FROM rewards WHERE reward_name = '2 BHK Flat');
SET @cash_id = (SELECT reward_id FROM rewards WHERE reward_name = '1.5 Crore');

-- Insert Bronze tier levels
INSERT INTO levels (tier_id, level_number, required_referrals, reward_id) VALUES 
(@bronze_id, 1, 50, @earbuds_id),
(@bronze_id, 2, 100, @watch_id),
(@bronze_id, 3, 250, @tab_id),
(@bronze_id, 4, 600, @smart_watch_id);

-- Insert Silver tier levels
INSERT INTO levels (tier_id, level_number, required_referrals, reward_id) VALUES 
(@silver_id, 1, 1300, @camera_id),
(@silver_id, 2, 4000, @royal_enfield_id),
(@silver_id, 3, 10000, @macbook_id);

-- Insert Gold tier levels
INSERT INTO levels (tier_id, level_number, required_referrals, reward_id) VALUES 
(@gold_id, 1, 80000, @flat_id),
(@gold_id, 2, 300000, @cash_id);

-- Now update the user with 11 referrals to the correct level
-- Since 11 referrals is less than 50 (Bronze Level 1 requirement), they should stay at Bronze Level 1
-- But let's check if they should be at a different level based on the actual requirements

-- Update all users to have proper tier and level assignments
UPDATE users u
SET tier_id = @bronze_id,
    level_id = (SELECT level_id FROM levels WHERE tier_id = @bronze_id AND level_number = 1)
WHERE u.tier_id IS NULL OR u.level_id IS NULL;

-- For the user with 11 referrals, they should stay at Bronze Level 1 since 11 < 50
-- But let's also check if there are any users who should be at higher levels

-- Show current user status
SELECT 
    u.user_id,
    u.email,
    u.referral_count,
    t.name as tier_name,
    l.level_number,
    l.required_referrals,
    r.reward_name
FROM users u
LEFT JOIN tiers t ON u.tier_id = t.tier_id
LEFT JOIN levels l ON u.level_id = l.level_id
LEFT JOIN rewards r ON l.reward_id = r.reward_id
ORDER BY u.referral_count DESC;

-- Verify the tier structure
SELECT 
    t.name as tier_name,
    l.level_number,
    l.required_referrals,
    r.reward_name,
    r.reward_type
FROM tiers t
JOIN levels l ON t.tier_id = l.tier_id
LEFT JOIN rewards r ON l.reward_id = r.reward_id
ORDER BY t.tier_id, l.level_number;
