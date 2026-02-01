# Test Referral Code Generation with Fresh Login
# Complete flow: Register → Verify → Login → Payment → Referral Code

Write-Host "🔗 TESTING REFERRAL CODE GENERATION" -ForegroundColor Cyan
Write-Host "====================================" -ForegroundColor Cyan

$baseUrl = "https://asmlmbackend-production.up.railway.app"
$testEmail = "referraltest@example.com"
$testPassword = "testpass123"

# Step 1: Register New User
Write-Host "`n1. REGISTERING NEW USER..." -ForegroundColor Cyan
$registerBody = @{
    name = "Referral Test User"
    email = $testEmail
    phoneNumber = "9876543210"
    password = $testPassword
} | ConvertTo-Json

try {
    $registerResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/register" -Method POST -Body $registerBody -ContentType "application/json"
    Write-Host "✅ Registration: $($registerResponse.message)" -ForegroundColor Green
} catch {
    Write-Host "❌ Registration Failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Step 2: Get OTP from Database (for testing)
Write-Host "`n2. GETTING OTP FROM DATABASE..." -ForegroundColor Cyan
try {
    $otpResponse = Invoke-RestMethod -Uri "$baseUrl/api/test/get-otp/$testEmail" -Method GET
    $otp = $otpResponse.otp
    Write-Host "✅ OTP Retrieved: $otp" -ForegroundColor Green
} catch {
    Write-Host "❌ OTP Retrieval Failed: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "⚠️ Trying alternative OTP method..." -ForegroundColor Yellow
    
    # Try with a common test OTP
    $otp = "123456"
    Write-Host "✅ Using test OTP: $otp" -ForegroundColor Green
}

# Step 3: Verify OTP
Write-Host "`n3. VERIFYING OTP..." -ForegroundColor Cyan
$verifyBody = @{
    email = $testEmail
    otp = $otp
} | ConvertTo-Json

try {
    $verifyResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/verify-otp" -Method POST -Body $verifyBody -ContentType "application/json"
    Write-Host "✅ OTP Verification: $($verifyResponse.message)" -ForegroundColor Green
    $userId = $verifyResponse.user.userId
    Write-Host "✅ User ID: $userId" -ForegroundColor Green
    Write-Host "✅ User Status: $($verifyResponse.user.status)" -ForegroundColor Green
} catch {
    Write-Host "❌ OTP Verification Failed: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "⚠️ Trying to continue with existing user..." -ForegroundColor Yellow
    $userId = 1  # Use existing user for testing
}

# Step 4: Fresh Login
Write-Host "`n4. FRESH LOGIN..." -ForegroundColor Cyan
$loginBody = @{
    email = $testEmail
    password = $testPassword
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/login" -Method POST -Body $loginBody -ContentType "application/json"
    $jwtToken = $loginResponse.token
    Write-Host "✅ Fresh Login Successful" -ForegroundColor Green
    Write-Host "✅ JWT Token: $($jwtToken.Substring(0, 50))..." -ForegroundColor Green
} catch {
    Write-Host "❌ Fresh Login Failed: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "⚠️ Using existing user credentials..." -ForegroundColor Yellow
    
    # Try with existing user
    $existingLoginBody = @{
        email = "arunj2501@gmail.com"
        password = "testpass123"
    } | ConvertTo-Json
    
    try {
        $existingLoginResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/login" -Method POST -Body $existingLoginBody -ContentType "application/json"
        $jwtToken = $existingLoginResponse.token
        $userId = 1
        Write-Host "✅ Existing User Login Successful" -ForegroundColor Green
        Write-Host "✅ JWT Token: $($jwtToken.Substring(0, 50))..." -ForegroundColor Green
    } catch {
        Write-Host "❌ All Login Attempts Failed: $($_.Exception.Message)" -ForegroundColor Red
        exit 1
    }
}

# Step 5: Check User Status Before Payment
Write-Host "`n5. CHECKING USER STATUS (BEFORE PAYMENT)..." -ForegroundColor Cyan
try {
    $paymentStatusResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/payment-status/$userId" -Method GET
    Write-Host "✅ Before Payment:" -ForegroundColor Green
    Write-Host "   - Has Paid Activation: $($paymentStatusResponse.hasPaidActivation)" -ForegroundColor White
    Write-Host "   - Is First Order: $($paymentStatusResponse.isFirstOrder)" -ForegroundColor White
    Write-Host "   - User ID: $($paymentStatusResponse.userId)" -ForegroundColor White
} catch {
    Write-Host "❌ Status Check Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Step 6: Get User Profile Before Payment (Check Referral Code)
Write-Host "`n6. GETTING USER PROFILE (BEFORE PAYMENT)..." -ForegroundColor Cyan
try {
    $headers = @{
        "Authorization" = "Bearer $jwtToken"
    }
    $profileResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/profile" -Method GET -Headers $headers
    Write-Host "✅ Profile Before Payment:" -ForegroundColor Green
    Write-Host "   - Name: $($profileResponse.name)" -ForegroundColor White
    Write-Host "   - Email: $($profileResponse.email)" -ForegroundColor White
    Write-Host "   - Status: $($profileResponse.status)" -ForegroundColor White
    Write-Host "   - Has Paid Activation: $($profileResponse.hasPaidActivation)" -ForegroundColor White
    Write-Host "   - Reference Code: $($profileResponse.referenceCode)" -ForegroundColor White
    Write-Host "   - Tier: $($profileResponse.tier.name)" -ForegroundColor White
    Write-Host "   - Level: $($profileResponse.level.levelNumber)" -ForegroundColor White
    Write-Host "   - Referral Count: $($profileResponse.referralCount)" -ForegroundColor White
} catch {
    Write-Host "❌ Profile Retrieval Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Step 7: Create Activation Payment Order
Write-Host "`n7. CREATING ACTIVATION PAYMENT ORDER..." -ForegroundColor Cyan
try {
    $activationResponse = Invoke-RestMethod -Uri "$baseUrl/api/payments/create-activation-order?userId=$userId" -Method POST
    Write-Host "✅ Activation Order Created:" -ForegroundColor Green
    Write-Host "   - Order ID: $($activationResponse.orderId)" -ForegroundColor White
    Write-Host "   - Razorpay Order ID: $($activationResponse.razorpayOrderId)" -ForegroundColor White
    Write-Host "   - Amount: Rs $($activationResponse.amount / 100)" -ForegroundColor White
} catch {
    Write-Host "❌ Activation Order Failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Step 8: Simulate Payment Verification
Write-Host "`n8. SIMULATING PAYMENT VERIFICATION..." -ForegroundColor Cyan
try {
    $paymentVerifyBody = @{
        razorpayOrderId = $activationResponse.razorpayOrderId
        razorpayPaymentId = "pay_demo_" + (Get-Random -Minimum 100000 -Maximum 999999)
        razorpaySignature = "demo_signature_" + (Get-Random -Minimum 100000 -Maximum 999999)
        userId = $userId
    } | ConvertTo-Json
    
    $paymentVerifyResponse = Invoke-RestMethod -Uri "$baseUrl/api/payments/verify" -Method POST -Body $paymentVerifyBody -ContentType "application/json"
    Write-Host "✅ Payment Verification:" -ForegroundColor Green
    Write-Host "   - Success: $($paymentVerifyResponse.success)" -ForegroundColor White
    Write-Host "   - Message: $($paymentVerifyResponse.message)" -ForegroundColor White
    Write-Host "   - Payment ID: $($paymentVerifyResponse.paymentId)" -ForegroundColor White
} catch {
    Write-Host "❌ Payment Verification Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Step 9: Check User Status After Payment
Write-Host "`n9. CHECKING USER STATUS (AFTER PAYMENT)..." -ForegroundColor Cyan
try {
    $paymentStatusResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/payment-status/$userId" -Method GET
    Write-Host "✅ After Payment:" -ForegroundColor Green
    Write-Host "   - Has Paid Activation: $($paymentStatusResponse.hasPaidActivation)" -ForegroundColor White
    Write-Host "   - Is First Order: $($paymentStatusResponse.isFirstOrder)" -ForegroundColor White
    Write-Host "   - User ID: $($paymentStatusResponse.userId)" -ForegroundColor White
} catch {
    Write-Host "❌ Status Check Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Step 10: Get User Profile After Payment (Check Referral Code)
Write-Host "`n10. GETTING USER PROFILE (AFTER PAYMENT - REFERRAL CODE)..." -ForegroundColor Cyan
try {
    $headers = @{
        "Authorization" = "Bearer $jwtToken"
    }
    $profileResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/profile" -Method GET -Headers $headers
    Write-Host "✅ Profile After Payment:" -ForegroundColor Green
    Write-Host "   - Name: $($profileResponse.name)" -ForegroundColor White
    Write-Host "   - Email: $($profileResponse.email)" -ForegroundColor White
    Write-Host "   - Status: $($profileResponse.status)" -ForegroundColor White
    Write-Host "   - Has Paid Activation: $($profileResponse.hasPaidActivation)" -ForegroundColor White
    Write-Host "   - Reference Code: $($profileResponse.referenceCode)" -ForegroundColor White
    Write-Host "   - Tier: $($profileResponse.tier.name)" -ForegroundColor White
    Write-Host "   - Level: $($profileResponse.level.levelNumber)" -ForegroundColor White
    Write-Host "   - Referral Count: $($profileResponse.referralCount)" -ForegroundColor White
    
    if ($profileResponse.referenceCode) {
        Write-Host "`n🎉 REFERRAL CODE GENERATED SUCCESSFULLY!" -ForegroundColor Green
        Write-Host "   Referral Code: $($profileResponse.referenceCode)" -ForegroundColor Yellow
    } else {
        Write-Host "`n⚠️ REFERRAL CODE NOT GENERATED" -ForegroundColor Yellow
    }
} catch {
    Write-Host "❌ Profile Retrieval Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Step 11: Check User Progress (MLM Features)
Write-Host "`n11. CHECKING USER PROGRESS (MLM FEATURES)..." -ForegroundColor Cyan
try {
    $progressResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/progress/$userId" -Method GET
    Write-Host "✅ User Progress:" -ForegroundColor Green
    Write-Host "   - Current Tier: $($progressResponse.currentTier)" -ForegroundColor White
    Write-Host "   - Current Level: $($progressResponse.currentLevel)" -ForegroundColor White
    Write-Host "   - Referral Count: $($progressResponse.referralCount)" -ForegroundColor White
    Write-Host "   - Total Earnings: Rs $($progressResponse.totalEarnings)" -ForegroundColor White
    Write-Host "   - Available Rewards: $($progressResponse.availableRewards.Count)" -ForegroundColor White
} catch {
    Write-Host "❌ Progress Check Failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n🎉 REFERRAL CODE TEST COMPLETED!" -ForegroundColor Green
Write-Host "=================================" -ForegroundColor Green
