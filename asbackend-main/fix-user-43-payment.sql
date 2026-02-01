-- Fix payment status for user 43 (chirutha2501@gmail.com)
-- This user has referral code REF977209 but hasPaidActivation is false

UPDATE users 
SET 
    has_paid_activation = true,
    is_first_order = false,
    updated_at = CURRENT_TIMESTAMP
WHERE 
    user_id = 43 
    AND reference_code = 'REF977209'
    AND has_paid_activation = false;

-- Verify the fix
SELECT 
    user_id,
    name,
    email,
    reference_code,
    has_paid_activation,
    is_first_order,
    updated_at
FROM users 
WHERE user_id = 43;
