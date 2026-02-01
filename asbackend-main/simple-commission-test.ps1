Write-Host "Testing User 155 Commission Data..." -ForegroundColor Green

$baseUrl = "https://asmlmbackend-production.up.railway.app"
$userId = 155

try {
    Write-Host "Fetching Commission History..." -ForegroundColor Yellow
    $historyResponse = Invoke-RestMethod -Uri "$baseUrl/api/commissions/history/$userId" -Method GET
    Write-Host "Commission History: $($historyResponse | ConvertTo-Json)" -ForegroundColor White
    
    Write-Host "`nAnalyzing Commissions:" -ForegroundColor Yellow
    foreach ($commission in $historyResponse) {
        Write-Host "Commission ID: $($commission.id)" -ForegroundColor White
        Write-Host "Amount: ₹$($commission.commissionAmount)" -ForegroundColor White
        Write-Host "Status: $($commission.commissionStatus)" -ForegroundColor White
        Write-Host "Level: $($commission.referralLevel)" -ForegroundColor White
        Write-Host "Percentage: $($commission.commissionPercentage)" -ForegroundColor White
        Write-Host "Order Amount: ₹$($commission.orderAmount)" -ForegroundColor White
        Write-Host "---" -ForegroundColor Gray
    }
    
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}

try {
    Write-Host "`nFetching Commission Stats..." -ForegroundColor Yellow
    $statsResponse = Invoke-RestMethod -Uri "$baseUrl/api/commissions/stats/$userId" -Method GET
    Write-Host "Commission Stats: $($statsResponse | ConvertTo-Json)" -ForegroundColor White
    
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}
