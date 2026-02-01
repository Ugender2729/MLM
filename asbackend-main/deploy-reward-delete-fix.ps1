# PowerShell script to deploy the reward delete functionality fix

Write-Host "🚀 Deploying Reward Delete Fix..." -ForegroundColor Green
Write-Host ""

Write-Host "📋 What's being fixed:" -ForegroundColor Cyan
Write-Host "• Added proper error handling to reward delete endpoint" -ForegroundColor White
Write-Host "• Improved delete service with existence checks" -ForegroundColor White
Write-Host "• Added foreign key constraint handling" -ForegroundColor White
Write-Host "• Enhanced logging for debugging" -ForegroundColor White
Write-Host ""

# Check if Railway CLI is available
try {
    $railwayVersion = railway --version
    Write-Host "✅ Railway CLI found" -ForegroundColor Green
} catch {
    Write-Host "❌ Railway CLI not found. Please install it or deploy manually." -ForegroundColor Red
    Write-Host "Download from: https://docs.railway.app/develop/cli" -ForegroundColor Blue
    exit 1
}

# Deploy to Railway
Write-Host "🚀 Deploying to Railway..." -ForegroundColor Yellow
railway up --detach

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ Backend deployed successfully!" -ForegroundColor Green
    Write-Host ""
    Write-Host "🎯 Fix Summary:" -ForegroundColor Cyan
    Write-Host "✅ Reward delete endpoint now has proper error handling" -ForegroundColor Green
    Write-Host "✅ Checks if reward exists before deletion" -ForegroundColor Green
    Write-Host "✅ Handles foreign key constraint violations gracefully" -ForegroundColor Green
    Write-Host "✅ Provides clear error messages to admin panel" -ForegroundColor Green
    Write-Host "✅ Enhanced logging for debugging" -ForegroundColor Green
    
    Write-Host ""
    Write-Host "📋 Next Steps:" -ForegroundColor Cyan
    Write-Host "1. Test deleting rewards in admin panel" -ForegroundColor White
    Write-Host "2. Check console for proper error messages (if any)" -ForegroundColor White
    Write-Host "3. Verify rewards with foreign key references show proper errors" -ForegroundColor White
    Write-Host "4. Test adding new rewards with referral requirements" -ForegroundColor White
} else {
    Write-Host "❌ Railway deployment failed!" -ForegroundColor Red
    Write-Host "Please check Railway logs and try again." -ForegroundColor Red
}

Write-Host ""
Write-Host "🔗 Backend URL: https://asmlmbackend-production.up.railway.app" -ForegroundColor Blue
Write-Host "🔗 Admin Panel: https://asmlm-production.up.railway.app/rewards" -ForegroundColor Blue
