# Fix Payment Status for User 43
# This script fixes the payment status for users who have referral codes but missing payment records

Write-Host "🔧 FIXING PAYMENT STATUS FOR USER 43" -ForegroundColor Yellow
Write-Host "====================================" -ForegroundColor Yellow

$baseUrl = "https://asmlmbackend-production.up.railway.app"

Write-Host "`n📊 Current Status:" -ForegroundColor Cyan
try {
    $currentStatus = Invoke-RestMethod -Uri "$baseUrl/api/users/payment-status/43" -Method GET
    Write-Host "✅ Current Payment Status:" -ForegroundColor Green
    $currentStatus | ConvertTo-Json -Depth 3
} catch {
    Write-Host "❌ Error getting current status: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n🔧 Attempting to fix payment status..." -ForegroundColor Cyan

# Method 1: Try the fix endpoint (if deployed)
try {
    $fixResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/fix-payment-status/43" -Method POST -ContentType "application/json"
    Write-Host "✅ Fix Response:" -ForegroundColor Green
    $fixResponse | ConvertTo-Json -Depth 3
} catch {
    Write-Host "⚠️ Fix endpoint not available: $($_.Exception.Message)" -ForegroundColor Yellow
    Write-Host "   This is expected if the backend hasn't been deployed yet." -ForegroundColor Yellow
}

Write-Host "`n📊 Checking status after fix attempt..." -ForegroundColor Cyan
try {
    $newStatus = Invoke-RestMethod -Uri "$baseUrl/api/users/payment-status/43" -Method GET
    Write-Host "✅ New Payment Status:" -ForegroundColor Green
    $newStatus | ConvertTo-Json -Depth 3
    
    if ($newStatus.hasPaidActivation -eq $true) {
        Write-Host "`n🎉 SUCCESS! Payment status has been fixed!" -ForegroundColor Green
        Write-Host "   User 43 now has hasPaidActivation = true" -ForegroundColor Green
    } else {
        Write-Host "`n⚠️ Payment status still shows false" -ForegroundColor Yellow
        Write-Host "   The fix endpoint may not be deployed yet" -ForegroundColor Yellow
    }
} catch {
    Write-Host "❌ Error checking new status: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n💡 Alternative Solution:" -ForegroundColor Cyan
Write-Host "   Since the frontend fix is working (referral code based access)," -ForegroundColor White
Write-Host "   user 43 already has full access to the app." -ForegroundColor White
Write-Host "   The backend fix will ensure consistency for future logins." -ForegroundColor White