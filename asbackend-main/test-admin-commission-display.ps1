Write-Host "Testing Admin Panel Commission Display..." -ForegroundColor Green

$baseUrl = "https://asmlmbackend-production.up.railway.app"

try {
    Write-Host "Fetching Admin Commission Dashboard..." -ForegroundColor Yellow
    $response = Invoke-RestMethod -Uri "$baseUrl/api/commissions/admin/dashboard" -Method GET -Headers @{
        "Content-Type" = "application/json"
    }
    
    Write-Host "Admin Dashboard Response:" -ForegroundColor White
    $response | ConvertTo-Json -Depth 3 | Write-Host
    
    Write-Host "`nCommission Summary:" -ForegroundColor Yellow
    Write-Host "Pending Commissions: $($response.pendingCommissions)" -ForegroundColor White
    Write-Host "Paid Commissions: $($response.paidCommissions)" -ForegroundColor White
    Write-Host "Total Pending Amount: $($response.totalPendingAmount)" -ForegroundColor White
    Write-Host "Total Paid Amount: $($response.totalPaidAmount)" -ForegroundColor White
    
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}

try {
    Write-Host "`nFetching Pending Commissions..." -ForegroundColor Yellow
    $pendingResponse = Invoke-RestMethod -Uri "$baseUrl/api/commissions/admin/status/PENDING" -Method GET -Headers @{
        "Content-Type" = "application/json"
    }
    
    Write-Host "Pending Commissions Response:" -ForegroundColor White
    $pendingResponse | ConvertTo-Json -Depth 3 | Write-Host
    
    if ($pendingResponse -and $pendingResponse.Count -gt 0) {
        Write-Host "`nPending Commission Details:" -ForegroundColor Yellow
        foreach ($commission in $pendingResponse) {
            Write-Host "Commission ID: $($commission.id)" -ForegroundColor White
            Write-Host "Amount: $($commission.commissionAmount)" -ForegroundColor White
            Write-Host "Status: $($commission.commissionStatus)" -ForegroundColor White
            Write-Host "Level: $($commission.referralLevel)" -ForegroundColor White
            Write-Host "Percentage: $($commission.commissionPercentage)%" -ForegroundColor White
            Write-Host "---" -ForegroundColor Gray
        }
    } else {
        Write-Host "No pending commissions found" -ForegroundColor Yellow
    }
    
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}
