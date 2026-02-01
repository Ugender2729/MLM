# Investigate why MLM commission system didn't create commission for User 155
$baseUrl = "https://asmlmbackend-production.up.railway.app"

# Admin credentials
$adminEmail = "admin@mlm.com"
$adminPassword = "Admin@123"

Write-Host "Investigating MLM Commission System Bug..." -ForegroundColor Green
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
Write-Host "Step 1: Checking Recent Orders and Payments..." -ForegroundColor Yellow

try {
    # Get recent orders
    $ordersResponse = Invoke-RestMethod -Uri "$baseUrl/api/orders" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "Recent Orders:" -ForegroundColor Cyan
    
    # Filter orders from User 156
    $user156Orders = $ordersResponse | Where-Object { $_.user.userId -eq 156 }
    
    if ($user156Orders -and $user156Orders.Count -gt 0) {
        Write-Host "Found $($user156Orders.Count) order(s) from User 156:" -ForegroundColor Green
        
        foreach ($order in $user156Orders) {
            Write-Host ""
            Write-Host "  Order #$($order.id):" -ForegroundColor Cyan
            Write-Host "    User: $($order.user.name) (ID: $($order.user.userId))" -ForegroundColor White
            Write-Host "    Amount: $($order.totalAmount)" -ForegroundColor White
            Write-Host "    Status: $($order.status)" -ForegroundColor White
            Write-Host "    Created: $($order.createdAt)" -ForegroundColor White
            
            # Check if this order should have triggered commission for User 155
            if ($order.status -eq "COMPLETED" -or $order.status -eq "PAID") {
                Write-Host "    ✅ This order should have triggered commission for User 155!" -ForegroundColor Green
            } else {
                Write-Host "    ❌ Order not completed - no commission should be created" -ForegroundColor Red
            }
        }
    } else {
        Write-Host "❌ No orders found from User 156" -ForegroundColor Red
    }
    
} catch {
    Write-Host "Failed to get orders: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 2: Checking Recent Payments..." -ForegroundColor Yellow

try {
    # Get recent payments
    $paymentsResponse = Invoke-RestMethod -Uri "$baseUrl/api/payments" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "Recent Payments:" -ForegroundColor Cyan
    
    # Filter payments from User 156
    $user156Payments = $paymentsResponse | Where-Object { $_.user.userId -eq 156 }
    
    if ($user156Payments -and $user156Payments.Count -gt 0) {
        Write-Host "Found $($user156Payments.Count) payment(s) from User 156:" -ForegroundColor Green
        
        foreach ($payment in $user156Payments) {
            Write-Host ""
            Write-Host "  Payment #$($payment.id):" -ForegroundColor Cyan
            Write-Host "    User: $($payment.user.name) (ID: $($payment.user.userId))" -ForegroundColor White
            Write-Host "    Amount: $($payment.amount)" -ForegroundColor White
            Write-Host "    Status: $($payment.status)" -ForegroundColor White
            Write-Host "    Type: $($payment.type)" -ForegroundColor White
            Write-Host "    Created: $($payment.createdAt)" -ForegroundColor White
            
            # Check if this payment should have triggered commission
            if ($payment.status -eq "SUCCESS" -and $payment.type -eq "ORDER_PAYMENT") {
                Write-Host "    ✅ This payment should have triggered MLM commission calculation!" -ForegroundColor Green
            } else {
                Write-Host "    ❌ Payment not successful or wrong type" -ForegroundColor Red
            }
        }
    } else {
        Write-Host "❌ No payments found from User 156" -ForegroundColor Red
    }
    
} catch {
    Write-Host "Failed to get payments: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 3: Checking MLM Commission System Status..." -ForegroundColor Yellow

try {
    # Check if MLM commission service is working by testing with a user who has commissions
    $user141Stats = Invoke-RestMethod -Uri "$baseUrl/api/commissions/stats/141" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "MLM Commission System Status:" -ForegroundColor Cyan
    Write-Host "  User 141 (has commissions): $($user141Stats.totalCommissions)" -ForegroundColor White
    Write-Host "  User 155 (should have commission): $($user141Stats.totalCommissions)" -ForegroundColor White
    
    if ($user141Stats.totalCommissions -gt 0) {
        Write-Host "  ✅ MLM commission system is working for other users" -ForegroundColor Green
    } else {
        Write-Host "  ❌ MLM commission system may not be working" -ForegroundColor Red
    }
    
} catch {
    Write-Host "Failed to check MLM commission status: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 4: Checking User 155's Tier/Level Configuration..." -ForegroundColor Yellow

try {
    $userProgress = Invoke-RestMethod -Uri "$baseUrl/api/users/progress/155" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "User 155 Configuration:" -ForegroundColor Cyan
    Write-Host "  Tier: $($userProgress.tierName)" -ForegroundColor White
    Write-Host "  Level: $($userProgress.levelNumber)" -ForegroundColor White
    Write-Host "  Referral Count: $($userProgress.referralCount)" -ForegroundColor White
    
    # Check if tier/level is properly set
    if ($userProgress.tierName -eq "BRONZE" -and $userProgress.levelNumber -eq 1) {
        Write-Host "  ✅ User 155 has proper tier/level configuration" -ForegroundColor Green
    } else {
        Write-Host "  ❌ User 155 tier/level configuration may be incorrect" -ForegroundColor Red
    }
    
} catch {
    Write-Host "Failed to get user progress: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 5: Checking Commission Configuration..." -ForegroundColor Yellow

try {
    # Check if there are commission configuration records for Bronze Level 1
    # This would require a specific endpoint, but we can check if the system is working
    
    Write-Host "Commission Configuration Check:" -ForegroundColor Cyan
    Write-Host "  Expected: Bronze Level 1 should have 10% commission rate" -ForegroundColor White
    Write-Host "  Need to verify commission configuration exists in database" -ForegroundColor White
    
} catch {
    Write-Host "Could not check commission configuration" -ForegroundColor Red
}

Write-Host ""
Write-Host "Analysis Summary:" -ForegroundColor Yellow
Write-Host "================" -ForegroundColor Yellow

Write-Host "Possible reasons why commission wasn't created automatically:" -ForegroundColor Cyan
Write-Host "1. ❌ User 156's order/payment wasn't processed correctly" -ForegroundColor White
Write-Host "2. ❌ MLM commission service failed during payment processing" -ForegroundColor White
Write-Host "3. ❌ Commission configuration missing for Bronze Level 1" -ForegroundColor White
Write-Host "4. ❌ User 155's tier/level not properly initialized" -ForegroundColor White
Write-Host "5. ❌ Commission calculation service had an error" -ForegroundColor White

Write-Host ""
Write-Host "Next Steps:" -ForegroundColor Cyan
Write-Host "1. Check if User 156 actually made a successful payment" -ForegroundColor White
Write-Host "2. Verify MLM commission service is working for other users" -ForegroundColor White
Write-Host "3. Check commission configuration in database" -ForegroundColor White
Write-Host "4. If system is working, manually trigger commission creation" -ForegroundColor White
Write-Host "5. If system is broken, fix the MLM commission service" -ForegroundColor White

Write-Host ""
Write-Host "The commission SHOULD have been created automatically when User 156 paid!" -ForegroundColor Yellow
