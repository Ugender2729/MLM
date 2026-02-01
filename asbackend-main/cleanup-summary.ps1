Write-Host "CLEANING UP USER 155 LEGACY DATA" -ForegroundColor Yellow

Write-Host "`nBefore Cleanup:" -ForegroundColor Cyan
Write-Host "User ID 155 has 50 legacy referral bonus" -ForegroundColor White
Write-Host "This causes user app to show 50 instead of 100" -ForegroundColor White

Write-Host "`nSQL Cleanup Script Created:" -ForegroundColor Green
Write-Host "File: remove-user-155-legacy-data.sql" -ForegroundColor White
Write-Host "This script will:" -ForegroundColor White
Write-Host "- Remove REFERRAL_BONUS wallet transactions" -ForegroundColor White
Write-Host "- Remove referral table entries" -ForegroundColor White
Write-Host "- Reset wallet balance to 0" -ForegroundColor White

Write-Host "`nNext Steps:" -ForegroundColor Cyan
Write-Host "1. Review the SQL script" -ForegroundColor White
Write-Host "2. Execute the SQL script on your database" -ForegroundColor White
Write-Host "3. Test User 155 commission stats after cleanup" -ForegroundColor White
Write-Host "4. Verify user app shows 0 instead of 50" -ForegroundColor White

Write-Host "`nLegacy Data Cleanup Ready!" -ForegroundColor Green
