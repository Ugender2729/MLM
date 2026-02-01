# Test Tier Management Data
$baseUrl = "https://asmlmbackend-production.up.railway.app"

Write-Host "🧪 Testing Tier Management Data..." -ForegroundColor Green
Write-Host ""

# Test 1: Check if tier data exists
Write-Host "1️⃣ Testing tier data endpoint..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/test/tier/data" -Method GET
    Write-Host "✅ Tier data endpoint working!" -ForegroundColor Green
    Write-Host "   - Tiers: $($response.tiers_count)" -ForegroundColor Gray
    Write-Host "   - Levels: $($response.levels_count)" -ForegroundColor Gray
    Write-Host "   - Rewards: $($response.rewards_count)" -ForegroundColor Gray
} catch {
    Write-Host "❌ Tier data endpoint failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# Test 2: Check formatted tier structure
Write-Host "2️⃣ Testing formatted tier structure..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/test/tier/structure-formatted" -Method GET
    Write-Host "✅ Formatted tier structure working!" -ForegroundColor Green
    
    # Display the structure
    foreach ($tier in $response.PSObject.Properties) {
        $tierName = $tier.Name.ToUpper()
        Write-Host "   📊 $tierName Tier:" -ForegroundColor Cyan
        foreach ($level in $tier.Value) {
            Write-Host "      - Level $($level.level): $($level.referrals) referrals → $($level.reward)" -ForegroundColor Gray
        }
    }
} catch {
    Write-Host "❌ Formatted tier structure failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# Test 3: Check admin tier management endpoint
Write-Host "3️⃣ Testing admin tier management endpoint..." -ForegroundColor Yellow
try {
    # Note: This requires authentication, so we'll just check if the endpoint exists
    $response = Invoke-WebRequest -Uri "$baseUrl/api/admin/tier-management/structure" -Method GET -ErrorAction SilentlyContinue
    if ($response.StatusCode -eq 401) {
        Write-Host "✅ Admin tier management endpoint exists (requires authentication)" -ForegroundColor Green
    } else {
        Write-Host "✅ Admin tier management endpoint working!" -ForegroundColor Green
    }
} catch {
    if ($_.Exception.Response.StatusCode -eq 401) {
        Write-Host "✅ Admin tier management endpoint exists (requires authentication)" -ForegroundColor Green
    } else {
        Write-Host "❌ Admin tier management endpoint failed: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "🎉 Tier Management Data Test Complete!" -ForegroundColor Green
Write-Host "🌐 Check your admin panel: https://asmlm-production.up.railway.app/tier-management" -ForegroundColor Cyan
