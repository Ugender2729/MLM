# Quick test for rewards API

Write-Host "🧪 Quick Test - Rewards API" -ForegroundColor Green
Write-Host ""

$baseUrl = "https://asmlmbackend-production.up.railway.app"

# Test 1: Basic API connectivity
Write-Host "1. Testing API connectivity..." -ForegroundColor Cyan
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/rewards" -Method Get
    Write-Host "✅ API is accessible" -ForegroundColor Green
    Write-Host "   Found $($response.Count) rewards" -ForegroundColor White
} catch {
    Write-Host "❌ API test failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "🎯 Next Steps:" -ForegroundColor Yellow
Write-Host "1. Test admin panel at: https://asmlm-production.up.railway.app/rewards" -ForegroundColor White
Write-Host "2. Check if existing rewards show referral requirements" -ForegroundColor White
Write-Host "3. Try adding a new reward with referral requirements" -ForegroundColor White
Write-Host "4. Verify the tier mapping works correctly" -ForegroundColor White
