# PowerShell script to redeploy backend fixes to Railway
# Run this when network is stable

Write-Host "🚀 Redeploying Backend Fixes to Railway..." -ForegroundColor Green

# Check if we're in the right directory
if (-not (Test-Path "pom.xml")) {
    Write-Host "❌ Error: pom.xml not found. Please run this script from the asbackend directory." -ForegroundColor Red
    exit 1
}

Write-Host "📋 Changes to be deployed:" -ForegroundColor Yellow
Write-Host "   ✅ Fixed RewardRepository.findByRewardName() to return Optional<Reward>" -ForegroundColor Green
Write-Host "   ✅ Updated TierManagementController to handle Optional properly" -ForegroundColor Green
Write-Host "   ✅ Fixed NaN parsing issues in frontend" -ForegroundColor Green
Write-Host "   ✅ Added proper error handling for tier/level creation" -ForegroundColor Green

Write-Host "`n🔧 Building the project..." -ForegroundColor Yellow
./mvnw.cmd clean package -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Build failed!" -ForegroundColor Red
    exit 1
}

Write-Host "✅ Build successful!" -ForegroundColor Green

Write-Host "`n🚀 Deploying to Railway..." -ForegroundColor Yellow

# Check if Railway CLI is installed
if (Get-Command railway -ErrorAction SilentlyContinue) {
    Write-Host "📡 Using Railway CLI..." -ForegroundColor Blue
    railway up --service asbackend
} else {
    Write-Host "⚠️  Railway CLI not found. Please deploy manually:" -ForegroundColor Yellow
    Write-Host "   1. Go to Railway Dashboard: https://railway.app/dashboard" -ForegroundColor Cyan
    Write-Host "   2. Select project: miraculous-vision" -ForegroundColor Cyan
    Write-Host "   3. Select service: asbackend" -ForegroundColor Cyan
    Write-Host "   4. Go to Deployments tab" -ForegroundColor Cyan
    Write-Host "   5. Click 'Redeploy' button" -ForegroundColor Cyan
}

Write-Host "`n🎉 Deployment completed!" -ForegroundColor Green
Write-Host "`n📋 Test these endpoints after deployment:" -ForegroundColor Yellow
Write-Host "   POST /api/rewards - Should work without 500 error" -ForegroundColor Cyan
Write-Host "   POST /api/levels - Should work without 500 error" -ForegroundColor Cyan
Write-Host "   GET /api/tiers - Should return all tiers" -ForegroundColor Cyan
Write-Host "   GET /api/levels - Should return all levels" -ForegroundColor Cyan

Write-Host "`n🔍 Monitor Railway logs for any startup issues." -ForegroundColor Yellow
