Write-Host "🔍 USER 155 COMMISSION INVESTIGATION" -ForegroundColor Yellow
Write-Host "=====================================" -ForegroundColor Yellow

$baseUrl = "https://asmlmbackend-production.up.railway.app"
$userId = 155

Write-Host "`n📊 Testing User 155 Commission Data..." -ForegroundColor Cyan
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
        Write-Host "   Referrer: User $($commission.referrerUserId)" -ForegroundColor White
        Write-Host "   Referred: User $($commission.referredUserId)" -ForegroundColor White
        Write-Host "   Created: $($commission.createdAt)" -ForegroundColor White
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
    Write-Host "   Total Commissions: ₹$($statsResponse.totalCommissions)" -ForegroundColor White
    Write-Host "   Pending Commissions: ₹$($statsResponse.pendingCommissions)" -ForegroundColor White
    Write-Host "   Wallet Commission Total: ₹$($statsResponse.walletCommissionTotal)" -ForegroundColor White
    Write-Host "   Total Earnings: ₹$($statsResponse.totalEarnings)" -ForegroundColor White
    Write-Host "   Direct Referrals: $($statsResponse.directReferrals)" -ForegroundColor White
    Write-Host "   Indirect Referrals: $($statsResponse.indirectReferrals)" -ForegroundColor White
    Write-Host "   Direct Commission Total: ₹$($statsResponse.directCommissionTotal)" -ForegroundColor White
    Write-Host "   Indirect Commission Total: ₹$($statsResponse.indirectCommissionTotal)" -ForegroundColor White
    
} catch {
    Write-Host "❌ Error fetching commission stats: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n🔍 Expected Commission Calculation:" -ForegroundColor Yellow
Write-Host "   Bronze Level 1: 10% commission rate" -ForegroundColor White
Write-Host "   Order Amount: ₹1000 (typical activation)" -ForegroundColor White
Write-Host "   Expected Commission: ₹1000 × 10% = ₹100" -ForegroundColor White
Write-Host "   If showing ₹50: Either 5% rate or ₹500 order amount" -ForegroundColor White

Write-Host "`n🎯 Investigation Points:" -ForegroundColor Yellow
Write-Host "   1. Check if commission amount is ₹100 in database" -ForegroundColor White
Write-Host "   2. Check if user app is showing wrong amount" -ForegroundColor White
Write-Host "   3. Check if admin approval is required (PENDING status)" -ForegroundColor White
Write-Host "   4. Check if commission percentage is correct (10 percent)" -ForegroundColor White

Write-Host "`nTest completed!" -ForegroundColor Green
