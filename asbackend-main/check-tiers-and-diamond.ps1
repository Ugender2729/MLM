# Check all tiers and find Diamond tier ID
$baseUrl = "https://asmlmbackend-production.up.railway.app"

Write-Host "Checking all tiers in the system..." -ForegroundColor Cyan

try {
    $tiers = Invoke-RestMethod -Uri "$baseUrl/api/tiers" -Method GET -ContentType "application/json"
    
    Write-Host "Total tiers found: $($tiers.Count)" -ForegroundColor Green
    Write-Host ""
    
    foreach ($tier in $tiers) {
        Write-Host "Tier ID: $($tier.id), Name: $($tier.name), Description: $($tier.description)" -ForegroundColor White
    }
    
    Write-Host ""
    
    # Look for Diamond tier
    $diamondTier = $tiers | Where-Object { $_.name -eq "DIAMOND" -or $_.name -eq "Diamond" }
    if ($diamondTier) {
        Write-Host "Found Diamond Tier:" -ForegroundColor Green
        $diamondTier | ConvertTo-Json -Depth 3 | Write-Host
        
        Write-Host ""
        Write-Host "Testing Diamond Tier deletion..." -ForegroundColor Yellow
        
        # Try to delete the Diamond tier
        try {
            Invoke-RestMethod -Uri "$baseUrl/api/tiers/$($diamondTier.id)" -Method DELETE -ContentType "application/json"
            Write-Host "✅ Successfully deleted Diamond Tier!" -ForegroundColor Green
        } catch {
            Write-Host "❌ Error deleting Diamond Tier: $($_.Exception.Message)" -ForegroundColor Red
            
            # Check if it's a foreign key constraint error
            if ($_.Exception.Message -like "*foreign key*" -or $_.Exception.Message -like "*constraint*") {
                Write-Host ""
                Write-Host "SOLUTION: This tier has levels or users associated with it." -ForegroundColor Yellow
                Write-Host "You need to delete all levels in this tier first." -ForegroundColor Yellow
                
                # Check levels in this tier
                Write-Host ""
                Write-Host "Checking levels in Diamond Tier..." -ForegroundColor Cyan
                try {
                    $levels = Invoke-RestMethod -Uri "$baseUrl/api/levels" -Method GET -ContentType "application/json"
                    $diamondLevels = $levels | Where-Object { $_.tierId -eq $diamondTier.id }
                    
                    Write-Host "Levels found in Diamond Tier: $($diamondLevels.Count)" -ForegroundColor Cyan
                    
                    if ($diamondLevels.Count -gt 0) {
                        Write-Host "Diamond Tier Levels:" -ForegroundColor Red
                        foreach ($level in $diamondLevels) {
                            Write-Host "- Level ID: $($level.id), Level: $($level.levelNumber), Referrals: $($level.requiredReferrals)" -ForegroundColor White
                        }
                        
                        Write-Host ""
                        Write-Host "Deleting all Diamond Tier levels first..." -ForegroundColor Yellow
                        foreach ($level in $diamondLevels) {
                            try {
                                Invoke-RestMethod -Uri "$baseUrl/api/levels/$($level.id)" -Method DELETE -ContentType "application/json"
                                Write-Host "✅ Deleted Level ID: $($level.id)" -ForegroundColor Green
                            } catch {
                                Write-Host "❌ Error deleting Level ID $($level.id): $($_.Exception.Message)" -ForegroundColor Red
                            }
                        }
                        
                        Write-Host ""
                        Write-Host "Now trying to delete Diamond Tier again..." -ForegroundColor Yellow
                        try {
                            Invoke-RestMethod -Uri "$baseUrl/api/tiers/$($diamondTier.id)" -Method DELETE -ContentType "application/json"
                            Write-Host "✅ Successfully deleted Diamond Tier!" -ForegroundColor Green
                        } catch {
                            Write-Host "❌ Still error deleting Diamond Tier: $($_.Exception.Message)" -ForegroundColor Red
                        }
                    }
                } catch {
                    Write-Host "Could not get level details: $($_.Exception.Message)" -ForegroundColor Red
                }
            }
        }
    } else {
        Write-Host "❌ Diamond Tier not found!" -ForegroundColor Red
        Write-Host "Available tiers:" -ForegroundColor Yellow
        foreach ($tier in $tiers) {
            Write-Host "- $($tier.name)" -ForegroundColor White
        }
    }
    
} catch {
    Write-Host "Error getting tiers: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Check complete!" -ForegroundColor Cyan
