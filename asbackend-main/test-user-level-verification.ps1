# Test script to verify user level calculation
# This script will check the actual user data and level requirements

Write-Host "🔍 USER LEVEL VERIFICATION TEST" -ForegroundColor Yellow
Write-Host "================================" -ForegroundColor Yellow

# Test the user progress API endpoint
$baseUrl = "https://asmlmbackend-production.up.railway.app"
$userId = 1223931  # Replace with actual user ID

Write-Host "`n📊 Testing User Progress API..." -ForegroundColor Cyan
Write-Host "User ID: $userId" -ForegroundColor White

try {
    # Test user progress endpoint
    $progressResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/progress/$userId" -Method GET -Headers @{
        "Content-Type" = "application/json"
    }
    
    Write-Host "✅ User Progress Response:" -ForegroundColor Green
    $progressResponse | ConvertTo-Json -Depth 3 | Write-Host
    
    # Extract key information
    $tierName = $progressResponse.tierName
    $levelNumber = $progressResponse.levelNumber
    $referralCount = $progressResponse.referralCount
    
    Write-Host "`n📈 Current Status:" -ForegroundColor Yellow
    Write-Host "   Tier: $tierName" -ForegroundColor White
    Write-Host "   Level: $levelNumber" -ForegroundColor White
    Write-Host "   Paid Referrals: $referralCount" -ForegroundColor White
    
    # Check if level should be different
    if ($referralCount -ge 100) {
        Write-Host "`n⚠️  ISSUE DETECTED:" -ForegroundColor Red
        Write-Host "   User has $referralCount paid referrals" -ForegroundColor White
        Write-Host "   Should be at Bronze Level 2 (requires 100 referrals)" -ForegroundColor White
        Write-Host "   But showing Level $levelNumber" -ForegroundColor White
    } elseif ($referralCount -ge 50) {
        Write-Host "`n✅ LEVEL CORRECT:" -ForegroundColor Green
        Write-Host "   User has $referralCount paid referrals" -ForegroundColor White
        Write-Host "   Should be at Bronze Level 1 (requires 50 referrals)" -ForegroundColor White
        Write-Host "   Currently showing Level $levelNumber" -ForegroundColor White
    } else {
        Write-Host "`n📊 LEVEL CORRECT:" -ForegroundColor Green
        Write-Host "   User has $referralCount paid referrals" -ForegroundColor White
        Write-Host "   Should be at Bronze Level 1 (requires 50 referrals)" -ForegroundColor White
        Write-Host "   Currently showing Level $levelNumber" -ForegroundColor White
    }
    
} catch {
    Write-Host "❌ Error testing user progress API: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n🔧 Testing Admin Tier Status API..." -ForegroundColor Cyan

try {
    # Test admin tier status endpoint (this might require admin authentication)
    $tierResponse = Invoke-RestMethod -Uri "$baseUrl/api/admin/tier-progression/user-status/$userId" -Method GET -Headers @{
        "Content-Type" = "application/json"
    }
    
    Write-Host "✅ Admin Tier Status Response:" -ForegroundColor Green
    $tierResponse | ConvertTo-Json -Depth 3 | Write-Host
    
} catch {
    Write-Host "❌ Error testing admin tier status API: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "   (This might require admin authentication)" -ForegroundColor Yellow
}

Write-Host "`n📋 LEVEL REQUIREMENTS REFERENCE:" -ForegroundColor Yellow
Write-Host "   Bronze Level 1: 50 paid referrals" -ForegroundColor White
Write-Host "   Bronze Level 2: 100 paid referrals" -ForegroundColor White
Write-Host "   Bronze Level 3: 250 paid referrals" -ForegroundColor White
Write-Host "   Bronze Level 4: 600 paid referrals" -ForegroundColor White

Write-Host "`n🎯 NEXT STEPS:" -ForegroundColor Yellow
Write-Host "   1. If user has 100+ referrals but shows Level 1, run tier progression update" -ForegroundColor White
Write-Host "   2. Check if level calculation logic is working correctly" -ForegroundColor White
Write-Host "   3. Verify frontend is displaying the correct data from API" -ForegroundColor White

Write-Host "`n✅ Test completed!" -ForegroundColor Green