Write-Host "🔍 CHECKING USER 155 LEGACY DATA" -ForegroundColor Yellow
Write-Host "=================================" -ForegroundColor Yellow

$baseUrl = "https://asmlmbackend-production.up.railway.app"
$userId = 155

Write-Host "`n📊 Checking User 155 Legacy Referral Bonus Data..." -ForegroundColor Cyan

try {
    # Check commission stats to see legacy data
    Write-Host "`n🔍 Fetching Commission Stats..." -ForegroundColor Green
    $statsResponse = Invoke-RestMethod -Uri "$baseUrl/api/commissions/stats/$userId" -Method GET -Headers @{
        "Content-Type" = "application/json"
    }
    
    Write-Host "Commission Stats for User $userId:" -ForegroundColor White
    $statsResponse | ConvertTo-Json -Depth 3 | Write-Host
    
    Write-Host "`n📈 Legacy Data Analysis:" -ForegroundColor Yellow
    Write-Host "   Total Commissions (MLM): ₹$($statsResponse.totalCommissions)" -ForegroundColor White
    Write-Host "   Wallet Commission Total (Legacy): ₹$($statsResponse.walletCommissionTotal)" -ForegroundColor White
    Write-Host "   Wallet Transaction Count: $($statsResponse.walletTransactionCount)" -ForegroundColor White
    Write-Host "   Total Earnings: ₹$($statsResponse.totalEarnings)" -ForegroundColor White
    
    if ($statsResponse.walletCommissionTotal -gt 0) {
        Write-Host "`n⚠️ LEGACY DATA FOUND:" -ForegroundColor Red
        Write-Host "   Amount: ₹$($statsResponse.walletCommissionTotal)" -ForegroundColor Red
        Write-Host "   Transactions: $($statsResponse.walletTransactionCount)" -ForegroundColor Red
        Write-Host "   This is causing the user app to show ₹50 instead of ₹100" -ForegroundColor Red
    } else {
        Write-Host "`n✅ NO LEGACY DATA FOUND" -ForegroundColor Green
    }
    
} catch {
    Write-Host "❌ Error fetching commission stats: $($_.Exception.Message)" -ForegroundColor Red
}

try {
    # Check user's wallet transactions
    Write-Host "`n🔍 Checking User's Wallet Transactions..." -ForegroundColor Green
    $walletResponse = Invoke-RestMethod -Uri "$baseUrl/api/wallet/transactions/$userId" -Method GET -Headers @{
        "Content-Type" = "application/json"
    }
    
    Write-Host "Wallet Transactions for User $userId:" -ForegroundColor White
    $walletResponse | ConvertTo-Json -Depth 3 | Write-Host
    
    # Filter for REFERRAL_BONUS transactions
    if ($walletResponse -and $walletResponse.Count -gt 0) {
        $referralBonusTransactions = $walletResponse | Where-Object { $_.type -eq "REFERRAL_BONUS" }
        
        Write-Host "`n📋 Referral Bonus Transactions:" -ForegroundColor Yellow
        if ($referralBonusTransactions -and $referralBonusTransactions.Count -gt 0) {
            foreach ($txn in $referralBonusTransactions) {
                Write-Host "   Transaction ID: $($txn.id)" -ForegroundColor White
                Write-Host "   Amount: ₹$($txn.amount)" -ForegroundColor White
                Write-Host "   Type: $($txn.type)" -ForegroundColor White
                Write-Host "   Status: $($txn.status)" -ForegroundColor White
                Write-Host "   Remark: $($txn.remark)" -ForegroundColor White
                Write-Host "   Created: $($txn.createdAt)" -ForegroundColor White
                Write-Host "   ---" -ForegroundColor Gray
            }
        } else {
            Write-Host "   No referral bonus transactions found" -ForegroundColor Green
        }
    } else {
        Write-Host "   No wallet transactions found" -ForegroundColor Yellow
    }
    
} catch {
    Write-Host "❌ Error fetching wallet transactions: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n🎯 NEXT STEPS:" -ForegroundColor Yellow
Write-Host "1. Identify the legacy referral bonus transactions" -ForegroundColor White
Write-Host "2. Create SQL script to remove legacy data" -ForegroundColor White
Write-Host "3. Update commission stats to show 0 for legacy data" -ForegroundColor White
Write-Host "4. Verify user app shows correct amounts" -ForegroundColor White
