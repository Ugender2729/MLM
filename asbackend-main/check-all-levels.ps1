# Check all levels in the system
$baseUrl = "https://asmlmbackend-production.up.railway.app"

Write-Host "Checking all levels in the system..." -ForegroundColor Cyan

try {
    $levels = Invoke-RestMethod -Uri "$baseUrl/api/levels" -Method GET -ContentType "application/json"
    
    Write-Host "Total levels found: $($levels.Count)" -ForegroundColor Green
    Write-Host ""
    
    # Group by tier
    $levelsByTier = $levels | Group-Object tierName
    
    foreach ($tier in $levelsByTier) {
        Write-Host "=== $($tier.Name) TIER ===" -ForegroundColor Yellow
        $tier.Group | Sort-Object levelNumber | ForEach-Object {
            Write-Host "Level $($_.levelNumber): $($_.requiredReferrals) referrals, Reward: $($_.rewardName)" -ForegroundColor White
        }
        Write-Host ""
    }
    
    # Look for any level with 55 referrals (Gold Level 3)
    $level55 = $levels | Where-Object { $_.requiredReferrals -eq 55 }
    if ($level55) {
        Write-Host "Found level with 55 referrals:" -ForegroundColor Green
        $level55 | ConvertTo-Json -Depth 3 | Write-Host
    } else {
        Write-Host "No level found with 55 referrals required" -ForegroundColor Red
    }
    
} catch {
    Write-Host "Error getting levels: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "Check complete!" -ForegroundColor Cyan
