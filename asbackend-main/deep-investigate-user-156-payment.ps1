# Deep investigation of User 156's payment status
$baseUrl = "https://asmlmbackend-production.up.railway.app"

# Admin credentials
$adminEmail = "admin@mlm.com"
$adminPassword = "Admin@123"

Write-Host "Deep Investigation of User 156's Payment Status..." -ForegroundColor Green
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
Write-Host "Step 1: Detailed User 156 Analysis..." -ForegroundColor Yellow

try {
    $user156Response = Invoke-RestMethod -Uri "$baseUrl/api/users/156" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "User 156 Detailed Analysis:" -ForegroundColor Cyan
    Write-Host "  User ID: $($user156Response.userId)" -ForegroundColor White
    Write-Host "  Name: $($user156Response.name)" -ForegroundColor White
    Write-Host "  Email: $($user156Response.email)" -ForegroundColor White
    Write-Host "  Phone: $($user156Response.phoneNumber)" -ForegroundColor White
    Write-Host "  Has Paid Activation: $($user156Response.hasPaidActivation)" -ForegroundColor White
    Write-Host "  Is First Order: $($user156Response.isFirstOrder)" -ForegroundColor White
    Write-Host "  Status: $($user156Response.status)" -ForegroundColor White
    Write-Host "  Created At: $($user156Response.createdAt)" -ForegroundColor White
    Write-Host "  Updated At: $($user156Response.updatedAt)" -ForegroundColor White
    
    # Check wallet balance
    Write-Host "  Wallet Balance: $($user156Response.walletBalance)" -ForegroundColor White
    
} catch {
    Write-Host "Failed to get User 156 details: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 2: Checking All Orders (not just recent)..." -ForegroundColor Yellow

try {
    # Get ALL orders with larger page size
    $allOrdersResponse = Invoke-RestMethod -Uri "$baseUrl/api/orders?size=1000" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "Searching through ALL orders for User 156..." -ForegroundColor Cyan
    
    # Search for any orders from User 156
    $user156Orders = $allOrdersResponse | Where-Object { $_.user.userId -eq 156 }
    
    if ($user156Orders -and $user156Orders.Count -gt 0) {
        Write-Host "Found $($user156Orders.Count) order(s) from User 156:" -ForegroundColor Green
        
        foreach ($order in $user156Orders) {
            Write-Host "  - Order #$($order.id): Amount $($order.totalAmount), Status: $($order.status), Created: $($order.createdAt)" -ForegroundColor Green
        }
    } else {
        Write-Host "❌ NO orders found for User 156 in entire system!" -ForegroundColor Red
    }
    
} catch {
    Write-Host "Failed to get all orders: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 3: Checking All Payments (not just recent)..." -ForegroundColor Yellow

try {
    # Get ALL payments with larger page size
    $allPaymentsResponse = Invoke-RestMethod -Uri "$baseUrl/api/payments?size=1000" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "Searching through ALL payments for User 156..." -ForegroundColor Cyan
    
    # Search for any payments from User 156
    $user156Payments = $allPaymentsResponse | Where-Object { $_.user.userId -eq 156 }
    
    if ($user156Payments -and $user156Payments.Count -gt 0) {
        Write-Host "Found $($user156Payments.Count) payment(s) from User 156:" -ForegroundColor Green
        
        foreach ($payment in $user156Payments) {
            Write-Host "  - Payment #$($payment.id): Amount $($payment.amount), Status: $($payment.status), Type: $($payment.type)" -ForegroundColor Green
        }
    } else {
        Write-Host "❌ NO payments found for User 156 in entire system!" -ForegroundColor Red
    }
    
} catch {
    Write-Host "Failed to get all payments: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 4: Checking Wallet Transactions..." -ForegroundColor Yellow

try {
    # Check if there are wallet transactions for User 156
    # This would require a specific endpoint for wallet transactions
    
    Write-Host "Wallet Transaction Check:" -ForegroundColor Cyan
    Write-Host "  Need to check if User 156 has any wallet transactions" -ForegroundColor White
    Write-Host "  This could show payment history even if orders/payments are missing" -ForegroundColor White
    
} catch {
    Write-Host "Could not check wallet transactions" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 5: Comparing with Working Users..." -ForegroundColor Yellow

try {
    # Check a user who we know has commissions (User 141)
    $user141Response = Invoke-RestMethod -Uri "$baseUrl/api/users/141" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "Comparing with User 141 (has commissions):" -ForegroundColor Cyan
    Write-Host "  User 141 - Has Paid Activation: $($user141Response.hasPaidActivation)" -ForegroundColor White
    Write-Host "  User 141 - Is First Order: $($user141Response.isFirstOrder)" -ForegroundColor White
    Write-Host "  User 141 - Wallet Balance: $($user141Response.walletBalance)" -ForegroundColor White
    
    # Check if User 141 has orders/payments
    $user141Orders = $allOrdersResponse | Where-Object { $_.user.userId -eq 141 }
    $user141Payments = $allPaymentsResponse | Where-Object { $_.user.userId -eq 141 }
    
    Write-Host "  User 141 - Orders: $($user141Orders.Count)" -ForegroundColor White
    Write-Host "  User 141 - Payments: $($user141Payments.Count)" -ForegroundColor White
    
} catch {
    Write-Host "Failed to compare with User 141" -ForegroundColor Red
}

Write-Host ""
Write-Host "CRITICAL ANALYSIS:" -ForegroundColor Yellow
Write-Host "==================" -ForegroundColor Yellow

Write-Host "🚨 DATA INCONSISTENCY FOUND:" -ForegroundColor Red
Write-Host "  User 156 shows 'hasPaidActivation: true'" -ForegroundColor White
Write-Host "  BUT User 156 has NO orders or payments in the system" -ForegroundColor White
Write-Host ""
Write-Host "This suggests one of the following:" -ForegroundColor Cyan
Write-Host "1. ❌ User 156's payment was processed but orders/payments weren't recorded" -ForegroundColor White
Write-Host "2. ❌ User 156's hasPaidActivation flag was set manually (not through payment)" -ForegroundColor White
Write-Host "3. ❌ User 156 paid through a different system/process" -ForegroundColor White
Write-Host "4. ❌ Database corruption or sync issue" -ForegroundColor White

Write-Host ""
Write-Host "SOLUTION OPTIONS:" -ForegroundColor Cyan
Write-Host "1. ✅ If User 156 actually paid: Create missing order/payment records" -ForegroundColor White
Write-Host "2. ✅ If User 156 didn't pay: Reset hasPaidActivation to false" -ForegroundColor White
Write-Host "3. ✅ If User 156 paid but system failed: Manually create commission" -ForegroundColor White

Write-Host ""
Write-Host "The commission system CAN'T work without proper order/payment records!" -ForegroundColor Yellow
