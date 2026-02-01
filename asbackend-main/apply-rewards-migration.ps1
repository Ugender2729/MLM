# PowerShell script to apply the rewards required referrals database migration
# This script will add the required_referrals column and populate existing data

Write-Host "🗄️ Applying Rewards Required Referrals Database Migration..." -ForegroundColor Green
Write-Host ""

# Database connection details
# Update these with your actual database credentials
$dbHost = "localhost"
$dbPort = "3306"
$dbName = "your_database_name"
$dbUser = "your_username"
$dbPassword = "your_password"

Write-Host "📋 Migration Details:" -ForegroundColor Cyan
Write-Host "• Adding 'required_referrals' column to rewards table" -ForegroundColor White
Write-Host "• Updating existing rewards with appropriate referral requirements" -ForegroundColor White
Write-Host "• Setting up tier mapping (Bronze: 1-4, Silver: 5-7, Gold: 8+)" -ForegroundColor White
Write-Host ""

# Check if MySQL is available
Write-Host "🔍 Checking MySQL availability..." -ForegroundColor Yellow
try {
    $mysqlVersion = mysql --version
    Write-Host "✅ MySQL found: $mysqlVersion" -ForegroundColor Green
} catch {
    Write-Host "❌ MySQL not found in PATH. Please ensure MySQL client is installed." -ForegroundColor Red
    Write-Host "Alternative: You can run the SQL script manually using your preferred database client." -ForegroundColor Yellow
    Write-Host ""
    Write-Host "📄 SQL Script Location: asbackend/add-required-referrals-to-rewards.sql" -ForegroundColor Blue
    exit 1
}

Write-Host ""
Write-Host "⚠️  IMPORTANT: Please update the database credentials in this script before running!" -ForegroundColor Red
Write-Host "Current settings:" -ForegroundColor Yellow
Write-Host "  Host: $dbHost" -ForegroundColor White
Write-Host "  Port: $dbPort" -ForegroundColor White
Write-Host "  Database: $dbName" -ForegroundColor White
Write-Host "  User: $dbUser" -ForegroundColor White
Write-Host ""
Write-Host "📝 To update credentials, edit this script and modify the variables at the top." -ForegroundColor Cyan
Write-Host ""

# Ask for confirmation
$confirm = Read-Host "Do you want to proceed with the migration? (y/N)"
if ($confirm -ne "y" -and $confirm -ne "Y") {
    Write-Host "❌ Migration cancelled by user." -ForegroundColor Red
    Write-Host ""
    Write-Host "📄 You can run the SQL script manually:" -ForegroundColor Blue
    Write-Host "   File: asbackend/add-required-referrals-to-rewards.sql" -ForegroundColor Gray
    exit 0
}

Write-Host ""
Write-Host "🚀 Starting migration..." -ForegroundColor Green

# Create a temporary SQL file with the migration
$migrationSQL = @"
-- Add required_referrals column to rewards table
ALTER TABLE rewards ADD COLUMN required_referrals INT DEFAULT NULL;

-- Update existing rewards with appropriate referral requirements
UPDATE rewards SET required_referrals = 1 WHERE reward_name = 'Earbuds';
UPDATE rewards SET required_referrals = 2 WHERE reward_name = 'Watch';
UPDATE rewards SET required_referrals = 3 WHERE reward_name = 'TAB';
UPDATE rewards SET required_referrals = 4 WHERE reward_name = 'Smart Watch';
UPDATE rewards SET required_referrals = 5 WHERE reward_name = 'Camera';
UPDATE rewards SET required_referrals = 6 WHERE reward_name = 'Royal Enfield';
UPDATE rewards SET required_referrals = 7 WHERE reward_name = 'MacBook';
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
"@

$tempSQLFile = "temp_migration.sql"
$migrationSQL | Out-File -FilePath $tempSQLFile -Encoding UTF8

try {
    # Run the migration
    Write-Host "📊 Executing migration..." -ForegroundColor Yellow
    
    # Build MySQL command
    $mysqlCmd = "mysql -h $dbHost -P $dbPort -u $dbUser -p$dbPassword $dbName < $tempSQLFile"
    
    # Execute the migration
    Invoke-Expression $mysqlCmd
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ Migration completed successfully!" -ForegroundColor Green
        Write-Host ""
        Write-Host "🎯 What was updated:" -ForegroundColor Cyan
        Write-Host "• Added 'required_referrals' column to rewards table" -ForegroundColor White
        Write-Host "• Updated existing rewards with referral requirements:" -ForegroundColor White
        Write-Host "  - Earbuds: 1 referral" -ForegroundColor Gray
        Write-Host "  - Watch: 2 referrals" -ForegroundColor Gray
        Write-Host "  - TAB: 3 referrals" -ForegroundColor Gray
        Write-Host "  - Smart Watch: 4 referrals" -ForegroundColor Gray
        Write-Host "  - Camera: 5 referrals" -ForegroundColor Gray
        Write-Host "  - Royal Enfield: 6 referrals" -ForegroundColor Gray
        Write-Host "  - MacBook: 7 referrals" -ForegroundColor Gray
        Write-Host "  - 2BHK: 8 referrals" -ForegroundColor Gray
        
        Write-Host ""
        Write-Host "🎉 Next Steps:" -ForegroundColor Green
        Write-Host "1. Test the admin rewards page" -ForegroundColor White
        Write-Host "2. Verify existing rewards show referral requirements" -ForegroundColor White
        Write-Host "3. Try adding a new reward with referral requirements" -ForegroundColor White
        Write-Host "4. Run the test script: ./test-rewards-required-referrals.ps1" -ForegroundColor White
    } else {
        Write-Host "❌ Migration failed!" -ForegroundColor Red
        Write-Host "Please check your database credentials and try again." -ForegroundColor Red
        Write-Host ""
        Write-Host "📄 You can also run the SQL script manually:" -ForegroundColor Blue
        Write-Host "   File: asbackend/add-required-referrals-to-rewards.sql" -ForegroundColor Gray
    }
} catch {
    Write-Host "❌ Error during migration: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host ""
    Write-Host "📄 Please run the SQL script manually:" -ForegroundColor Blue
    Write-Host "   File: asbackend/add-required-referrals-to-rewards.sql" -ForegroundColor Gray
} finally {
    # Clean up temporary file
    if (Test-Path $tempSQLFile) {
        Remove-Item $tempSQLFile
    }
}

Write-Host ""
Write-Host "🔗 Backend URL: https://asmlmbackend-production.up.railway.app" -ForegroundColor Blue
Write-Host "📊 New API Endpoints:" -ForegroundColor Blue
Write-Host "   GET /api/rewards/by-referrals/{referrals}" -ForegroundColor Gray
Write-Host "   GET /api/rewards/tier-mapping" -ForegroundColor Gray
