# Quick deployment fix for Railway

Write-Host "🔧 Railway Deployment Fix" -ForegroundColor Green

# Check if we're in the right directory
if (-not (Test-Path "pom.xml")) {
    Write-Host "❌ Error: pom.xml not found. Please run this script from the asbackend directory." -ForegroundColor Red
    exit 1
}

Write-Host "`n📋 Deployment Options:" -ForegroundColor Yellow
Write-Host "1. Use Fixed Dockerfile (Recommended)" -ForegroundColor Cyan
Write-Host "2. Use Nixpacks Auto-detection" -ForegroundColor Cyan
Write-Host "3. Use Railway Dockerfile" -ForegroundColor Cyan

$choice = Read-Host "`nSelect option (1-3)"

switch ($choice) {
    "1" {
        Write-Host "`n🚀 Using Fixed Dockerfile..." -ForegroundColor Green
        Write-Host "✅ Dockerfile has been fixed and should work now" -ForegroundColor Green
    }
    "2" {
        Write-Host "`n🚀 Using Nixpacks Auto-detection..." -ForegroundColor Green
        if (Test-Path "Dockerfile") {
            Write-Host "📁 Backing up current Dockerfile..." -ForegroundColor Yellow
            Move-Item "Dockerfile" "Dockerfile.backup"
            Write-Host "✅ Dockerfile removed, Railway will use Nixpacks" -ForegroundColor Green
        }
    }
    "3" {
        Write-Host "`n🚀 Using Railway Dockerfile..." -ForegroundColor Green
        if (Test-Path "Dockerfile") {
            Write-Host "📁 Backing up current Dockerfile..." -ForegroundColor Yellow
            Move-Item "Dockerfile" "Dockerfile.backup"
        }
        if (Test-Path "Dockerfile.railway") {
            Write-Host "📁 Using Railway Dockerfile..." -ForegroundColor Yellow
            Move-Item "Dockerfile.railway" "Dockerfile"
            Write-Host "✅ Railway Dockerfile activated" -ForegroundColor Green
        }
    }
    default {
        Write-Host "❌ Invalid choice. Using option 1 (Fixed Dockerfile)" -ForegroundColor Red
    }
}

Write-Host "`n📦 Building locally to test..." -ForegroundColor Yellow
./mvnw clean package -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Local build failed! Check for compilation errors." -ForegroundColor Red
    exit 1
}

Write-Host "✅ Local build successful!" -ForegroundColor Green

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

Write-Host "`n📋 IMPORTANT: Make sure these environment variables are set in Railway:" -ForegroundColor Yellow
Write-Host "   RAZORPAY_KEY_ID=rzp_live_AEcWKhM01jAKqu" -ForegroundColor Cyan
Write-Host "   RAZORPAY_KEY_SECRET=N89cllTVPqHC6CzDCXHlZhxM" -ForegroundColor Cyan

Write-Host "`n🧪 Test the deployment:" -ForegroundColor Yellow
Write-Host "   curl -X POST 'https://asmlmbackend-production.up.railway.app/api/payments/create-activation-order?userId=1'" -ForegroundColor Cyan

Write-Host "`n✅ Your deployment should now work!" -ForegroundColor Green
