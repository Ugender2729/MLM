# Manual Database Migration Guide

## 🎯 **Quick Migration Steps**

### **Option 1: Using MySQL Command Line**
```bash
# Connect to your database
mysql -u your_username -p your_database_name

# Run the migration SQL
source asbackend/add-required-referrals-to-rewards.sql
```

### **Option 2: Using Database Management Tool**
1. Open your database management tool (phpMyAdmin, MySQL Workbench, etc.)
2. Select your database
3. Copy and paste the contents of `asbackend/add-required-referrals-to-rewards.sql`
4. Execute the script

### **Option 3: Using PowerShell Script**
```bash
# Run the automated script
./asbackend/apply-rewards-migration.ps1
```

## 📋 **What the Migration Does**

### **Step 1: Add Column**
```sql
ALTER TABLE rewards ADD COLUMN required_referrals INT DEFAULT NULL;
```

### **Step 2: Update Existing Rewards**
- **Earbuds** → 1 referral
- **Watch** → 2 referrals  
- **TAB** → 3 referrals
- **Smart Watch** → 4 referrals
- **Camera** → 5 referrals
- **Royal Enfield** → 6 referrals
- **MacBook** → 7 referrals
- **2BHK** → 8 referrals

### **Step 3: Verify Results**
The script includes a SELECT statement to show all rewards with their new referral requirements.

## ✅ **Expected Results After Migration**

### **Before Migration:**
```
| reward_id | reward_name | reward_value | required_referrals |
|-----------|-------------|--------------|-------------------|
| 1         | Earbuds     | 3000         | NULL              |
| 2         | Watch       | 7000         | NULL              |
```

### **After Migration:**
```
| reward_id | reward_name | reward_value | required_referrals |
|-----------|-------------|--------------|-------------------|
| 1         | Earbuds     | 3000         | 1                 |
| 2         | Watch       | 7000         | 2                 |
```

## 🧪 **Testing After Migration**

### **1. Admin Panel Test**
- Go to Rewards section
- Verify existing rewards show referral requirements
- Try adding a new reward with referral requirements

### **2. API Test**
```bash
# Test the new endpoints
curl -H "Authorization: Bearer YOUR_TOKEN" \
  https://asmlmbackend-production.up.railway.app/api/rewards/tier-mapping
```

### **3. Full Test Suite**
```bash
# Run the comprehensive test
./asbackend/test-rewards-required-referrals.ps1
```

## 🚨 **Troubleshooting**

### **If Migration Fails:**
1. Check database permissions
2. Verify table name is `rewards` (not `reward`)
3. Ensure no existing column named `required_referrals`
4. Check for foreign key constraints

### **If Admin Panel Shows Errors:**
1. Clear browser cache
2. Restart the backend application
3. Check backend logs for errors

### **If API Endpoints Don't Work:**
1. Verify backend deployment was successful
2. Check if the new code is actually deployed
3. Test with Postman or curl

## 📞 **Need Help?**

If you encounter any issues:
1. Check the backend logs
2. Verify database connection
3. Test with a simple SELECT query first
4. Contact support with specific error messages
