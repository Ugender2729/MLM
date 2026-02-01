# Database Migration Helper Script
# This script will help you apply the rewards required referrals migration

Write-Host "🗄️ Rewards Required Referrals - Database Migration Helper" -ForegroundColor Green
Write-Host ""

Write-Host "📋 What we need to do:" -ForegroundColor Cyan
Write-Host "1. Add 'required_referrals' column to rewards table" -ForegroundColor White
Write-Host "2. Update existing rewards with referral requirements" -ForegroundColor White
Write-Host "3. Verify the changes" -ForegroundColor White
Write-Host ""

# Check for common database tools
Write-Host "🔍 Checking for database tools..." -ForegroundColor Yellow

# Check for MySQL
try {
    $mysqlVersion = mysql --version 2>$null
    if ($mysqlVersion) {
        Write-Host "✅ MySQL command line found" -ForegroundColor Green
        $hasMySQL = $true
    } else {
        $hasMySQL = $false
    }
} catch {
    $hasMySQL = $false
}

# Check for common database management tools
$tools = @()
if (Get-Command "mysql" -ErrorAction SilentlyContinue) { $tools += "MySQL CLI" }
if (Test-Path "C:\xampp\mysql\bin\mysql.exe") { $tools += "XAMPP MySQL" }
if (Test-Path "C:\wamp64\bin\mysql\mysql*\bin\mysql.exe") { $tools += "WAMP MySQL" }
if (Test-Path "C:\Program Files\MySQL\MySQL*\bin\mysql.exe") { $tools += "MySQL Server" }

if ($tools.Count -gt 0) {
    Write-Host "✅ Found database tools: $($tools -join ', ')" -ForegroundColor Green
} else {
    Write-Host "⚠️ No MySQL command line tools found" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "🎯 Migration Options:" -ForegroundColor Cyan
Write-Host ""

Write-Host "Option 1: Using Database Management Tool (Recommended)" -ForegroundColor Green
Write-Host "1. Open phpMyAdmin, MySQL Workbench, or your preferred database tool" -ForegroundColor White
Write-Host "2. Select your database" -ForegroundColor White
Write-Host "3. Go to SQL tab/query editor" -ForegroundColor White
Write-Host "4. Copy and paste the SQL below" -ForegroundColor White
Write-Host "5. Execute the script" -ForegroundColor White
Write-Host ""

Write-Host "Option 2: Using Command Line (if MySQL is installed)" -ForegroundColor Green
Write-Host "1. Open command prompt or PowerShell as Administrator" -ForegroundColor White
Write-Host "2. Run: mysql -u your_username -p your_database_name" -ForegroundColor White
Write-Host "3. Copy and paste the SQL below" -ForegroundColor White
Write-Host "4. Press Enter to execute" -ForegroundColor White
Write-Host ""

Write-Host "Option 3: Using XAMPP/WAMP Control Panel" -ForegroundColor Green
Write-Host "1. Open XAMPP/WAMP control panel" -ForegroundColor White
Write-Host "2. Start MySQL service" -ForegroundColor White
Write-Host "3. Open phpMyAdmin from the control panel" -ForegroundColor White
Write-Host "4. Select your database and run the SQL below" -ForegroundColor White
Write-Host ""

Write-Host "📄 SQL Migration Script:" -ForegroundColor Yellow
Write-Host "================================================" -ForegroundColor Gray
Write-Host ""
Write-Host "-- Add required_referrals column to rewards table" -ForegroundColor Cyan
Write-Host "ALTER TABLE rewards ADD COLUMN required_referrals INT DEFAULT NULL;" -ForegroundColor White
Write-Host ""
Write-Host "-- Update existing rewards with appropriate referral requirements" -ForegroundColor Cyan
Write-Host "UPDATE rewards SET required_referrals = 1 WHERE reward_name = 'Earbuds';" -ForegroundColor White
Write-Host "UPDATE rewards SET required_referrals = 2 WHERE reward_name = 'Watch';" -ForegroundColor White
Write-Host "UPDATE rewards SET required_referrals = 3 WHERE reward_name = 'TAB';" -ForegroundColor White
Write-Host "UPDATE rewards SET required_referrals = 4 WHERE reward_name = 'Smart Watch';" -ForegroundColor White
Write-Host "UPDATE rewards SET required_referrals = 5 WHERE reward_name = 'Camera';" -ForegroundColor White
Write-Host "UPDATE rewards SET required_referrals = 6 WHERE reward_name = 'Royal Enfield';" -ForegroundColor White
Write-Host "UPDATE rewards SET required_referrals = 7 WHERE reward_name = 'MacBook';" -ForegroundColor White
Write-Host "UPDATE rewards SET required_referrals = 8 WHERE reward_name = '2BHK';" -ForegroundColor White
Write-Host ""
Write-Host "-- Verify the updates" -ForegroundColor Cyan
Write-Host "SELECT reward_id, reward_name, reward_value, required_referrals FROM rewards ORDER BY required_referrals ASC;" -ForegroundColor White
Write-Host ""
Write-Host "================================================" -ForegroundColor Gray
Write-Host ""

Write-Host "🎯 What this will do:" -ForegroundColor Green
Write-Host "• Add 'required_referrals' column to rewards table" -ForegroundColor White
Write-Host "• Set Earbuds → 1 referral" -ForegroundColor White
Write-Host "• Set Watch → 2 referrals" -ForegroundColor White
Write-Host "• Set TAB → 3 referrals" -ForegroundColor White
Write-Host "• Set Smart Watch → 4 referrals" -ForegroundColor White
Write-Host "• Set Camera → 5 referrals" -ForegroundColor White
Write-Host "• Set Royal Enfield → 6 referrals" -ForegroundColor White
Write-Host "• Set MacBook → 7 referrals" -ForegroundColor White
Write-Host "• Set 2BHK → 8 referrals" -ForegroundColor White
Write-Host ""

Write-Host "✅ After migration, you can:" -ForegroundColor Green
Write-Host "1. Test admin panel: https://asmlm-production.up.railway.app/rewards" -ForegroundColor White
Write-Host "2. Verify existing rewards show referral requirements" -ForegroundColor White
Write-Host "3. Try adding new rewards with referral requirements" -ForegroundColor White
Write-Host "4. Test the tier mapping functionality" -ForegroundColor White
Write-Host ""

Write-Host "🚨 Important Notes:" -ForegroundColor Red
Write-Host "• Make sure you have a backup of your database before running the migration" -ForegroundColor White
Write-Host "• The migration is safe and only adds a new column" -ForegroundColor White
Write-Host "• If you get an error about column already existing, that's fine - it means it's already applied" -ForegroundColor White
Write-Host ""

Write-Host "📞 Need help?" -ForegroundColor Blue
Write-Host "If you encounter any issues, check:" -ForegroundColor White
Write-Host "• Database connection is working" -ForegroundColor Gray
Write-Host "• You have proper permissions" -ForegroundColor Gray
Write-Host "• The 'rewards' table exists" -ForegroundColor Gray
