Write-Host "🧹 CLEANING UP USER 155 LEGACY DATA" -ForegroundColor Yellow
Write-Host "====================================" -ForegroundColor Yellow

Write-Host "`n📋 Before Cleanup:" -ForegroundColor Cyan
Write-Host "   User ID 155 has ₹50 legacy referral bonus" -ForegroundColor White
Write-Host "   This causes user app to show ₹50 instead of ₹100" -ForegroundColor White
Write-Host "   We will remove this legacy data" -ForegroundColor White

Write-Host "`n🔍 Checking current status..." -ForegroundColor Yellow

$baseUrl = "https://asmlmbackend-production.up.railway.app"
$userId = 155

try {
    $statsResponse = Invoke-RestMethod -Uri "$baseUrl/api/commissions/stats/$userId" -Method GET
    Write-Host "Current Commission Stats:" -ForegroundColor White
    Write-Host "   MLM Commissions: ₹$($statsResponse.totalCommissions)" -ForegroundColor White
    Write-Host "   Legacy Bonuses: ₹$($statsResponse.walletCommissionTotal)" -ForegroundColor White
    Write-Host "   Total Earnings: ₹$($statsResponse.totalEarnings)" -ForegroundColor White
} catch {
    Write-Host "Error checking current status: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n⚠️ IMPORTANT NOTES:" -ForegroundColor Yellow
Write-Host "1. This will remove the ₹50 legacy referral bonus for User 155" -ForegroundColor White
Write-Host "2. User 155 will show ₹0 earnings until they get MLM commissions" -ForegroundColor White
Write-Host "3. When User 155 gets MLM commissions, they will show ₹100" -ForegroundColor White
Write-Host "4. This is a database operation - make sure you have backups" -ForegroundColor White

Write-Host "`n🗃️ SQL Cleanup Script Created:" -ForegroundColor Green
Write-Host "   File: remove-user-155-legacy-data.sql" -ForegroundColor White
Write-Host "   This script will:" -ForegroundColor White
Write-Host "   - Remove REFERRAL_BONUS wallet transactions" -ForegroundColor White
Write-Host "   - Remove referral table entries" -ForegroundColor White
Write-Host "   - Reset wallet balance to 0" -ForegroundColor White

Write-Host "`n🚀 Next Steps:" -ForegroundColor Cyan
Write-Host "1. Review the SQL script: remove-user-155-legacy-data.sql" -ForegroundColor White
Write-Host "2. Execute the SQL script on your database" -ForegroundColor White
Write-Host "3. Test User 155's commission stats after cleanup" -ForegroundColor White
Write-Host "4. Verify user app shows 0 instead of 50" -ForegroundColor White
Write-Host "5. When User 155 gets new commissions, they will show 100" -ForegroundColor White

Write-Host "`n✅ Legacy Data Cleanup Ready!" -ForegroundColor Green
