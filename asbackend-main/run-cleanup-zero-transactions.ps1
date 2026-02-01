# Run Cleanup for ₹0 Duplicate Transactions
Write-Host "🧹 Running Cleanup for ₹0 Duplicate Transactions" -ForegroundColor Cyan

Write-Host "`n📋 Steps to Execute:" -ForegroundColor Yellow

Write-Host "`n1️⃣ Go to Railway Dashboard:" -ForegroundColor White
Write-Host "   • Open https://railway.app/dashboard" -ForegroundColor Gray
Write-Host "   • Click on your 'miraculous-vision' project" -ForegroundColor Gray
Write-Host "   • Click on 'MySQL-xv4n' database service" -ForegroundColor Gray

Write-Host "`n2️⃣ Open Database Console:" -ForegroundColor White
Write-Host "   • Click 'Connect' button" -ForegroundColor Gray
Write-Host "   • Select 'Query' tab" -ForegroundColor Gray

Write-Host "`n3️⃣ Copy and Paste This SQL:" -ForegroundColor White
Write-Host "   DELETE FROM wallet_transactions WHERE amount = 0 AND type IN ('DEPOSIT', 'ORDER_PAYMENT');" -ForegroundColor Green

Write-Host "`n4️⃣ Execute and Verify:" -ForegroundColor White
Write-Host "   • Click 'Run' or 'Execute'" -ForegroundColor Gray
Write-Host "   • Check that ₹0 transactions are removed" -ForegroundColor Gray

Write-Host "`n5️⃣ Refresh Admin Dashboard:" -ForegroundColor White
Write-Host "   • Go back to your MLM admin dashboard" -ForegroundColor Gray
Write-Host "   • Refresh the Payments page" -ForegroundColor Gray
Write-Host "   • Change filter from 'Payment' to 'All Types'" -ForegroundColor Gray

Write-Host "`n✅ Expected Results:" -ForegroundColor Green
Write-Host "• Fewer ₹0 transactions in 'Payment' filter" -ForegroundColor White
Write-Host "• 'All Types' filter shows all real transactions" -ForegroundColor White
Write-Host "• Summary cards continue showing correct totals" -ForegroundColor White

Write-Host "`n🎯 This will fix your ₹0 payment display issue!" -ForegroundColor Cyan
