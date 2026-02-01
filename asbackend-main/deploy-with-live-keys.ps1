# PowerShell script to deploy with live Razorpay keys

Write-Host "🚀 Deploying with Live Razorpay Keys..." -ForegroundColor Green

# Check if we're in the right directory
if (-not (Test-Path "pom.xml")) {
    Write-Host "❌ Error: pom.xml not found. Please run this script from the asbackend directory." -ForegroundColor Red
    exit 1
}

Write-Host "🔑 Razorpay Live Keys Configured:" -ForegroundColor Yellow
Write-Host "   Key ID: rzp_live_AEcWKhM01jAKqu" -ForegroundColor Cyan
Write-Host "   Key Secret: N89cllTVPqHC6CzDCXHlZhxM" -ForegroundColor Cyan

Write-Host "`n📦 Building the project..." -ForegroundColor Yellow
./mvnw clean package -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Build failed!" -ForegroundColor Red
    exit 1
}

Write-Host "✅ Build successful!" -ForegroundColor Green

Write-Host "`n🚀 Deploying to Railway..." -ForegroundColor Yellow

# Check if Railway CLI is installed
if (Get-Command railway -ErrorAction SilentlyContinue) {
    Write-Host "📡 Using Railway CLI..." -ForegroundColor Blue
    railway up
} else {
    Write-Host "⚠️  Railway CLI not found. Please deploy manually:" -ForegroundColor Yellow
    Write-Host "   1. Push changes to GitHub (if auto-deploy enabled)" -ForegroundColor Cyan
    Write-Host "   2. Or install Railway CLI: npm install -g @railway/cli" -ForegroundColor Cyan
    Write-Host "   3. Then run: railway up" -ForegroundColor Cyan
}

Write-Host "`n🎉 Deployment completed!" -ForegroundColor Green

Write-Host "`n📋 IMPORTANT: Set these environment variables in Railway dashboard:" -ForegroundColor Yellow
Write-Host "   RAZORPAY_KEY_ID=rzp_live_AEcWKhM01jAKqu" -ForegroundColor Cyan
Write-Host "   RAZORPAY_KEY_SECRET=N89cllTVPqHC6CzDCXHlZhxM" -ForegroundColor Cyan

Write-Host "`n⚠️  WARNING: You are now using LIVE Razorpay keys!" -ForegroundColor Red
Write-Host "   - Real payments will be processed" -ForegroundColor Red
Write-Host "   - Make sure your Razorpay account is production-ready" -ForegroundColor Red
Write-Host "   - Test thoroughly before going live" -ForegroundColor Red

Write-Host "`n🧪 Test the deployment:" -ForegroundColor Yellow
Write-Host "   curl -X POST 'https://asmlmbackend-production.up.railway.app/api/payments/create-activation-order?userId=1'" -ForegroundColor Cyan

Write-Host "`n✅ Your Razorpay integration should now work with live keys!" -ForegroundColor Green
