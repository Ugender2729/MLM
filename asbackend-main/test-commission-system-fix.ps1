Write-Host "🔧 TESTING COMMISSION SYSTEM FIX" -ForegroundColor Yellow
Write-Host "=================================" -ForegroundColor Yellow

$baseUrl = "https://asmlmbackend-production.up.railway.app"
$userId = 155

Write-Host "`n📊 Testing Commission System Fix..." -ForegroundColor Cyan
Write-Host "User ID: $userId" -ForegroundColor White

try {
    # Test commission history endpoint
    Write-Host "`n🔍 Fetching Commission History..." -ForegroundColor Green
    $historyResponse = Invoke-RestMethod -Uri "$baseUrl/api/commissions/history/$userId" -Method GET -Headers @{
        "Content-Type" = "application/json"
    }
    
    Write-Host "✅ Commission History Response:" -ForegroundColor Green
    $historyResponse | ConvertTo-Json -Depth 3 | Write-Host
    
    # Analyze commission amounts
    Write-Host "`n📈 Commission Analysis:" -ForegroundColor Yellow
    foreach ($commission in $historyResponse) {
        Write-Host "   Commission ID: $($commission.id)" -ForegroundColor White
        Write-Host "   Amount: ₹$($commission.commissionAmount)" -ForegroundColor White
        Write-Host "   Status: $($commission.commissionStatus)" -ForegroundColor White
        Write-Host "   Level: $($commission.referralLevel)" -ForegroundColor White
        Write-Host "   Percentage: $($commission.commissionPercentage)%" -ForegroundColor White
        Write-Host "   Order Amount: ₹$($commission.orderAmount)" -ForegroundColor White
        Write-Host "   ---" -ForegroundColor Gray
    }
    
} catch {
    Write-Host "❌ Error fetching commission history: $($_.Exception.Message)" -ForegroundColor Red
}

try {
    # Test commission stats endpoint
    Write-Host "`n🔍 Fetching Commission Stats..." -ForegroundColor Green
    $statsResponse = Invoke-RestMethod -Uri "$baseUrl/api/commissions/stats/$userId" -Method GET -Headers @{
        "Content-Type" = "application/json"
    }
    
    Write-Host "✅ Commission Stats Response:" -ForegroundColor Green
    $statsResponse | ConvertTo-Json -Depth 3 | Write-Host
    
    Write-Host "`n📊 Commission Summary:" -ForegroundColor Yellow
    Write-Host "   Total Commissions (MLM): ₹$($statsResponse.totalCommissions)" -ForegroundColor White
    Write-Host "   Pending Commissions (MLM): ₹$($statsResponse.pendingCommissions)" -ForegroundColor White
    Write-Host "   Wallet Commission Total (Legacy): ₹$($statsResponse.walletCommissionTotal)" -ForegroundColor White
    Write-Host "   Total Earnings: ₹$($statsResponse.totalEarnings)" -ForegroundColor White
    
    # Check if fix is working
    Write-Host "`n🎯 COMMISSION SYSTEM FIX VERIFICATION:" -ForegroundColor Yellow
    
    if ($statsResponse.totalCommissions -gt 0) {
        Write-Host "   ✅ MLM Commission System: WORKING" -ForegroundColor Green
        Write-Host "   ✅ Amount: ₹$($statsResponse.totalCommissions)" -ForegroundColor Green
    } else {
        Write-Host "   ❌ MLM Commission System: NO COMMISSIONS FOUND" -ForegroundColor Red
    }
    
    if ($statsResponse.walletCommissionTotal -eq 100) {
        Write-Host "   ✅ Legacy System: UPDATED TO ₹100" -ForegroundColor Green
    } elseif ($statsResponse.walletCommissionTotal -eq 50) {
        Write-Host "   ⚠️ Legacy System: STILL ₹50 (needs update)" -ForegroundColor Yellow
    } else {
        Write-Host "   ℹ️ Legacy System: ₹$($statsResponse.walletCommissionTotal)" -ForegroundColor Cyan
    }
    
    # Determine which system is being used
    if ($statsResponse.totalCommissions -gt 0) {
        Write-Host "   🎯 PRIMARY SYSTEM: MLM Commission (₹$($statsResponse.totalCommissions))" -ForegroundColor Green
    } elseif ($statsResponse.walletCommissionTotal -gt 0) {
        Write-Host "   🎯 PRIMARY SYSTEM: Legacy Referral Bonus (₹$($statsResponse.walletCommissionTotal))" -ForegroundColor Yellow
    } else {
        Write-Host "   🎯 PRIMARY SYSTEM: No commissions found" -ForegroundColor Red
    }
    
} catch {
    Write-Host "❌ Error fetching commission stats: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n🔍 EXPECTED RESULTS AFTER FIX:" -ForegroundColor Yellow
Write-Host "   1. MLM Commission System: ₹100 (10% of ₹1000)" -ForegroundColor White
Write-Host "   2. Legacy System (if used): ₹100 (updated from ₹50)" -ForegroundColor White
Write-Host "   3. User App: Shows ₹100 (prioritizes MLM)" -ForegroundColor White
Write-Host "   4. Admin Panel: Shows ₹100 (from MLM system)" -ForegroundColor White

Write-Host "`n✅ Commission System Fix Test Completed!" -ForegroundColor Green
