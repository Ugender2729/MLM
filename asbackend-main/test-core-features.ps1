# Core MLM Features Test Script
# Tests: Products → First Order → Payment → Referral Code

Write-Host "🚀 TESTING CORE MLM FEATURES" -ForegroundColor Cyan
Write-Host "=============================" -ForegroundColor Cyan

$baseUrl = "https://asmlmbackend-production.up.railway.app"
$testEmail = "coretest@example.com"
$testPassword = "testpass123"

# Step 1: Register User
Write-Host "`n1. REGISTERING USER..." -ForegroundColor Cyan
$registerBody = @{
    name = "Core Test User"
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

# Step 2: Get OTP and Verify
Write-Host "`n2. VERIFYING OTP..." -ForegroundColor Cyan
try {
    $otpResponse = Invoke-RestMethod -Uri "$baseUrl/api/test/get-otp/$testEmail" -Method GET
    $otp = $otpResponse.otp
    
    $verifyBody = @{
        email = $testEmail
        otp = $otp
    } | ConvertTo-Json
    
    $verifyResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/verify-otp" -Method POST -Body $verifyBody -ContentType "application/json"
    Write-Host "✅ OTP Verified: $($verifyResponse.message)" -ForegroundColor Green
    $userId = $verifyResponse.user.userId
    Write-Host "✅ User ID: $userId" -ForegroundColor Green
} catch {
    Write-Host "❌ OTP Verification Failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Step 3: Login and Get JWT Token
Write-Host "`n3. LOGGING IN..." -ForegroundColor Cyan
$loginBody = @{
    email = $testEmail
    password = $testPassword
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/login" -Method POST -Body $loginBody -ContentType "application/json"
    $jwtToken = $loginResponse.token
    Write-Host "✅ Login Successful" -ForegroundColor Green
} catch {
    Write-Host "❌ Login Failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Step 4: Browse Products
Write-Host "`n4. BROWSING PRODUCTS..." -ForegroundColor Cyan
try {
    $productsResponse = Invoke-RestMethod -Uri "$baseUrl/api/products" -Method GET
    Write-Host "✅ Products Found: $($productsResponse.Count) products" -ForegroundColor Green
    
    foreach ($product in $productsResponse) {
        Write-Host "   - $($product.productName): Rs $($product.price)" -ForegroundColor White
    }
    
    $initialProductsResponse = Invoke-RestMethod -Uri "$baseUrl/api/orders/initial-products" -Method GET
    Write-Host "✅ Initial Products: $initialProductsResponse" -ForegroundColor Green
} catch {
    Write-Host "❌ Product Browsing Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Step 5: Check User Status Before Payment
Write-Host "`n5. CHECKING USER STATUS (BEFORE PAYMENT)..." -ForegroundColor Cyan
try {
    $paymentStatusResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/payment-status/$userId" -Method GET
    Write-Host "✅ Before Payment:" -ForegroundColor Green
    Write-Host "   - Has Paid Activation: $($paymentStatusResponse.hasPaidActivation)" -ForegroundColor White
    Write-Host "   - Is First Order: $($paymentStatusResponse.isFirstOrder)" -ForegroundColor White
} catch {
    Write-Host "❌ Status Check Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Step 6: Create Activation Payment Order
Write-Host "`n6. CREATING ACTIVATION PAYMENT ORDER..." -ForegroundColor Cyan
try {
    $activationResponse = Invoke-RestMethod -Uri "$baseUrl/api/payments/create-activation-order?userId=$userId" -Method POST
    Write-Host "✅ Activation Order Created:" -ForegroundColor Green
    Write-Host "   - Order ID: $($activationResponse.orderId)" -ForegroundColor White
    Write-Host "   - Razorpay Order ID: $($activationResponse.razorpayOrderId)" -ForegroundColor White
    Write-Host "   - Amount: Rs $($activationResponse.amount / 100)" -ForegroundColor White
    Write-Host "   - Razorpay Key: $($activationResponse.key)" -ForegroundColor White
} catch {
    Write-Host "❌ Activation Order Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Step 7: Simulate Payment Verification
Write-Host "`n7. SIMULATING PAYMENT VERIFICATION..." -ForegroundColor Cyan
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

# Step 8: Check User Status After Payment
Write-Host "`n8. CHECKING USER STATUS (AFTER PAYMENT)..." -ForegroundColor Cyan
try {
    $paymentStatusResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/payment-status/$userId" -Method GET
    Write-Host "✅ After Payment:" -ForegroundColor Green
    Write-Host "   - Has Paid Activation: $($paymentStatusResponse.hasPaidActivation)" -ForegroundColor White
    Write-Host "   - Is First Order: $($paymentStatusResponse.isFirstOrder)" -ForegroundColor White
} catch {
    Write-Host "❌ Status Check Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Step 9: Get User Profile (Check Referral Code)
Write-Host "`n9. GETTING USER PROFILE (REFERRAL CODE)..." -ForegroundColor Cyan
try {
    $headers = @{
        "Authorization" = "Bearer $jwtToken"
    }
    $profileResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/profile" -Method GET -Headers $headers
    Write-Host "✅ User Profile:" -ForegroundColor Green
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

Write-Host "`n🎉 CORE FEATURES TEST COMPLETED!" -ForegroundColor Green
Write-Host "=================================" -ForegroundColor Green
