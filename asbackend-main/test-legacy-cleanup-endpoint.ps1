# PowerShell script to test the legacy data cleanup endpoint for User ID 155
# This script calls the new admin endpoint to clean up legacy referral bonus data

$baseUrl = "https://asmlmbackend-production.up.railway.app"
$userId = 155

Write-Host "🧹 Testing Legacy Data Cleanup for User ID $userId" -ForegroundColor Green
Write-Host ""

# Admin credentials (you'll need to update these with actual admin credentials)
$adminEmail = "admin@example.com"
$adminPassword = "admin123"

Write-Host "🔐 Step 1: Getting Admin Authentication Token..." -ForegroundColor Yellow

# Login as admin to get token
$loginBody = @{
    email = $adminEmail
    password = $adminPassword
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/login" -Method POST -Body $loginBody -ContentType "application/json"
    $token = $loginResponse.accessToken
    Write-Host "✅ Admin login successful!" -ForegroundColor Green
} catch {
    Write-Host "❌ Admin login failed: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "Please update the admin credentials in this script." -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "🔍 Step 2: Checking User 155's Current Commission Stats..." -ForegroundColor Yellow

# Check current commission stats
try {
    $statsResponse = Invoke-RestMethod -Uri "$baseUrl/api/commissions/stats/$userId" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "📊 Current Commission Stats:" -ForegroundColor Cyan
    Write-Host "   Total Commissions (MLM): $($statsResponse.totalCommissions)" -ForegroundColor White
    Write-Host "   Wallet Commission Total (Legacy): $($statsResponse.walletCommissionTotal)" -ForegroundColor White
    Write-Host "   Wallet Transaction Count: $($statsResponse.walletTransactionCount)" -ForegroundColor White
    Write-Host "   Total Earnings: $($statsResponse.totalEarnings)" -ForegroundColor White
    
    if ($statsResponse.walletCommissionTotal -gt 0) {
        Write-Host "⚠️ Legacy data found - proceeding with cleanup..." -ForegroundColor Yellow
    } else {
        Write-Host "✅ No legacy data found for User $userId" -ForegroundColor Green
        exit 0
    }
} catch {
    Write-Host "❌ Failed to get commission stats: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "🧹 Step 3: Executing Legacy Data Cleanup..." -ForegroundColor Yellow

# Call the cleanup endpoint
try {
    $cleanupResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/cleanup-legacy-data/$userId" -Method POST -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "✅ Legacy data cleanup completed!" -ForegroundColor Green
    Write-Host ""
    Write-Host "📋 Cleanup Results:" -ForegroundColor Cyan
    Write-Host "   User ID: $($cleanupResponse.userId)" -ForegroundColor White
    Write-Host "   User Email: $($cleanupResponse.userEmail)" -ForegroundColor White
    Write-Host "   Deleted Transactions: $($cleanupResponse.deletedTransactions)" -ForegroundColor White
    Write-Host "   Deleted Referrals: $($cleanupResponse.deletedReferrals)" -ForegroundColor White
    Write-Host "   Legacy Amount Removed: $($cleanupResponse.legacyAmountRemoved)" -ForegroundColor White
    Write-Host "   Previous Balance: $($cleanupResponse.previousBalance)" -ForegroundColor White
    Write-Host "   New Balance: $($cleanupResponse.newBalance)" -ForegroundColor White
    
} catch {
    Write-Host "❌ Cleanup failed: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "Response: $($_.Exception.Response)" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "🔍 Step 4: Verifying Cleanup Results..." -ForegroundColor Yellow

# Wait a moment for the database to update
Start-Sleep -Seconds 3

# Check commission stats again
try {
    $statsResponse = Invoke-RestMethod -Uri "$baseUrl/api/commissions/stats/$userId" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "📊 Updated Commission Stats:" -ForegroundColor Cyan
    Write-Host "   Total Commissions (MLM): $($statsResponse.totalCommissions)" -ForegroundColor White
    Write-Host "   Wallet Commission Total (Legacy): $($statsResponse.walletCommissionTotal)" -ForegroundColor White
    Write-Host "   Wallet Transaction Count: $($statsResponse.walletTransactionCount)" -ForegroundColor White
    Write-Host "   Total Earnings: $($statsResponse.totalEarnings)" -ForegroundColor White
    
    if ($statsResponse.walletCommissionTotal -eq 0) {
        Write-Host ""
        Write-Host "🎉 SUCCESS! Legacy data has been removed!" -ForegroundColor Green
        Write-Host "✅ User 155 should now show 0 in the user app instead of 50" -ForegroundColor Green
    } else {
        Write-Host ""
        Write-Host "⚠️ Warning: Some legacy data may still exist" -ForegroundColor Yellow
        Write-Host "Legacy amount: $($statsResponse.walletCommissionTotal)" -ForegroundColor Yellow
    }
    
} catch {
    Write-Host "❌ Failed to verify cleanup: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "🎯 Next Steps:" -ForegroundColor Cyan
Write-Host "1. Test User 155 login in the user app" -ForegroundColor White
Write-Host "2. Check if commission amount shows 0 instead of 50" -ForegroundColor White
Write-Host "3. If still showing 50, check if frontend is using cached data" -ForegroundColor White
