# Reward Deletion Guide - How to Handle "Referenced by Other Records" Error

## 🔍 **Why This Error Occurs**

When you try to delete a reward, you get the error: *"Cannot delete reward because it is referenced by other records. Please remove references first."*

This happens because the reward is linked to other database records in these tables:

### **Tables That Reference Rewards:**
1. **`user_rewards`** - Users who have earned this reward
2. **`levels`** - Tier levels that are linked to this reward

## 🛠️ **Solutions to Remove References**

### **Option 1: Check What's Referencing the Reward**

First, let's see what's preventing deletion:

```sql
-- Check if reward is referenced by user_rewards table
SELECT ur.user_reward_id, u.name as user_name, r.reward_name
FROM user_rewards ur
JOIN users u ON ur.user_id = u.user_id
JOIN rewards r ON ur.reward_id = r.reward_id
WHERE r.reward_id = [REWARD_ID];

-- Check if reward is referenced by levels table
SELECT l.level_id, l.level_number, t.name as tier_name, r.reward_name
FROM levels l
JOIN tiers t ON l.tier_id = t.tier_id
JOIN rewards r ON l.reward_id = r.reward_id
WHERE r.reward_id = [REWARD_ID];
```

### **Option 2: Remove User Reward References**

If the reward is referenced by user_rewards:

```sql
-- Option A: Delete all user reward records for this reward
DELETE FROM user_rewards WHERE reward_id = [REWARD_ID];

-- Option B: Update user rewards to point to a different reward (or NULL)
UPDATE user_rewards 
SET reward_id = [ANOTHER_REWARD_ID] 
WHERE reward_id = [REWARD_ID];
```

### **Option 3: Remove Level References**

If the reward is referenced by levels:

```sql
-- Option A: Remove reward from level (set to NULL)
UPDATE levels 
SET reward_id = NULL 
WHERE reward_id = [REWARD_ID];

-- Option B: Assign a different reward to the level
UPDATE levels 
SET reward_id = [ANOTHER_REWARD_ID] 
WHERE reward_id = [REWARD_ID];
```

### **Option 4: Complete Cleanup (Remove All References)**

```sql
-- Step 1: Remove user reward references
DELETE FROM user_rewards WHERE reward_id = [REWARD_ID];

-- Step 2: Remove level references
UPDATE levels SET reward_id = NULL WHERE reward_id = [REWARD_ID];

-- Step 3: Now you can delete the reward
DELETE FROM rewards WHERE reward_id = [REWARD_ID];
```

## 🎯 **Practical Examples**

### **Example 1: Delete Reward ID 17 (from your error logs)**

```sql
-- Check what's referencing reward ID 17
SELECT 'user_rewards' as table_name, COUNT(*) as reference_count
FROM user_rewards WHERE reward_id = 17
UNION ALL
SELECT 'levels' as table_name, COUNT(*) as reference_count
FROM levels WHERE reward_id = 17;

-- Remove references and delete
DELETE FROM user_rewards WHERE reward_id = 17;
UPDATE levels SET reward_id = NULL WHERE reward_id = 17;
DELETE FROM rewards WHERE reward_id = 17;
```

### **Example 2: Safe Deletion with Backup**

```sql
-- Create a backup of the reward before deletion
CREATE TABLE rewards_backup AS 
SELECT * FROM rewards WHERE reward_id = [REWARD_ID];

-- Remove all references
DELETE FROM user_rewards WHERE reward_id = [REWARD_ID];
UPDATE levels SET reward_id = NULL WHERE reward_id = [REWARD_ID];

-- Delete the reward
DELETE FROM rewards WHERE reward_id = [REWARD_ID];
```

## 🔧 **Admin Panel Solution**

I can also create an admin endpoint to handle this automatically:

### **Enhanced Delete with Reference Cleanup**

```java
@DeleteMapping("/{id}/force")
public ResponseEntity<?> forceDeleteReward(@PathVariable Long id) {
    try {
        // 1. Remove user reward references
        userRewardRepository.deleteByRewardId(id);
        
        // 2. Remove level references
        levelRepository.updateRewardIdToNull(id);
        
        // 3. Delete the reward
        rewardRepository.deleteById(id);
        
        return ResponseEntity.ok(Map.of(
            "message", "Reward deleted successfully with all references cleaned up",
            "rewardId", id
        ));
    } catch (Exception e) {
        return ResponseEntity.badRequest().body(Map.of(
            "error", "Failed to delete reward: " + e.getMessage()
        ));
    }
}
```

## 📋 **Step-by-Step Instructions**

### **For Database Administrators:**

1. **Connect to your database** (Railway MySQL, phpMyAdmin, etc.)

2. **Identify the problematic reward:**
   ```sql
   SELECT reward_id, reward_name FROM rewards WHERE reward_id = [REWARD_ID];
   ```

3. **Check references:**
   ```sql
   SELECT 'user_rewards' as source, COUNT(*) as count 
   FROM user_rewards WHERE reward_id = [REWARD_ID]
   UNION ALL
   SELECT 'levels' as source, COUNT(*) as count 
   FROM levels WHERE reward_id = [REWARD_ID];
   ```

4. **Remove references:**
   ```sql
   DELETE FROM user_rewards WHERE reward_id = [REWARD_ID];
   UPDATE levels SET reward_id = NULL WHERE reward_id = [REWARD_ID];
   ```

5. **Delete the reward:**
   ```sql
   DELETE FROM rewards WHERE reward_id = [REWARD_ID];
   ```

### **For Non-Technical Users:**

1. **Contact your database administrator**
2. **Provide the reward ID that's failing to delete**
3. **Ask them to run the cleanup SQL commands above**

## ⚠️ **Important Considerations**

### **Before Deleting:**
- **Backup the reward data** if it might be needed later
- **Check if users have claimed this reward** - deleting might affect their reward history
- **Consider updating instead of deleting** - you could mark rewards as "inactive" instead

### **Impact of Deletion:**
- **User Rewards**: Users who earned this reward will lose the reference
- **Tier Levels**: Levels linked to this reward will lose their reward association
- **Data Integrity**: Make sure this won't break the tier progression system

## 🎯 **Recommended Approach**

1. **First**: Try to update the reward instead of deleting (mark as inactive)
2. **If deletion is necessary**: Use the cleanup SQL commands above
3. **Always**: Backup important data before deletion
4. **Consider**: Creating a "force delete" admin endpoint for easier management

Would you like me to implement any of these solutions for you?
