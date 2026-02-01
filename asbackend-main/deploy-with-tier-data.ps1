# Deploy Backend with Tier Management Data
Write-Host "🚀 Deploying Backend with Tier Management Data..." -ForegroundColor Green

# Build the project
Write-Host "📦 Building project..." -ForegroundColor Yellow
./mvnw clean package -DskipTests

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ Build successful!" -ForegroundColor Green
    
    # Deploy to Railway
    Write-Host "🚀 Deploying to Railway..." -ForegroundColor Yellow
    railway up
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ Deployment successful!" -ForegroundColor Green
        Write-Host ""
        Write-Host "🎉 Tier Management System is now live with real data!" -ForegroundColor Cyan
        Write-Host ""
        Write-Host "📊 Expected Tier Structure:" -ForegroundColor White
        Write-Host "  🥉 BRONZE Tier:" -ForegroundColor Yellow
        Write-Host "    - Level 1: 50 referrals → Earbuds" -ForegroundColor Gray
        Write-Host "    - Level 2: 100 referrals → Watch" -ForegroundColor Gray
        Write-Host "    - Level 3: 250 referrals → Tab" -ForegroundColor Gray
        Write-Host "    - Level 4: 600 referrals → Smart Watch" -ForegroundColor Gray
        Write-Host ""
        Write-Host "  🥈 SILVER Tier:" -ForegroundColor Yellow
        Write-Host "    - Level 1: 1300 referrals → Camera" -ForegroundColor Gray
        Write-Host "    - Level 2: 4000 referrals → Royal Enfield" -ForegroundColor Gray
        Write-Host "    - Level 3: 10000 referrals → Mac Book" -ForegroundColor Gray
        Write-Host ""
        Write-Host "  🥇 GOLD Tier:" -ForegroundColor Yellow
        Write-Host "    - Level 1: 80000 referrals → 2 BHK Flat" -ForegroundColor Gray
        Write-Host "    - Level 2: 300000 referrals → 1.5 Crore" -ForegroundColor Gray
        Write-Host ""
        Write-Host "🔗 Test the API endpoints:" -ForegroundColor White
        Write-Host "  - GET /api/admin/tier-management/structure" -ForegroundColor Gray
        Write-Host "  - GET /api/test/tier/data" -ForegroundColor Gray
        Write-Host "  - GET /api/test/tier/structure-formatted" -ForegroundColor Gray
        Write-Host ""
        Write-Host "🌐 Admin Panel: https://asmlm-production.up.railway.app/tier-management" -ForegroundColor Cyan
    } else {
        Write-Host "❌ Deployment failed!" -ForegroundColor Red
    }
} else {
    Write-Host "❌ Build failed!" -ForegroundColor Red
}
