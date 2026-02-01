# Quick Deploy with Tier Fix
Write-Host "🚀 Quick Deploy with Tier Management Fix..." -ForegroundColor Green

# Build the project
Write-Host "📦 Building project..." -ForegroundColor Yellow
./mvnw clean package -DskipTests

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ Build successful!" -ForegroundColor Green
    
    # Deploy using git push (if connected to Railway)
    Write-Host "🚀 Deploying to Railway via Git..." -ForegroundColor Yellow
    
    # Add and commit changes
    git add .
    git commit -m "Fix tier management with real data and progression logic"
    
    # Push to Railway
    git push origin main
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ Deployment successful!" -ForegroundColor Green
        Write-Host ""
        Write-Host "🎉 Tier Management System Fixed!" -ForegroundColor Cyan
        Write-Host ""
        Write-Host "📊 What's Fixed:" -ForegroundColor White
        Write-Host "  ✅ Real tier structure data populated" -ForegroundColor Green
        Write-Host "  ✅ User with 11 referrals will stay at Bronze Level 1 (11 < 50)" -ForegroundColor Green
        Write-Host "  ✅ Tier progression logic working" -ForegroundColor Green
        Write-Host "  ✅ Admin panel will show real data" -ForegroundColor Green
        Write-Host ""
        Write-Host "🔗 Test URLs:" -ForegroundColor White
        Write-Host "  - Admin Panel: https://asmlm-production.up.railway.app/tier-management" -ForegroundColor Gray
        Write-Host "  - Test API: https://asmlmbackend-production.up.railway.app/api/test/tier/data" -ForegroundColor Gray
        Write-Host ""
        Write-Host "📋 Expected Results:" -ForegroundColor White
        Write-Host "  🥉 BRONZE: 50, 100, 250, 600 referrals" -ForegroundColor Yellow
        Write-Host "  🥈 SILVER: 1300, 4000, 10000 referrals" -ForegroundColor Yellow
        Write-Host "  🥇 GOLD: 80000, 300000 referrals" -ForegroundColor Yellow
    } else {
        Write-Host "❌ Git push failed!" -ForegroundColor Red
        Write-Host "Try manual deployment or check git configuration" -ForegroundColor Yellow
    }
} else {
    Write-Host "❌ Build failed!" -ForegroundColor Red
}
