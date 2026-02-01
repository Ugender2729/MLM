Write-Host "🔍 PUBLIC USER STATUS CHECK" -ForegroundColor Yellow
Write-Host "===========================" -ForegroundColor Yellow

$baseUrl = "https://asmlmbackend-production.up.railway.app"
$userId = 1223931  # Replace with actual user ID

Write-Host "`n📊 Checking User Status (Public API)..." -ForegroundColor Cyan
Write-Host "User ID: $userId" -ForegroundColor White

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/public/user-status/$userId" -Method GET -Headers @{
        "Content-Type" = "application/json"
    }
    
    Write-Host "✅ User Status Response:" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 3 | Write-Host
    
    Write-Host "`n📈 User Status Summary:" -ForegroundColor Yellow
    Write-Host "   User: $($response.user_name) ($($response.user_email))" -ForegroundColor White
    Write-Host "   Current Tier: $($response.current_tier)" -ForegroundColor White
    Write-Host "   Current Level: $($response.current_level)" -ForegroundColor White
    Write-Host "   DB Referral Count: $($response.db_referral_count)" -ForegroundColor White
    Write-Host "   Actual Paid Referrals: $($response.actual_paid_referrals)" -ForegroundColor White
    Write-Host "   Recommended Level: $($response.recommended_level)" -ForegroundColor White
    Write-Host "   Has Paid Activation: $($response.has_paid_activation)" -ForegroundColor White
    Write-Host "   Is First Order: $($response.is_first_order)" -ForegroundColor White
    
    if ($response.has_discrepancy -eq $true) {
        Write-Host "`n⚠️  DISCREPANCY DETECTED:" -ForegroundColor Red
        Write-Host "   $($response.discrepancy_message)" -ForegroundColor White
        Write-Host "   This indicates a potential issue with level progression logic" -ForegroundColor White
    } else {
        Write-Host "`n✅ No discrepancy detected - user level appears correct" -ForegroundColor Green
    }
    
} catch {
    Write-Host "❌ Error: $($_.Exception.Message)" -ForegroundColor Red
    
    if ($_.Exception.Message -like "*404*") {
        Write-Host "   User not found with ID: $userId" -ForegroundColor Yellow
    } elseif ($_.Exception.Message -like "*500*") {
        Write-Host "   Internal server error - there might be an issue with the backend" -ForegroundColor Yellow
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

Write-Host "`n🎯 Next Steps:" -ForegroundColor Yellow
if ($response.has_discrepancy -eq $true) {
    Write-Host "   1. Run the admin fix endpoint to update user level" -ForegroundColor White
    Write-Host "   2. Check if level progression logic is working correctly" -ForegroundColor White
    Write-Host "   3. Verify that referrals are being counted properly" -ForegroundColor White
} else {
    Write-Host "   1. User level appears correct" -ForegroundColor White
    Write-Host "   2. Check frontend to ensure it's displaying the correct data" -ForegroundColor White
    Write-Host "   3. Verify API response is being parsed correctly" -ForegroundColor White
}

Write-Host "`nTest completed!" -ForegroundColor Green
