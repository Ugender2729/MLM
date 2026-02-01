Write-Host "🔧 USER LEVEL FIX TEST" -ForegroundColor Yellow
Write-Host "=====================" -ForegroundColor Yellow

$baseUrl = "https://asmlmbackend-production.up.railway.app"
$userId = 1223931  # Replace with actual user ID

Write-Host "`n📊 Testing User Level Check and Fix API..." -ForegroundColor Cyan
Write-Host "User ID: $userId" -ForegroundColor White

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/admin/tier-progression/check-and-fix-user/$userId" -Method POST -Headers @{
        "Content-Type" = "application/json"
    }
    
    Write-Host "✅ User Level Fix Response:" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 3 | Write-Host
    
    Write-Host "`n📈 Analysis:" -ForegroundColor Yellow
    Write-Host "   User Email: $($response.user_email)" -ForegroundColor White
    Write-Host "   Before: $($response.before_tier) Level $($response.before_level)" -ForegroundColor White
    Write-Host "   After: $($response.after_tier) Level $($response.after_level)" -ForegroundColor White
    Write-Host "   DB Referral Count: $($response.db_referral_count)" -ForegroundColor White
    Write-Host "   Actual Paid Referrals: $($response.actual_paid_referrals)" -ForegroundColor White
    Write-Host "   Recommended Level: $($response.recommended_level)" -ForegroundColor White
    
    if ($response.progressed -eq $true) {
        Write-Host "`n✅ User level was updated!" -ForegroundColor Green
    } else {
        Write-Host "`n📊 User level was already correct or no update needed" -ForegroundColor Yellow
    }
    
    # Check if there's a discrepancy
    if ($response.actual_paid_referrals -ge 100 -and $response.after_level -eq "1") {
        Write-Host "`n⚠️  POTENTIAL ISSUE:" -ForegroundColor Red
        Write-Host "   User has $($response.actual_paid_referrals) paid referrals" -ForegroundColor White
        Write-Host "   Should be at Bronze Level 2 (100 referrals required)" -ForegroundColor White
        Write-Host "   But still showing Level $($response.after_level)" -ForegroundColor White
        Write-Host "   This might indicate a bug in the level progression logic" -ForegroundColor White
    }
    
} catch {
    Write-Host "❌ Error: $($_.Exception.Message)" -ForegroundColor Red
    
    if ($_.Exception.Message -like "*401*" -or $_.Exception.Message -like "*403*") {
        Write-Host "   This endpoint requires admin authentication" -ForegroundColor Yellow
    }
}

Write-Host "`n📋 Level Requirements Reference:" -ForegroundColor Yellow
Write-Host "   Bronze Level 1: 1 paid referral" -ForegroundColor White
Write-Host "   Bronze Level 2: 2 paid referrals" -ForegroundColor White
Write-Host "   Bronze Level 3: 3 paid referrals" -ForegroundColor White
Write-Host "   Bronze Level 4: 4 paid referrals" -ForegroundColor White
Write-Host "   Silver Level 1: 5 paid referrals" -ForegroundColor White
Write-Host "   Silver Level 2: 6 paid referrals" -ForegroundColor White
Write-Host "   Silver Level 3: 7 paid referrals" -ForegroundColor White
Write-Host "   Gold Level 1: 8 paid referrals" -ForegroundColor White

Write-Host "`n✅ Test completed!" -ForegroundColor Green
