# Check User 155's referrals and their payment status
$baseUrl = "https://asmlmbackend-production.up.railway.app"

# Admin credentials
$adminEmail = "admin@mlm.com"
$adminPassword = "Admin@123"

Write-Host "Checking User 155's Referrals and Payment Status..." -ForegroundColor Green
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
Write-Host "Step 1: Checking User 155's Profile and Referrals..." -ForegroundColor Yellow

try {
    $userResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/155" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "User 155 Profile:" -ForegroundColor Cyan
    Write-Host "  Name: $($userResponse.name)" -ForegroundColor White
    Write-Host "  Email: $($userResponse.email)" -ForegroundColor White
    Write-Host "  Phone: $($userResponse.phoneNumber)" -ForegroundColor White
    Write-Host "  Reference Code: $($userResponse.referenceCode)" -ForegroundColor White
    Write-Host "  Referral Count: $($userResponse.referralCount)" -ForegroundColor White
    Write-Host "  Has Paid Activation: $($userResponse.hasPaidActivation)" -ForegroundColor White
    Write-Host "  Is First Order: $($userResponse.isFirstOrder)" -ForegroundColor White
    
    if ($userResponse.referralCount -gt 0) {
        Write-Host "  ✅ User 155 has $($userResponse.referralCount) referral(s)!" -ForegroundColor Green
    } else {
        Write-Host "  ❌ User 155 has no referrals" -ForegroundColor Red
    }
    
} catch {
    Write-Host "Failed to get user profile: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 2: Checking User 155's Referred Users..." -ForegroundColor Yellow

try {
    # Get all users and filter those referred by User 155
    $allUsersResponse = Invoke-RestMethod -Uri "$baseUrl/api/users" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    $referredUsers = $allUsersResponse.content | Where-Object { $_.referredByCode -eq $userResponse.referenceCode }
    
    if ($referredUsers -and $referredUsers.Count -gt 0) {
        Write-Host "Found $($referredUsers.Count) referred user(s):" -ForegroundColor Green
        
        foreach ($referredUser in $referredUsers) {
            Write-Host ""
            Write-Host "  Referred User: $($referredUser.name) (ID: $($referredUser.userId))" -ForegroundColor Cyan
            Write-Host "    Email: $($referredUser.email)" -ForegroundColor White
            Write-Host "    Phone: $($referredUser.phoneNumber)" -ForegroundColor White
            Write-Host "    Has Paid Activation: $($referredUser.hasPaidActivation)" -ForegroundColor White
            Write-Host "    Is First Order: $($referredUser.isFirstOrder)" -ForegroundColor White
            Write-Host "    Status: $($referredUser.status)" -ForegroundColor White
            
            if ($referredUser.hasPaidActivation -eq $true) {
                Write-Host "    ✅ This user has PAID their MLM activation!" -ForegroundColor Green
            } else {
                Write-Host "    ❌ This user has NOT paid their MLM activation" -ForegroundColor Red
            }
        }
    } else {
        Write-Host "❌ No referred users found for User 155" -ForegroundColor Red
    }
    
} catch {
    Write-Host "Failed to get referred users: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 3: Checking Commission Records for User 155..." -ForegroundColor Yellow

try {
    $commissionHistoryResponse = Invoke-RestMethod -Uri "$baseUrl/api/commissions/history/155" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    if ($commissionHistoryResponse.data -and $commissionHistoryResponse.data.Count -gt 0) {
        Write-Host "Found $($commissionHistoryResponse.data.Count) commission record(s) for User 155:" -ForegroundColor Green
        
        foreach ($commission in $commissionHistoryResponse.data) {
            Write-Host ""
            Write-Host "  Commission #$($commission.id):" -ForegroundColor Cyan
            Write-Host "    Referrer User ID: $($commission.referrerUserId)" -ForegroundColor White
            Write-Host "    Referred User ID: $($commission.referredUserId)" -ForegroundColor White
            Write-Host "    Commission Amount: $($commission.commissionAmount)" -ForegroundColor White
            Write-Host "    Commission Status: $($commission.commissionStatus)" -ForegroundColor White
            Write-Host "    Referral Level: $($commission.referralLevel)" -ForegroundColor White
            Write-Host "    Created At: $($commission.createdAt)" -ForegroundColor White
        }
    } else {
        Write-Host "❌ No commission records found for User 155" -ForegroundColor Red
        Write-Host "This suggests the MLM commission system hasn't created commissions for User 155's referrals" -ForegroundColor Yellow
    }
    
} catch {
    Write-Host "Failed to get commission history: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 4: Checking Recent Orders/Payments..." -ForegroundColor Yellow

try {
    # Check recent orders
    $ordersResponse = Invoke-RestMethod -Uri "$baseUrl/api/orders" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    # Filter orders from referred users
    if ($referredUsers) {
        $referredUserIds = $referredUsers | ForEach-Object { $_.userId }
        $relevantOrders = $ordersResponse | Where-Object { $referredUserIds -contains $_.user.userId }
        
        if ($relevantOrders -and $relevantOrders.Count -gt 0) {
            Write-Host "Found $($relevantOrders.Count) order(s) from referred users:" -ForegroundColor Green
            
            foreach ($order in $relevantOrders) {
                Write-Host ""
                Write-Host "  Order #$($order.id):" -ForegroundColor Cyan
                Write-Host "    User: $($order.user.name) (ID: $($order.user.userId))" -ForegroundColor White
                Write-Host "    Amount: $($order.totalAmount)" -ForegroundColor White
                Write-Host "    Status: $($order.status)" -ForegroundColor White
                Write-Host "    Created: $($order.createdAt)" -ForegroundColor White
            }
        } else {
            Write-Host "❌ No orders found from referred users" -ForegroundColor Red
        }
    }
    
} catch {
    Write-Host "Failed to get orders: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Analysis Summary:" -ForegroundColor Yellow
Write-Host "================" -ForegroundColor Yellow

if ($userResponse.referralCount -gt 0 -and $referredUsers -and $referredUsers.Count -gt 0) {
    $paidReferrals = $referredUsers | Where-Object { $_.hasPaidActivation -eq $true }
    
    if ($paidReferrals -and $paidReferrals.Count -gt 0) {
        Write-Host "✅ User 155 HAS referred someone" -ForegroundColor Green
        Write-Host "✅ User 155's referral HAS paid their MLM activation" -ForegroundColor Green
        Write-Host "❌ But User 155 has NO commission records" -ForegroundColor Red
        Write-Host ""
        Write-Host "ISSUE IDENTIFIED: MLM commission system should have created commission records for User 155" -ForegroundColor Yellow
        Write-Host "This explains why User 155 shows 0 instead of the expected commission amount" -ForegroundColor Yellow
    } else {
        Write-Host "✅ User 155 HAS referred someone" -ForegroundColor Green
        Write-Host "❌ But User 155's referral has NOT paid their MLM activation" -ForegroundColor Red
    }
} else {
    Write-Host "❌ User 155 has no referrals" -ForegroundColor Red
}

Write-Host ""
Write-Host "Next Steps:" -ForegroundColor Cyan
Write-Host "1. If User 155's referral has paid, check why MLM commissions weren't created" -ForegroundColor White
Write-Host "2. If MLM commissions should exist, manually create them via admin panel" -ForegroundColor White
Write-Host "3. Verify the MLM commission calculation logic" -ForegroundColor White
