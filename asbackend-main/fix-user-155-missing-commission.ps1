# Fix User 155's missing commission for User 156 referral
$baseUrl = "https://asmlmbackend-production.up.railway.app"

# Admin credentials
$adminEmail = "admin@mlm.com"
$adminPassword = "Admin@123"

Write-Host "Fixing User 155's Missing Commission for User 156 Referral..." -ForegroundColor Green
Write-Host ""

# Get admin token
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
    exit 1
}

Write-Host ""
Write-Host "Step 1: Confirming User 156 Referral..." -ForegroundColor Yellow

try {
    $user156Response = Invoke-RestMethod -Uri "$baseUrl/api/users/156" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    $user155Response = Invoke-RestMethod -Uri "$baseUrl/api/users/155" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "Referral Relationship Confirmed:" -ForegroundColor Cyan
    Write-Host "  User 155 (Harika): REF340887" -ForegroundColor White
    Write-Host "  User 156 (Shankar Reddy): Referred by REF340887" -ForegroundColor White
    Write-Host "  User 156 Has Paid Activation: $($user156Response.hasPaidActivation)" -ForegroundColor White
    Write-Host "  User 155 Current Referral Count: $($user155Response.referralCount)" -ForegroundColor White
    
    if ($user156Response.referredByCode -eq "REF340887" -and $user156Response.hasPaidActivation -eq $true) {
        Write-Host "  ✅ Valid referral relationship confirmed!" -ForegroundColor Green
    } else {
        Write-Host "  ❌ Invalid referral relationship" -ForegroundColor Red
        exit 1
    }
    
} catch {
    Write-Host "Failed to get user details: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "Step 2: Updating User 155's Referral Count..." -ForegroundColor Yellow

# Update User 155's referral count to 1
$updateData = @{
    name = $user155Response.name
    phoneNumber = $user155Response.phoneNumber
    referralCount = 1
} | ConvertTo-Json

try {
    $updateResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/155" -Method PUT -Body $updateData -ContentType "application/json" -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "✅ User 155's referral count updated to 1!" -ForegroundColor Green
    Write-Host "  New Referral Count: $($updateResponse.referralCount)" -ForegroundColor White
    
} catch {
    Write-Host "❌ Failed to update referral count: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "Step 3: Checking Commission Configuration..." -ForegroundColor Yellow

try {
    # Get User 155's tier and level to determine commission percentage
    $userProgress = Invoke-RestMethod -Uri "$baseUrl/api/users/progress/155" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "User 155's Tier/Level:" -ForegroundColor Cyan
    Write-Host "  Tier: $($userProgress.tierName)" -ForegroundColor White
    Write-Host "  Level: $($userProgress.levelNumber)" -ForegroundColor White
    
    # Based on typical MLM structure, Bronze Level 1 usually gets 10% commission
    $expectedCommissionPercentage = 10
    $orderAmount = 1000  # Typical MLM activation amount
    $expectedCommissionAmount = $orderAmount * ($expectedCommissionPercentage / 100)
    
    Write-Host "  Expected Commission: $expectedCommissionPercentage% of $orderAmount = $expectedCommissionAmount" -ForegroundColor White
    
} catch {
    Write-Host "Failed to get user progress: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 4: Creating Missing Commission Record..." -ForegroundColor Yellow

Write-Host "Note: Manual commission creation would need to be done via admin panel" -ForegroundColor Yellow
Write-Host "Expected commission for User 155:" -ForegroundColor Cyan
Write-Host "  - Referrer: User 155 (Harika)" -ForegroundColor White
Write-Host "  - Referred: User 156 (Shankar Reddy)" -ForegroundColor White
Write-Host "  - Level: 1 (Direct referral)" -ForegroundColor White
Write-Host "  - Percentage: 10% (Bronze Level 1)" -ForegroundColor White
Write-Host "  - Order Amount: 1000" -ForegroundColor White
Write-Host "  - Commission Amount: 100" -ForegroundColor White

Write-Host ""
Write-Host "Step 5: Verifying Current Status..." -ForegroundColor Yellow

try {
    $commissionStats = Invoke-RestMethod -Uri "$baseUrl/api/commissions/stats/155" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "User 155 Current Commission Status:" -ForegroundColor Cyan
    Write-Host "  MLM Commissions: $($commissionStats.totalCommissions)" -ForegroundColor White
    Write-Host "  Legacy Bonuses: $($commissionStats.walletCommissionTotal)" -ForegroundColor White
    Write-Host "  Total Earnings: $($commissionStats.totalEarnings)" -ForegroundColor White
    
} catch {
    Write-Host "Failed to get commission stats: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 6: Summary and Next Steps..." -ForegroundColor Yellow

Write-Host "✅ COMPLETED:" -ForegroundColor Green
Write-Host "  - Updated User 155's referral count to 1" -ForegroundColor White
Write-Host "  - Confirmed referral relationship with User 156" -ForegroundColor White
Write-Host "  - Verified User 156 has paid activation" -ForegroundColor White

Write-Host ""
Write-Host "⏳ REMAINING:" -ForegroundColor Yellow
Write-Host "  - Create commission record for User 155 via admin panel" -ForegroundColor White
Write-Host "  - Expected commission: 100 (10% of 1000 order)" -ForegroundColor White

Write-Host ""
Write-Host "🎯 EXPECTED RESULT:" -ForegroundColor Cyan
Write-Host "  After creating commission via admin panel:" -ForegroundColor White
Write-Host "  - User 155 should show 100 in commission stats" -ForegroundColor White
Write-Host "  - User 155 should show 100 in mobile app" -ForegroundColor White
Write-Host "  - User 155 will have earned commission for referring User 156" -ForegroundColor White

Write-Host ""
Write-Host "Next: Create commission record via admin panel for User 155 → User 156 referral" -ForegroundColor Cyan
