# Check if there are users associated with Gold Tier Level 3
$baseUrl = "https://asmlmbackend-production.up.railway.app"

Write-Host "Checking users associated with Gold Tier Level 3..." -ForegroundColor Cyan

# First, let's get all levels to find the Gold Tier Level 3 ID
Write-Host "Getting all levels to find Gold Tier Level 3..." -ForegroundColor Yellow
try {
    $levels = Invoke-RestMethod -Uri "$baseUrl/api/levels" -Method GET -ContentType "application/json"
    
    # Find Gold Tier Level 3 (should have 55 referrals required)
    $goldLevel3 = $levels | Where-Object { $_.requiredReferrals -eq 55 -and $_.tierName -eq "GOLD" }
    
    if ($goldLevel3) {
        Write-Host "Found Gold Tier Level 3:" -ForegroundColor Green
        $goldLevel3 | ConvertTo-Json -Depth 3 | Write-Host
        
        Write-Host ""
        Write-Host "Checking users associated with this level..." -ForegroundColor Yellow
        
        # Check if there are users at this level
        try {
            $users = Invoke-RestMethod -Uri "$baseUrl/api/users" -Method GET -ContentType "application/json"
            $usersAtThisLevel = $users | Where-Object { $_.level -eq $goldLevel3.levelNumber -and $_.tier -eq "GOLD" }
            
            Write-Host "Users found at Gold Tier Level 3: $($usersAtThisLevel.Count)" -ForegroundColor Cyan
            
            if ($usersAtThisLevel.Count -gt 0) {
                Write-Host "Users at this level:" -ForegroundColor Red
                $usersAtThisLevel | ConvertTo-Json -Depth 3 | Write-Host
                Write-Host ""
                Write-Host "SOLUTION: You need to reassign these users to other levels before deleting Level 3" -ForegroundColor Yellow
            } else {
                Write-Host "No users found at this level. Level should be deletable." -ForegroundColor Green
                Write-Host ""
                Write-Host "Trying to delete the level..." -ForegroundColor Yellow
                
                # Try to delete the level
                try {
                    Invoke-RestMethod -Uri "$baseUrl/api/levels/$($goldLevel3.id)" -Method DELETE -ContentType "application/json"
                    Write-Host "✅ Successfully deleted Gold Tier Level 3!" -ForegroundColor Green
                } catch {
                    Write-Host "❌ Error deleting level: $($_.Exception.Message)" -ForegroundColor Red
                    if ($_.Exception.Response) {
                        $errorResponse = $_.Exception.Response.GetResponseStream()
                        $reader = New-Object System.IO.StreamReader($errorResponse)
                        $errorBody = $reader.ReadToEnd()
                        Write-Host "Error details: $errorBody" -ForegroundColor Red
                    }
                }
            }
        } catch {
            Write-Host "Error getting users: $($_.Exception.Message)" -ForegroundColor Red
        }
    } else {
        Write-Host "❌ Gold Tier Level 3 not found!" -ForegroundColor Red
        Write-Host "Available levels:" -ForegroundColor Yellow
        $levels | Where-Object { $_.tierName -eq "GOLD" } | ConvertTo-Json -Depth 3 | Write-Host
    }
} catch {
    Write-Host "Error getting levels: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Check complete!" -ForegroundColor Cyan
