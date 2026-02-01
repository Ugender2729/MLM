# Simple test script to clean up legacy data for User 155
$baseUrl = "https://asmlmbackend-production.up.railway.app"
$userId = 155

Write-Host "Testing Legacy Data Cleanup for User ID $userId" -ForegroundColor Green
Write-Host ""

# Admin credentials - update these with actual admin credentials
$adminEmail = "admin@mlm.com"
$adminPassword = "Admin@123"

Write-Host "Step 1: Getting Admin Token..." -ForegroundColor Yellow

$loginBody = @{
    email = $adminEmail
    password = $adminPassword
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/login" -Method POST -Body $loginBody -ContentType "application/json"
    $token = $loginResponse.accessToken
    Write-Host "Admin login successful!" -ForegroundColor Green
} catch {
    Write-Host "Admin login failed: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "Please update admin credentials in the script." -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "Step 2: Checking Current Commission Stats..." -ForegroundColor Yellow

try {
    $statsResponse = Invoke-RestMethod -Uri "$baseUrl/api/commissions/stats/$userId" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "Current Stats:" -ForegroundColor Cyan
    Write-Host "  MLM Commissions: $($statsResponse.totalCommissions)" -ForegroundColor White
    Write-Host "  Legacy Bonuses: $($statsResponse.walletCommissionTotal)" -ForegroundColor White
    Write-Host "  Legacy Transaction Count: $($statsResponse.walletTransactionCount)" -ForegroundColor White
    
    if ($statsResponse.walletCommissionTotal -gt 0) {
        Write-Host "  Legacy data found - proceeding with cleanup..." -ForegroundColor Yellow
    } else {
        Write-Host "  No legacy data found." -ForegroundColor Green
        exit 0
    }
} catch {
    Write-Host "Failed to get stats: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 3: Executing Cleanup..." -ForegroundColor Yellow

try {
    $cleanupResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/cleanup-legacy-data/$userId" -Method POST -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "Cleanup completed!" -ForegroundColor Green
    Write-Host "Cleanup Results:" -ForegroundColor Cyan
    Write-Host "  User: $($cleanupResponse.userEmail)" -ForegroundColor White
    Write-Host "  Deleted Transactions: $($cleanupResponse.deletedTransactions)" -ForegroundColor White
    Write-Host "  Deleted Referrals: $($cleanupResponse.deletedReferrals)" -ForegroundColor White
    Write-Host "  Legacy Amount Removed: $($cleanupResponse.legacyAmountRemoved)" -ForegroundColor White
    Write-Host "  Previous Balance: $($cleanupResponse.previousBalance)" -ForegroundColor White
    Write-Host "  New Balance: $($cleanupResponse.newBalance)" -ForegroundColor White
    
} catch {
    Write-Host "Cleanup failed: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "Error details: $($_)" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "Step 4: Verifying Results..." -ForegroundColor Yellow

Start-Sleep -Seconds 2

try {
    $statsResponse = Invoke-RestMethod -Uri "$baseUrl/api/commissions/stats/$userId" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "Updated Stats:" -ForegroundColor Cyan
    Write-Host "  MLM Commissions: $($statsResponse.totalCommissions)" -ForegroundColor White
    Write-Host "  Legacy Bonuses: $($statsResponse.walletCommissionTotal)" -ForegroundColor White
    Write-Host "  Legacy Transaction Count: $($statsResponse.walletTransactionCount)" -ForegroundColor White
    
    if ($statsResponse.walletCommissionTotal -eq 0) {
        Write-Host ""
        Write-Host "SUCCESS! Legacy data removed!" -ForegroundColor Green
        Write-Host "User 155 should now show 0 instead of 50 in the app" -ForegroundColor Green
    } else {
        Write-Host ""
        Write-Host "Warning: Some legacy data may still exist" -ForegroundColor Yellow
    }
    
} catch {
    Write-Host "Failed to verify: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Next: Test User 155 login in the mobile app" -ForegroundColor Cyan
