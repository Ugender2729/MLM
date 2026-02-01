# Fix Reward ID 15 deletion issue
$baseUrl = "https://asmlmbackend-production.up.railway.app"

Write-Host "Fixing Reward ID 15 deletion issue..." -ForegroundColor Cyan

# Check references for reward ID 15
Write-Host "Checking references for Reward ID 15..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/rewards/15/references" -Method GET -ContentType "application/json"
    Write-Host "References found for Reward ID 15:" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 3 | Write-Host
} catch {
    Write-Host "Error checking references: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# Force delete reward ID 15
Write-Host "Force deleting Reward ID 15..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/rewards/15/force" -Method DELETE -ContentType "application/json"
    Write-Host "Successfully force deleted Reward ID 15:" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 3 | Write-Host
} catch {
    Write-Host "Error force deleting: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "Reward ID 15 cleanup complete!" -ForegroundColor Cyan
