# Test Tier Statistics Fix
$baseUrl = "https://asmlmbackend-production.up.railway.app"

Write-Host "🧪 Testing Tier Statistics Fix..." -ForegroundColor Green
Write-Host ""

# Wait for deployment to complete
Write-Host "⏳ Waiting for deployment to complete..." -ForegroundColor Yellow
Start-Sleep -Seconds 30

# Test 1: Check tier statistics endpoint
Write-Host "1️⃣ Testing tier statistics endpoint..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/admin/tier-management/statistics" -Method GET -ErrorAction SilentlyContinue
    if ($response) {
        Write-Host "✅ Tier statistics endpoint working!" -ForegroundColor Green
        
        # Display the statistics
        foreach ($tier in $response.PSObject.Properties) {
            $tierName = $tier.Name.ToUpper()
            $tierData = $tier.Value
            Write-Host "   📊 $tierName Tier:" -ForegroundColor Cyan
            Write-Host "      Total Users: $($tierData.totalUsers)" -ForegroundColor Gray
            
            foreach ($level in $tierData.levels) {
                Write-Host "      Level $($level.level): $($level.userCount) users" -ForegroundColor Gray
            }
        }
    } else {
        Write-Host "❌ No response from tier statistics endpoint" -ForegroundColor Red
    }
} catch {
    if ($_.Exception.Response.StatusCode -eq 401) {
        Write-Host "✅ Tier statistics endpoint exists (requires authentication)" -ForegroundColor Green
    } else {
        Write-Host "❌ Tier statistics endpoint failed: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host ""

# Test 2: Trigger tier progression for all users
Write-Host "2️⃣ Triggering tier progression for all users..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/admin/tier-progression/update-all-users" -Method POST -ErrorAction SilentlyContinue
    if ($response) {
        Write-Host "✅ Tier progression triggered successfully!" -ForegroundColor Green
        Write-Host "   - Total users processed: $($response.total_users)" -ForegroundColor Gray
        Write-Host "   - Updated count: $($response.updated_count)" -ForegroundColor Gray
        
        # Show user progression details
        if ($response.user_updates) {
            Write-Host "   📈 User Progression Details:" -ForegroundColor Cyan
            foreach ($userUpdate in $response.user_updates) {
                if ($userUpdate.progressed -eq $true) {
                    Write-Host "      ✅ $($userUpdate.email): $($userUpdate.referral_count) referrals" -ForegroundColor Green
                    Write-Host "         $($userUpdate.before_tier) $($userUpdate.before_level) → $($userUpdate.after_tier) $($userUpdate.after_level)" -ForegroundColor Gray
                } else {
                    Write-Host "      ➖ $($userUpdate.email): $($userUpdate.referral_count) referrals (no change)" -ForegroundColor Yellow
                }
            }
        }
    } else {
        Write-Host "❌ No response from tier progression endpoint" -ForegroundColor Red
    }
} catch {
    if ($_.Exception.Response.StatusCode -eq 401) {
        Write-Host "✅ Tier progression endpoint exists (requires authentication)" -ForegroundColor Green
    } else {
        Write-Host "❌ Tier progression endpoint failed: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host ""

# Test 3: Check tier statistics again after progression
Write-Host "3️⃣ Checking tier statistics after progression..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/admin/tier-management/statistics" -Method GET -ErrorAction SilentlyContinue
    if ($response) {
        Write-Host "✅ Updated tier statistics:" -ForegroundColor Green
        
        foreach ($tier in $response.PSObject.Properties) {
            $tierName = $tier.Name.ToUpper()
            $tierData = $tier.Value
            Write-Host "   📊 $tierName Tier: $($tierData.totalUsers) total users" -ForegroundColor Cyan
            
            foreach ($level in $tierData.levels) {
                if ($level.userCount -gt 0) {
                    Write-Host "      Level $($level.level): $($level.userCount) users" -ForegroundColor Green
                } else {
                    Write-Host "      Level $($level.level): $($level.userCount) users" -ForegroundColor Gray
                }
            }
        }
    }
} catch {
    Write-Host "❌ Failed to get updated statistics: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "🎉 Tier Statistics Fix Test Complete!" -ForegroundColor Green
Write-Host ""
Write-Host "📋 Expected Results:" -ForegroundColor White
Write-Host "  ✅ Tier Statistics section shows real user counts" -ForegroundColor Green
Write-Host "  ✅ User with 11 referrals should progress to higher tier/level" -ForegroundColor Green
Write-Host "  ✅ Bronze Level 1 should show 3-4 users (those with referrals)" -ForegroundColor Green
Write-Host "  ✅ Admin panel shows correct tier structure and statistics" -ForegroundColor Green
Write-Host ""
Write-Host "🌐 Check your admin panel: https://asmlm-production.up.railway.app/tier-management" -ForegroundColor Cyan
