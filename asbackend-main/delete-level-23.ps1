# Try to delete Level ID 23 (Gold Tier Level 3 with 55 referrals)
$baseUrl = "https://asmlmbackend-production.up.railway.app"

Write-Host "Attempting to delete Level ID 23 (Gold Tier Level 3)..." -ForegroundColor Cyan

try {
    # First, let's get the level details
    Write-Host "Getting level details..." -ForegroundColor Yellow
    $level = Invoke-RestMethod -Uri "$baseUrl/api/levels/23" -Method GET -ContentType "application/json"
    Write-Host "Level details:" -ForegroundColor Green
    $level | ConvertTo-Json -Depth 3 | Write-Host
    
    Write-Host ""
    Write-Host "Attempting to delete level..." -ForegroundColor Yellow
    
    # Try to delete the level
    try {
        Invoke-RestMethod -Uri "$baseUrl/api/levels/23" -Method DELETE -ContentType "application/json"
        Write-Host "✅ Successfully deleted Level ID 23!" -ForegroundColor Green
    } catch {
        Write-Host "❌ Error deleting level: $($_.Exception.Message)" -ForegroundColor Red
        
        # Check if it's a user association error
        if ($_.Exception.Message -like "*users are currently associated*") {
            Write-Host ""
            Write-Host "SOLUTION: This level has users associated with it." -ForegroundColor Yellow
            Write-Host "You need to either:" -ForegroundColor Yellow
            Write-Host "1. Reassign users to other levels first, OR" -ForegroundColor Yellow
            Write-Host "2. Use the Force Delete API to remove all references" -ForegroundColor Yellow
            
            # Let's check what users are at this level
            Write-Host ""
            Write-Host "Checking users at this level..." -ForegroundColor Cyan
            try {
                $users = Invoke-RestMethod -Uri "$baseUrl/api/users" -Method GET -ContentType "application/json"
                $usersAtLevel = $users | Where-Object { $_.level -eq 3 -and $_.tier -eq "GOLD" }
                Write-Host "Users found at Gold Tier Level 3: $($usersAtLevel.Count)" -ForegroundColor Cyan
                
                if ($usersAtLevel.Count -gt 0) {
                    Write-Host "Users at this level:" -ForegroundColor Red
                    $usersAtLevel | ForEach-Object { 
                        Write-Host "- User ID: $($_.userId), Name: $($_.name), Level: $($_.level), Tier: $($_.tier)" -ForegroundColor White
                    }
                }
            } catch {
                Write-Host "Could not get user details: $($_.Exception.Message)" -ForegroundColor Red
            }
        }
    }
} catch {
    Write-Host "Error getting level details: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Deletion attempt complete!" -ForegroundColor Cyan
