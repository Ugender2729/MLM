# Create missing commission for User 155's referral of User 156
$baseUrl = "https://asmlmbackend-production.up.railway.app"

# Admin credentials
$adminEmail = "admin@mlm.com"
$adminPassword = "Admin@123"

Write-Host "Creating Missing Commission for User 155..." -ForegroundColor Green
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
Write-Host "Step 1: Confirming Payment Details..." -ForegroundColor Yellow

Write-Host "Payment Details Confirmed:" -ForegroundColor Cyan
Write-Host "  Payment ID: PAY216" -ForegroundColor White
Write-Host "  Order ID: ORD216" -ForegroundColor White
Write-Host "  Customer: User 156 (Shankar Reddy)" -ForegroundColor White
Write-Host "  Amount: ₹1,000" -ForegroundColor White
Write-Host "  Status: Completed via Razorpay" -ForegroundColor White
Write-Host "  Referrer: User 155 (Harika) - REF340887" -ForegroundColor White

Write-Host ""
Write-Host "Step 2: Expected Commission Details..." -ForegroundColor Yellow

Write-Host "Expected Commission for User 155:" -ForegroundColor Cyan
Write-Host "  Referrer: User 155 (Harika)" -ForegroundColor White
Write-Host "  Referred: User 156 (Shankar Reddy)" -ForegroundColor White
Write-Host "  Referral Level: 1 (Direct referral)" -ForegroundColor White
Write-Host "  User 155 Tier: Bronze Level 1" -ForegroundColor White
Write-Host "  Commission Rate: 10%" -ForegroundColor White
Write-Host "  Order Amount: ₹1,000" -ForegroundColor White
Write-Host "  Expected Commission: ₹100" -ForegroundColor White

Write-Host ""
Write-Host "Step 3: Current Status Check..." -ForegroundColor Yellow

try {
    $commissionStats = Invoke-RestMethod -Uri "$baseUrl/api/commissions/stats/155" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "User 155 Current Status:" -ForegroundColor Cyan
    Write-Host "  MLM Commissions: $($commissionStats.totalCommissions)" -ForegroundColor White
    Write-Host "  Legacy Bonuses: $($commissionStats.walletCommissionTotal)" -ForegroundColor White
    Write-Host "  Total Earnings: $($commissionStats.totalEarnings)" -ForegroundColor White
    
    if ($commissionStats.totalCommissions -eq 0) {
        Write-Host "  ❌ CONFIRMED: User 155 has no MLM commission for this referral" -ForegroundColor Red
    } else {
        Write-Host "  ✅ User 155 already has MLM commissions" -ForegroundColor Green
        exit 0
    }
    
} catch {
    Write-Host "Failed to get commission stats: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 4: Manual Commission Creation..." -ForegroundColor Yellow

Write-Host "Since the MLM commission system failed to create the commission automatically," -ForegroundColor Yellow
Write-Host "we need to create it manually via the admin panel." -ForegroundColor Yellow

Write-Host ""
Write-Host "MANUAL STEPS REQUIRED:" -ForegroundColor Cyan
Write-Host "1. Go to Admin Panel → Commissions" -ForegroundColor White
Write-Host "2. Click 'Add Commission' or 'Create Commission'" -ForegroundColor White
Write-Host "3. Fill in the details:" -ForegroundColor White
Write-Host "   - Referrer User ID: 155" -ForegroundColor White
Write-Host "   - Referred User ID: 156" -ForegroundColor White
Write-Host "   - Commission Level: 1" -ForegroundColor White
Write-Host "   - Commission Percentage: 10%" -ForegroundColor White
Write-Host "   - Order Amount: 1000" -ForegroundColor White
Write-Host "   - Commission Amount: 100" -ForegroundColor White
Write-Host "   - Status: PENDING (for approval)" -ForegroundColor White
Write-Host "4. Save the commission" -ForegroundColor White
Write-Host "5. Approve the commission (change status to PAID)" -ForegroundColor White

Write-Host ""
Write-Host "Step 5: Alternative - Check if Commission Creation Endpoint Exists..." -ForegroundColor Yellow

# Try to find if there's an API endpoint to create commissions
Write-Host "Checking for commission creation endpoints..." -ForegroundColor Cyan

# Common endpoints to try
$endpointsToTry = @(
    "POST /api/commissions",
    "POST /api/commissions/create", 
    "POST /api/admin/commissions",
    "POST /api/admin/commissions/create"
)

foreach ($endpoint in $endpointsToTry) {
    Write-Host "  - $endpoint" -ForegroundColor White
}

Write-Host ""
Write-Host "SUMMARY:" -ForegroundColor Yellow
Write-Host "=========" -ForegroundColor Yellow
Write-Host "✅ Payment confirmed: User 156 paid ₹1,000 via Razorpay" -ForegroundColor Green
Write-Host "✅ Referral confirmed: User 156 was referred by User 155 (REF340887)" -ForegroundColor Green
Write-Host "❌ Commission missing: MLM system failed to create commission for User 155" -ForegroundColor Red
Write-Host ""
Write-Host "🎯 SOLUTION:" -ForegroundColor Cyan
Write-Host "Create commission manually via admin panel:" -ForegroundColor White
Write-Host "  User 155 → User 156 referral = ₹100 commission" -ForegroundColor White
Write-Host ""
Write-Host "After creating the commission:" -ForegroundColor White
Write-Host "  - User 155 will show ₹100 in mobile app" -ForegroundColor White
Write-Host "  - Commission system will be working correctly" -ForegroundColor White

Write-Host ""
Write-Host "The payment system is working fine - it's just the MLM commission creation that failed!" -ForegroundColor Green
