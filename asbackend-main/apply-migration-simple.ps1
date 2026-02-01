# Simple PowerShell script to apply the rewards required referrals database migration

Write-Host "🗄️ Applying Rewards Required Referrals Database Migration..." -ForegroundColor Green
Write-Host ""

Write-Host "📋 Migration Details:" -ForegroundColor Cyan
Write-Host "• Adding 'required_referrals' column to rewards table" -ForegroundColor White
Write-Host "• Updating existing rewards with appropriate referral requirements" -ForegroundColor White
Write-Host "• Setting up tier mapping (Bronze: 1-4, Silver: 5-7, Gold: 8+)" -ForegroundColor White
Write-Host ""

Write-Host "📄 SQL Migration Script:" -ForegroundColor Yellow
Write-Host "File: asbackend/add-required-referrals-to-rewards.sql" -ForegroundColor White
Write-Host ""

Write-Host "🚀 To apply the migration, you have several options:" -ForegroundColor Green
Write-Host ""
Write-Host "Option 1: Using MySQL Command Line" -ForegroundColor Cyan
Write-Host "1. Connect to your database:" -ForegroundColor White
Write-Host "   mysql -u your_username -p your_database_name" -ForegroundColor Gray
Write-Host "2. Run the migration:" -ForegroundColor White
Write-Host "   source add-required-referrals-to-rewards.sql" -ForegroundColor Gray
Write-Host ""

Write-Host "Option 2: Using Database Management Tool" -ForegroundColor Cyan
Write-Host "1. Open phpMyAdmin, MySQL Workbench, or your preferred tool" -ForegroundColor White
Write-Host "2. Select your database" -ForegroundColor White
Write-Host "3. Copy and paste the SQL from add-required-referrals-to-rewards.sql" -ForegroundColor White
Write-Host "4. Execute the script" -ForegroundColor White
Write-Host ""

Write-Host "Option 3: Direct SQL Execution" -ForegroundColor Cyan
Write-Host "Run these SQL commands in your database:" -ForegroundColor White
Write-Host ""
Write-Host "-- Add the new column" -ForegroundColor Gray
Write-Host "ALTER TABLE rewards ADD COLUMN required_referrals INT DEFAULT NULL;" -ForegroundColor Gray
Write-Host ""
Write-Host "-- Update existing rewards" -ForegroundColor Gray
Write-Host "UPDATE rewards SET required_referrals = 1 WHERE reward_name = 'Earbuds';" -ForegroundColor Gray
Write-Host "UPDATE rewards SET required_referrals = 2 WHERE reward_name = 'Watch';" -ForegroundColor Gray
Write-Host "UPDATE rewards SET required_referrals = 3 WHERE reward_name = 'TAB';" -ForegroundColor Gray
Write-Host "UPDATE rewards SET required_referrals = 4 WHERE reward_name = 'Smart Watch';" -ForegroundColor Gray
Write-Host "UPDATE rewards SET required_referrals = 5 WHERE reward_name = 'Camera';" -ForegroundColor Gray
Write-Host "UPDATE rewards SET required_referrals = 6 WHERE reward_name = 'Royal Enfield';" -ForegroundColor Gray
Write-Host "UPDATE rewards SET required_referrals = 7 WHERE reward_name = 'MacBook';" -ForegroundColor Gray
Write-Host "UPDATE rewards SET required_referrals = 8 WHERE reward_name = '2BHK';" -ForegroundColor Gray
Write-Host ""

Write-Host "🎯 What will be updated:" -ForegroundColor Green
Write-Host "• Earbuds: 1 referral" -ForegroundColor White
Write-Host "• Watch: 2 referrals" -ForegroundColor White
Write-Host "• TAB: 3 referrals" -ForegroundColor White
Write-Host "• Smart Watch: 4 referrals" -ForegroundColor White
Write-Host "• Camera: 5 referrals" -ForegroundColor White
Write-Host "• Royal Enfield: 6 referrals" -ForegroundColor White
Write-Host "• MacBook: 7 referrals" -ForegroundColor White
Write-Host "• 2BHK: 8 referrals" -ForegroundColor White
Write-Host ""

Write-Host "🎉 After migration, you can:" -ForegroundColor Green
Write-Host "1. Test the admin rewards page" -ForegroundColor White
Write-Host "2. Verify existing rewards show referral requirements" -ForegroundColor White
Write-Host "3. Try adding new rewards with referral requirements" -ForegroundColor White
Write-Host "4. Run tests: ./test-rewards-required-referrals.ps1" -ForegroundColor White
Write-Host ""

Write-Host "🔗 Backend URL: https://asmlmbackend-production.up.railway.app" -ForegroundColor Blue
Write-Host "📊 New API Endpoints:" -ForegroundColor Blue
Write-Host "   GET /api/rewards/by-referrals/{referrals}" -ForegroundColor Gray
Write-Host "   GET /api/rewards/tier-mapping" -ForegroundColor Gray
