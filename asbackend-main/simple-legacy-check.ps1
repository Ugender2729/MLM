Write-Host "Checking User 155 Legacy Data..." -ForegroundColor Green

$baseUrl = "https://asmlmbackend-production.up.railway.app"
$userId = 155

try {
    Write-Host "Fetching Commission Stats..." -ForegroundColor Yellow
    $statsResponse = Invoke-RestMethod -Uri "$baseUrl/api/commissions/stats/$userId" -Method GET
    Write-Host "Commission Stats: $($statsResponse | ConvertTo-Json)" -ForegroundColor White
    
    Write-Host "`nLegacy Data Analysis:" -ForegroundColor Yellow
    Write-Host "Total Commissions (MLM): $($statsResponse.totalCommissions)" -ForegroundColor White
    Write-Host "Wallet Commission Total (Legacy): $($statsResponse.walletCommissionTotal)" -ForegroundColor White
    Write-Host "Wallet Transaction Count: $($statsResponse.walletTransactionCount)" -ForegroundColor White
    Write-Host "Total Earnings: $($statsResponse.totalEarnings)" -ForegroundColor White
    
    if ($statsResponse.walletCommissionTotal -gt 0) {
        Write-Host "`nLEGACY DATA FOUND:" -ForegroundColor Red
        Write-Host "Amount: $($statsResponse.walletCommissionTotal)" -ForegroundColor Red
        Write-Host "Transactions: $($statsResponse.walletTransactionCount)" -ForegroundColor Red
        Write-Host "This is causing the user app to show 50 instead of 100" -ForegroundColor Red
    } else {
        Write-Host "`nNO LEGACY DATA FOUND" -ForegroundColor Green
    }
    
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}
