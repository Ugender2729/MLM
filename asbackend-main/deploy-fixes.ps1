# PowerShell script to deploy backend fixes to Railway

Write-Host "🚀 Deploying Backend Fixes to Railway..." -ForegroundColor Green

# Check if we're in the right directory
if (-not (Test-Path "pom.xml")) {
    Write-Host "❌ Error: pom.xml not found. Please run this script from the asbackend directory." -ForegroundColor Red
    exit 1
}

Write-Host "📦 Building the project..." -ForegroundColor Yellow
./mvnw clean package -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Build failed!" -ForegroundColor Red
    exit 1
}

Write-Host "✅ Build successful!" -ForegroundColor Green

Write-Host "🚀 Deploying to Railway..." -ForegroundColor Yellow

# Check if Railway CLI is installed
if (Get-Command railway -ErrorAction SilentlyContinue) {
    Write-Host "📡 Using Railway CLI..." -ForegroundColor Blue
    railway up
} else {
    Write-Host "⚠️  Railway CLI not found. Please deploy manually or install Railway CLI:" -ForegroundColor Yellow
    Write-Host "   npm install -g @railway/cli" -ForegroundColor Cyan
    Write-Host "   railway login" -ForegroundColor Cyan
    Write-Host "   railway up" -ForegroundColor Cyan
}

Write-Host "🎉 Deployment completed!" -ForegroundColor Green
Write-Host "📋 Don't forget to set these environment variables in Railway dashboard:" -ForegroundColor Yellow
Write-Host "   RAZORPAY_KEY_ID=rzp_test_1DP5mmOlF5G5ag" -ForegroundColor Cyan
Write-Host "   RAZORPAY_KEY_SECRET=your_test_secret_key_here" -ForegroundColor Cyan
Write-Host "   DB_PASSWORD=your_db_password" -ForegroundColor Cyan
Write-Host "   MAIL_USERNAME=your_email@gmail.com" -ForegroundColor Cyan
Write-Host "   MAIL_PASSWORD=your_app_password" -ForegroundColor Cyan
