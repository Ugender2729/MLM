Write-Host "Testing After Legacy Cleanup..." -ForegroundColor Green

$baseUrl = "https://asmlmbackend-production.up.railway.app"
$userId = 155

Write-Host "`nThis script will test User 155 after legacy data cleanup" -ForegroundColor Yellow

try {
    Write-Host "Fetching Commission Stats..." -ForegroundColor Yellow
    $statsResponse = Invoke-RestMethod -Uri "$baseUrl/api/commissions/stats/$userId" -Method GET
    Write-Host "Commission Stats: $($statsResponse | ConvertTo-Json)" -ForegroundColor White
    
    Write-Host "`nExpected Results After Cleanup:" -ForegroundColor Yellow
    Write-Host "Total Commissions (MLM): $($statsResponse.totalCommissions)" -ForegroundColor White
    Write-Host "Wallet Commission Total (Legacy): 0.00 (should be 0 after cleanup)" -ForegroundColor White
    Write-Host "Total Earnings: 0.00 (should be 0 after cleanup)" -ForegroundColor White
    
    if ($statsResponse.walletCommissionTotal -eq 0) {
        Write-Host "`nSUCCESS: Legacy data removed!" -ForegroundColor Green
        Write-Host "User app will now show 0 instead of 50" -ForegroundColor Green
    } else {
        Write-Host "`nPENDING: Legacy data still exists" -ForegroundColor Yellow
        Write-Host "Amount: $($statsResponse.walletCommissionTotal)" -ForegroundColor Yellow
        Write-Host "Execute the SQL cleanup script to remove it" -ForegroundColor Yellow
    }
    
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`nAfter Cleanup Benefits:" -ForegroundColor Cyan
Write-Host "1. User app will show 0 instead of 50" -ForegroundColor White
Write-Host "2. No confusion between legacy and MLM systems" -ForegroundColor White
Write-Host "3. When User 155 gets MLM commissions, they will show 100" -ForegroundColor White
Write-Host "4. Clean data structure for future commissions" -ForegroundColor White
