# PowerShell script to update Razorpay configuration

Write-Host "🔧 Updating Razorpay Configuration..." -ForegroundColor Green

# Check if we're in the right directory
if (-not (Test-Path "src/main/resources/application.properties")) {
    Write-Host "❌ Error: application.properties not found. Please run this script from the asbackend directory." -ForegroundColor Red
    exit 1
}

Write-Host "📝 Current Razorpay configuration:" -ForegroundColor Yellow
Get-Content "src/main/resources/application.properties" | Select-String "razorpay"

Write-Host "`n🔑 Please update the Razorpay secret key in the following files:" -ForegroundColor Yellow
Write-Host "1. src/main/resources/application.properties" -ForegroundColor Cyan
Write-Host "2. src/main/resources/application-railway.properties" -ForegroundColor Cyan

Write-Host "`n📋 Steps to fix:" -ForegroundColor Yellow
Write-Host "1. Replace 'test_secret_key_here' with your actual Razorpay test secret key" -ForegroundColor White
Write-Host "2. Set environment variables in Railway dashboard:" -ForegroundColor White
Write-Host "   RAZORPAY_KEY_ID=rzp_test_1DP5mmOlF5G5ag" -ForegroundColor Cyan
Write-Host "   RAZORPAY_KEY_SECRET=your_actual_test_secret_key" -ForegroundColor Cyan

Write-Host "`n🚀 After updating, deploy the changes:" -ForegroundColor Yellow
Write-Host "1. Commit and push to GitHub (if auto-deploy is enabled)" -ForegroundColor White
Write-Host "2. Or run: ./mvnw clean package -DskipTests && railway up" -ForegroundColor White

Write-Host "`n✅ The authentication error should be resolved after updating the secret key!" -ForegroundColor Green
