# Deploy Live Razorpay Configuration
Write-Host "🚀 Deploying Live Razorpay Configuration..." -ForegroundColor Green

# Add changes to git
Write-Host "📝 Adding changes to git..." -ForegroundColor Yellow
git add src/main/resources/application.properties

# Commit changes
Write-Host "💾 Committing changes..." -ForegroundColor Yellow
git commit -m "Configure Razorpay with LIVE keys for production payments"

# Push to Railway
Write-Host "🚀 Pushing to Railway..." -ForegroundColor Yellow
git push origin main

Write-Host "✅ Live Razorpay configuration deployed!" -ForegroundColor Green
Write-Host "🔑 Using LIVE keys: rzp_live_AEcWKhM01jAKqu" -ForegroundColor Cyan
Write-Host "💰 Ready for REAL payments!" -ForegroundColor Red
