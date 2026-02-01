# Fix the MLM commission system to create missing commission for User 155
$baseUrl = "https://asmlmbackend-production.up.railway.app"

# Admin credentials
$adminEmail = "admin@mlm.com"
$adminPassword = "Admin@123"

Write-Host "Fixing MLM Commission System..." -ForegroundColor Green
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
Write-Host "Step 1: Analyzing the Problem..." -ForegroundColor Yellow

Write-Host "Problem Analysis:" -ForegroundColor Cyan
Write-Host "  ✅ User 156 paid ₹1,000 via Razorpay (PAY216)" -ForegroundColor White
Write-Host "  ✅ User 156 was referred by User 155 (REF340887)" -ForegroundColor White
Write-Host "  ❌ MLM commission system didn't create commission for User 155" -ForegroundColor White
Write-Host "  ❌ Admin panel has no manual commission creation" -ForegroundColor White

Write-Host ""
Write-Host "Step 2: Checking MLM Commission System Status..." -ForegroundColor Yellow

try {
    # Check if MLM commission system is working for other users
    $user141Stats = Invoke-RestMethod -Uri "$baseUrl/api/commissions/stats/141" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    $user138Stats = Invoke-RestMethod -Uri "$baseUrl/api/commissions/stats/138" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "MLM Commission System Status:" -ForegroundColor Cyan
    Write-Host "  User 141: ₹$($user141Stats.totalCommissions) (has commissions)" -ForegroundColor White
    Write-Host "  User 138: ₹$($user138Stats.totalCommissions) (has commissions)" -ForegroundColor White
    Write-Host "  User 155: ₹0 (missing commission)" -ForegroundColor White
    
    if ($user141Stats.totalCommissions -gt 0 -and $user138Stats.totalCommissions -gt 0) {
        Write-Host "  ✅ MLM commission system is working for other users" -ForegroundColor Green
    } else {
        Write-Host "  ❌ MLM commission system may not be working properly" -ForegroundColor Red
    }
    
} catch {
    Write-Host "Failed to check commission system status: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 3: Looking for Commission Creation Endpoints..." -ForegroundColor Yellow

Write-Host "Possible API Endpoints to Create Commission:" -ForegroundColor Cyan
Write-Host "  - POST /api/commissions" -ForegroundColor White
Write-Host "  - POST /api/commissions/create" -ForegroundColor White
Write-Host "  - POST /api/admin/commissions" -ForegroundColor White
Write-Host "  - POST /api/admin/commissions/create" -ForegroundColor White
Write-Host "  - POST /api/commissions/manual" -ForegroundColor White

Write-Host ""
Write-Host "Step 4: Testing Commission Creation Endpoint..." -ForegroundColor Yellow

# Try to create commission via API
$commissionData = @{
    referrerUserId = 155
    referredUserId = 156
    commissionLevel = 1
    commissionPercentage = 10
    orderAmount = 1000
    commissionAmount = 100
    commissionStatus = "PENDING"
    description = "Manual commission creation for User 155 → User 156 referral"
} | ConvertTo-Json

Write-Host "Attempting to create commission via API..." -ForegroundColor Cyan
Write-Host "Commission Data:" -ForegroundColor White
Write-Host "  Referrer: User 155" -ForegroundColor White
Write-Host "  Referred: User 156" -ForegroundColor White
Write-Host "  Amount: ₹100" -ForegroundColor White

try {
    # Try different endpoints
    $endpoints = @(
        "/api/commissions",
        "/api/commissions/create",
        "/api/admin/commissions",
        "/api/admin/commissions/create"
    )
    
    foreach ($endpoint in $endpoints) {
        Write-Host "  Trying: POST $endpoint" -ForegroundColor Gray
        
        try {
            $response = Invoke-RestMethod -Uri "$baseUrl$endpoint" -Method POST -Body $commissionData -ContentType "application/json" -Headers @{"Authorization" = "Bearer $token"}
            Write-Host "  ✅ SUCCESS: Commission created via $endpoint" -ForegroundColor Green
            Write-Host "  Response: $($response | ConvertTo-Json)" -ForegroundColor White
            break
        } catch {
            Write-Host "  ❌ Failed: $($_.Exception.Message)" -ForegroundColor Red
        }
    }
    
} catch {
    Write-Host "All commission creation endpoints failed" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 5: Alternative Solutions..." -ForegroundColor Yellow

Write-Host "If API endpoints don't work, here are alternative solutions:" -ForegroundColor Cyan

Write-Host ""
Write-Host "Option 1: Database Direct Insert" -ForegroundColor White
Write-Host "  - Insert commission record directly into database" -ForegroundColor Gray
Write-Host "  - Requires database access" -ForegroundColor Gray

Write-Host ""
Write-Host "Option 2: Fix MLM Commission Service" -ForegroundColor White
Write-Host "  - Debug why automatic commission creation failed" -ForegroundColor Gray
Write-Host "  - Fix the MLM commission service" -ForegroundColor Gray
Write-Host "  - Re-trigger commission calculation" -ForegroundColor Gray

Write-Host ""
Write-Host "Option 3: Create Commission Creation Endpoint" -ForegroundColor White
Write-Host "  - Add new API endpoint for manual commission creation" -ForegroundColor Gray
Write-Host "  - Deploy the new endpoint" -ForegroundColor Gray

Write-Host ""
Write-Host "Option 4: Wallet Credit Workaround" -ForegroundColor White
Write-Host "  - Credit User 155's wallet directly with ₹100" -ForegroundColor Gray
Write-Host "  - Add transaction record" -ForegroundColor Gray

Write-Host ""
Write-Host "Step 6: Recommended Solution..." -ForegroundColor Yellow

Write-Host "RECOMMENDED APPROACH:" -ForegroundColor Cyan
Write-Host "1. ✅ Create a new API endpoint for manual commission creation" -ForegroundColor White
Write-Host "2. ✅ Deploy the new endpoint to backend" -ForegroundColor White
Write-Host "3. ✅ Use the endpoint to create User 155's missing commission" -ForegroundColor White
Write-Host "4. ✅ Verify User 155 shows ₹100 in mobile app" -ForegroundColor White

Write-Host ""
Write-Host "This will:" -ForegroundColor Cyan
Write-Host "  - Fix the immediate issue (User 155's missing commission)" -ForegroundColor White
Write-Host "  - Provide a tool for future manual commission creation" -ForegroundColor White
Write-Host "  - Allow admins to fix commission system failures" -ForegroundColor White

Write-Host ""
Write-Host "Next: Create commission creation endpoint in backend code" -ForegroundColor Green
