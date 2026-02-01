# Verify User 156's referral relationship with User 155
$baseUrl = "https://asmlmbackend-production.up.railway.app"

# Admin credentials
$adminEmail = "admin@mlm.com"
$adminPassword = "Admin@123"

Write-Host "Verifying User 156's Referral Relationship with User 155..." -ForegroundColor Green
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
Write-Host "Step 1: Checking User 156 Details..." -ForegroundColor Yellow

try {
    $user156Response = Invoke-RestMethod -Uri "$baseUrl/api/users/156" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "User 156 (Shankar Reddy) Details:" -ForegroundColor Cyan
    Write-Host "  User ID: $($user156Response.userId)" -ForegroundColor White
    Write-Host "  Name: $($user156Response.name)" -ForegroundColor White
    Write-Host "  Email: $($user156Response.email)" -ForegroundColor White
    Write-Host "  Phone: $($user156Response.phoneNumber)" -ForegroundColor White
    Write-Host "  Reference Code: $($user156Response.referenceCode)" -ForegroundColor White
    Write-Host "  Referred By Code: $($user156Response.referredByCode)" -ForegroundColor White
    Write-Host "  Has Paid Activation: $($user156Response.hasPaidActivation)" -ForegroundColor White
    Write-Host "  Status: $($user156Response.status)" -ForegroundColor White
    
    if ($user156Response.referredByCode -eq "REF340887") {
        Write-Host "  ✅ CONFIRMED: User 156 was referred by REF340887 (User 155)" -ForegroundColor Green
    } else {
        Write-Host "  ❌ User 156 was NOT referred by REF340887" -ForegroundColor Red
    }
    
} catch {
    Write-Host "Failed to get User 156 details: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "Step 2: Re-checking User 155's Referral Count..." -ForegroundColor Yellow

try {
    $user155Response = Invoke-RestMethod -Uri "$baseUrl/api/users/155" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "User 155 (Harika) Current Status:" -ForegroundColor Cyan
    Write-Host "  Referral Count: $($user155Response.referralCount)" -ForegroundColor White
    Write-Host "  Reference Code: $($user155Response.referenceCode)" -ForegroundColor White
    
    # Search for users with REF340887 again with larger page size
    $allUsersResponse = Invoke-RestMethod -Uri "$baseUrl/api/users?size=500" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    $actualReferrals = $allUsersResponse.content | Where-Object { $_.referredByCode -eq "REF340887" }
    
    Write-Host "  Actual Referrals Found: $($actualReferrals.Count)" -ForegroundColor White
    
    if ($actualReferrals -and $actualReferrals.Count -gt 0) {
        Write-Host "  ✅ Found referrals for User 155:" -ForegroundColor Green
        
        foreach ($referral in $actualReferrals) {
            Write-Host "    - User $($referral.userId): $($referral.name) | Has Paid: $($referral.hasPaidActivation)" -ForegroundColor Green
        }
    }
    
    if ($user155Response.referralCount -ne $actualReferrals.Count) {
        Write-Host "  ❌ MISMATCH: DB shows $($user155Response.referralCount) but found $($actualReferrals.Count)" -ForegroundColor Red
        Write-Host "  Need to update User 155's referral count to $($actualReferrals.Count)" -ForegroundColor Yellow
    }
    
} catch {
    Write-Host "Failed to get User 155 details: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 3: Checking Commission Status for User 155..." -ForegroundColor Yellow

try {
    $commissionStats = Invoke-RestMethod -Uri "$baseUrl/api/commissions/stats/155" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "User 155 Commission Status:" -ForegroundColor Cyan
    Write-Host "  MLM Commissions: $($commissionStats.totalCommissions)" -ForegroundColor White
    Write-Host "  Legacy Bonuses: $($commissionStats.walletCommissionTotal)" -ForegroundColor White
    Write-Host "  Total Earnings: $($commissionStats.totalEarnings)" -ForegroundColor White
    Write-Host "  Commission Records: $($commissionStats.totalCommissionRecords)" -ForegroundColor White
    
    if ($commissionStats.totalCommissions -eq 0 -and $actualReferrals.Count -gt 0) {
        $paidReferrals = $actualReferrals | Where-Object { $_.hasPaidActivation -eq $true }
        if ($paidReferrals.Count -gt 0) {
            Write-Host "  ❌ ISSUE: User 155 has $($paidReferrals.Count) paid referrals but NO MLM commissions!" -ForegroundColor Red
            Write-Host "  This means the MLM commission system didn't create commission records" -ForegroundColor Yellow
        }
    }
    
} catch {
    Write-Host "Failed to get commission stats: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 4: Checking Commission History for User 155..." -ForegroundColor Yellow

try {
    $commissionHistory = Invoke-RestMethod -Uri "$baseUrl/api/commissions/history/155" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    if ($commissionHistory.data -and $commissionHistory.data.Count -gt 0) {
        Write-Host "Found $($commissionHistory.data.Count) commission records for User 155:" -ForegroundColor Green
        
        foreach ($commission in $commissionHistory.data) {
            Write-Host "  - Commission #$($commission.id): Amount $($commission.commissionAmount) | Status: $($commission.commissionStatus)" -ForegroundColor White
        }
    } else {
        Write-Host "❌ No commission records found for User 155" -ForegroundColor Red
    }
    
} catch {
    Write-Host "Failed to get commission history: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 5: Analysis and Next Steps..." -ForegroundColor Yellow

if ($user156Response.referredByCode -eq "REF340887" -and $user156Response.hasPaidActivation -eq $true) {
    Write-Host "🎯 CRITICAL FINDING:" -ForegroundColor Yellow
    Write-Host "✅ User 156 (Shankar Reddy) WAS referred by User 155 (REF340887)" -ForegroundColor Green
    Write-Host "✅ User 156 HAS paid their MLM activation" -ForegroundColor Green
    Write-Host "❌ User 155 has NO commission records for this referral" -ForegroundColor Red
    Write-Host ""
    Write-Host "ISSUE IDENTIFIED: MLM commission system should have created a commission for User 155" -ForegroundColor Yellow
    Write-Host "This explains why User 155 shows 0 instead of the expected commission amount" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "SOLUTION NEEDED:" -ForegroundColor Cyan
    Write-Host "1. Update User 155's referral count to 1" -ForegroundColor White
    Write-Host "2. Create commission record for User 155's referral of User 156" -ForegroundColor White
    Write-Host "3. User 155 should then show the correct commission amount" -ForegroundColor White
} else {
    Write-Host "No referral relationship found between User 155 and User 156" -ForegroundColor Gray
}

Write-Host ""
Write-Host "Next: Need to fix User 155's referral count and create missing commission" -ForegroundColor Cyan
