Write-Host "Testing Commission System Fix..." -ForegroundColor Green

$baseUrl = "https://asmlmbackend-production.up.railway.app"
$userId = 155

try {
    Write-Host "Fetching Commission Stats..." -ForegroundColor Yellow
    $statsResponse = Invoke-RestMethod -Uri "$baseUrl/api/commissions/stats/$userId" -Method GET
    Write-Host "Commission Stats: $($statsResponse | ConvertTo-Json)" -ForegroundColor White
    
    Write-Host "`nCommission Summary:" -ForegroundColor Yellow
    Write-Host "Total Commissions (MLM): $($statsResponse.totalCommissions)" -ForegroundColor White
    Write-Host "Pending Commissions (MLM): $($statsResponse.pendingCommissions)" -ForegroundColor White
    Write-Host "Wallet Commission Total (Legacy): $($statsResponse.walletCommissionTotal)" -ForegroundColor White
    Write-Host "Total Earnings: $($statsResponse.totalEarnings)" -ForegroundColor White
    
    # Check if fix is working
    Write-Host "`nFix Verification:" -ForegroundColor Yellow
    if ($statsResponse.totalCommissions -gt 0) {
        Write-Host "MLM Commission System: WORKING - Amount: $($statsResponse.totalCommissions)" -ForegroundColor Green
    } else {
        Write-Host "MLM Commission System: NO COMMISSIONS FOUND" -ForegroundColor Red
    }
    
    if ($statsResponse.walletCommissionTotal -eq 100) {
        Write-Host "Legacy System: UPDATED TO 100" -ForegroundColor Green
    } elseif ($statsResponse.walletCommissionTotal -eq 50) {
        Write-Host "Legacy System: STILL 50 (needs update)" -ForegroundColor Yellow
    } else {
        Write-Host "Legacy System: $($statsResponse.walletCommissionTotal)" -ForegroundColor Cyan
    }
    
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`nExpected Results:" -ForegroundColor Yellow
Write-Host "1. MLM Commission System: 100 (10 percent of 1000)" -ForegroundColor White
Write-Host "2. Legacy System (if used): 100 (updated from 50)" -ForegroundColor White
Write-Host "3. User App: Shows 100 (prioritizes MLM)" -ForegroundColor White
Write-Host "4. Admin Panel: Shows 100 (from MLM system)" -ForegroundColor White
