Write-Host "Testing Public User Status API..." -ForegroundColor Green

$baseUrl = "https://asmlmbackend-production.up.railway.app"
$userId = 1223931

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/public/user-status/$userId" -Method GET
    Write-Host "Response: $($response | ConvertTo-Json)" -ForegroundColor Yellow
    
    Write-Host "User: $($response.user_name)" -ForegroundColor White
    Write-Host "Current Level: $($response.current_level)" -ForegroundColor White
    Write-Host "Paid Referrals: $($response.actual_paid_referrals)" -ForegroundColor White
    Write-Host "Recommended: $($response.recommended_level)" -ForegroundColor White
    
    if ($response.has_discrepancy -eq $true) {
        Write-Host "DISCREPANCY: $($response.discrepancy_message)" -ForegroundColor Red
    }
    
    Write-Host "`nLevel Requirements:" -ForegroundColor Yellow
    Write-Host "Bronze L1: 1, L2: 2, L3: 3, L4: 4" -ForegroundColor White
    Write-Host "Silver L1: 5, L2: 6, L3: 7" -ForegroundColor White
    Write-Host "Gold L1: 8" -ForegroundColor White
    
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}
