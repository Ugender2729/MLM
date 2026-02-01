# Fix User Tier and Level - Database Migration Script
# This script fixes existing users who don't have tier and level set

Write-Host "🔧 Fixing User Tier and Level Issues..." -ForegroundColor Yellow

# Read the SQL file
$sqlContent = Get-Content -Path "fix-user-tier-level.sql" -Raw

Write-Host "📋 SQL Script to execute:" -ForegroundColor Cyan
Write-Host $sqlContent -ForegroundColor Gray

Write-Host "`n⚠️  IMPORTANT: This script needs to be executed on your database." -ForegroundColor Red
Write-Host "You can either:" -ForegroundColor Yellow
Write-Host "1. Run this SQL directly in your database management tool" -ForegroundColor White
Write-Host "2. Use Railway CLI to execute it" -ForegroundColor White
Write-Host "3. Add it to your application startup" -ForegroundColor White

Write-Host "`n✅ The fix will:" -ForegroundColor Green
Write-Host "- Set default BRONZE tier for users with null tier" -ForegroundColor White
Write-Host "- Set default level 1 for users with null level" -ForegroundColor White
Write-Host "- Ensure all users have proper tier/level assignments" -ForegroundColor White

Write-Host "`n🎯 After running this fix, the /api/orders endpoint should work properly!" -ForegroundColor Green
