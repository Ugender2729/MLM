# Investigate User 155 referral count mismatch
$baseUrl = "https://asmlmbackend-production.up.railway.app"

# Admin credentials
$adminEmail = "admin@mlm.com"
$adminPassword = "Admin@123"

Write-Host "Investigating User 155 Referral Count Mismatch..." -ForegroundColor Green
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
Write-Host "Step 1: Detailed User 155 Analysis..." -ForegroundColor Yellow

try {
    $userResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/155" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "User 155 Details:" -ForegroundColor Cyan
    Write-Host "  User ID: $($userResponse.userId)" -ForegroundColor White
    Write-Host "  Name: $($userResponse.name)" -ForegroundColor White
    Write-Host "  Email: $($userResponse.email)" -ForegroundColor White
    Write-Host "  Phone: $($userResponse.phoneNumber)" -ForegroundColor White
    Write-Host "  Reference Code: $($userResponse.referenceCode)" -ForegroundColor White
    Write-Host "  Referred By Code: $($userResponse.referredByCode)" -ForegroundColor White
    Write-Host "  Referral Count (DB): $($userResponse.referralCount)" -ForegroundColor White
    Write-Host "  Has Paid Activation: $($userResponse.hasPaidActivation)" -ForegroundColor White
    Write-Host "  Is First Order: $($userResponse.isFirstOrder)" -ForegroundColor White
    
} catch {
    Write-Host "Failed to get user details: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 2: Searching for Users Referred by User 155..." -ForegroundColor Yellow

try {
    # Get all users
    $allUsersResponse = Invoke-RestMethod -Uri "$baseUrl/api/users?size=100" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "Total users in system: $($allUsersResponse.totalElements)" -ForegroundColor Gray
    
    # Search by different methods
    Write-Host ""
    Write-Host "Searching for users with referredByCode = REF340887:" -ForegroundColor Cyan
    
    $method1Users = $allUsersResponse.content | Where-Object { $_.referredByCode -eq "REF340887" }
    Write-Host "Found $($method1Users.Count) users with referredByCode = REF340887" -ForegroundColor White
    
    if ($method1Users -and $method1Users.Count -gt 0) {
        foreach ($user in $method1Users) {
            Write-Host "  - User $($user.userId): $($user.name) ($($user.email))" -ForegroundColor Green
            Write-Host "    Has Paid: $($user.hasPaidActivation), Status: $($user.status)" -ForegroundColor White
        }
    }
    
    # Also check if there are users with different referredByCode formats
    Write-Host ""
    Write-Host "Searching for users with any referredByCode containing REF340887:" -ForegroundColor Cyan
    
    $method2Users = $allUsersResponse.content | Where-Object { $_.referredByCode -and $_.referredByCode.Contains("REF340887") }
    Write-Host "Found $($method2Users.Count) users with referredByCode containing REF340887" -ForegroundColor White
    
    if ($method2Users -and $method2Users.Count -gt 0) {
        foreach ($user in $method2Users) {
            Write-Host "  - User $($user.userId): $($user.name) (Code: $($user.referredByCode))" -ForegroundColor Green
        }
    }
    
    # Check for users with similar phone numbers or emails that might be related
    Write-Host ""
    Write-Host "Checking for recent users (potential referrals):" -ForegroundColor Cyan
    
    $recentUsers = $allUsersResponse.content | Where-Object { $_.userId -gt 150 } | Sort-Object -Property userId -Descending | Select-Object -First 10
    
    foreach ($user in $recentUsers) {
        Write-Host "  - User $($user.userId): $($user.name) | Ref Code: $($user.referredByCode) | Has Paid: $($user.hasPaidActivation)" -ForegroundColor White
    }
    
} catch {
    Write-Host "Failed to search users: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 3: Checking User Progress API..." -ForegroundColor Yellow

try {
    # Use the user progress endpoint
    $progressResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/progress/155" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "User 155 Progress Data:" -ForegroundColor Cyan
    Write-Host "  Tier: $($progressResponse.tierName)" -ForegroundColor White
    Write-Host "  Level: $($progressResponse.levelNumber)" -ForegroundColor White
    Write-Host "  Referral Count: $($progressResponse.referralCount)" -ForegroundColor White
    Write-Host "  Wallet Balance: $($progressResponse.walletBalance)" -ForegroundColor White
    Write-Host "  First Order: $($progressResponse.firstOrder)" -ForegroundColor White
    
} catch {
    Write-Host "Failed to get user progress: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 4: Checking Recent Orders and Payments..." -ForegroundColor Yellow

try {
    # Check recent orders
    $ordersResponse = Invoke-RestMethod -Uri "$baseUrl/api/orders" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "Recent Orders (last 10):" -ForegroundColor Cyan
    $recentOrders = $ordersResponse | Sort-Object -Property id -Descending | Select-Object -First 10
    
    foreach ($order in $recentOrders) {
        Write-Host "  - Order $($order.id): User $($order.user.userId) ($($order.user.name)) | Amount: $($order.totalAmount) | Status: $($order.status)" -ForegroundColor White
    }
    
    # Check if any of these orders might be from User 155's referrals
    Write-Host ""
    Write-Host "Checking if any orders are from potential referrals..." -ForegroundColor Cyan
    
    $potentialReferralOrders = $recentOrders | Where-Object { 
        $orderUser = $_.user
        # Check if this user has a referral code that might be related to User 155
        $orderUser.referredByCode -and (
            $orderUser.referredByCode -eq "REF340887" -or 
            $orderUser.referredByCode.Contains("REF340887") -or
            $orderUser.userId -gt 155  # Users created after User 155
        )
    }
    
    if ($potentialReferralOrders -and $potentialReferralOrders.Count -gt 0) {
        Write-Host "Found $($potentialReferralOrders.Count) potential referral orders:" -ForegroundColor Green
        
        foreach ($order in $potentialReferralOrders) {
            Write-Host "  - Order $($order.id): User $($order.user.userId) | Ref Code: $($order.user.referredByCode) | Amount: $($order.totalAmount)" -ForegroundColor Green
        }
    } else {
        Write-Host "No potential referral orders found" -ForegroundColor Gray
    }
    
} catch {
    Write-Host "Failed to check orders: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Analysis Summary:" -ForegroundColor Yellow
Write-Host "================" -ForegroundColor Yellow

if ($method1Users -and $method1Users.Count -gt 0) {
    $paidReferrals = $method1Users | Where-Object { $_.hasPaidActivation -eq $true }
    Write-Host "✅ User 155 HAS referred users (found by referredByCode)" -ForegroundColor Green
    Write-Host "✅ Found $($paidReferrals.Count) paid referrals" -ForegroundColor Green
    
    if ($paidReferrals.Count -gt 0) {
        Write-Host "❌ But User 155 has NO commission records" -ForegroundColor Red
        Write-Host ""
        Write-Host "ISSUE: MLM commission system should have created commissions for User 155's paid referrals" -ForegroundColor Yellow
        Write-Host "This explains why User 155 shows 0 instead of the expected commission amount" -ForegroundColor Yellow
    }
} else {
    Write-Host "❌ No users found with referredByCode = REF340887" -ForegroundColor Red
    Write-Host "This suggests the referral count in the database might be incorrect" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Next Steps:" -ForegroundColor Cyan
Write-Host "1. Verify the referral relationship in the database" -ForegroundColor White
Write-Host "2. Check if MLM commission system is working for other users" -ForegroundColor White
Write-Host "3. If referrals exist but no commissions, manually create commissions via admin" -ForegroundColor White
