# Simple Railway Deployment Script for MLM Backend
Write-Host "🚀 Setting up Railway Environment Variables for MLM Backend" -ForegroundColor Green
Write-Host "=========================================================" -ForegroundColor Green
Write-Host ""

# Check if Railway CLI is installed
try {
    railway --version | Out-Null
    Write-Host "✅ Railway CLI found" -ForegroundColor Green
} catch {
    Write-Host "❌ Railway CLI not found. Please install it first:" -ForegroundColor Red
    Write-Host "npm install -g @railway/cli" -ForegroundColor Yellow
    Write-Host "railway login" -ForegroundColor Yellow
    exit 1
}

Write-Host ""
Write-Host "⚙️  Setting up Environment Variables..." -ForegroundColor Yellow

# Set environment variables
$variables = @(
    "JWT_SECRET=MySuperSecretKeyForJwtTokenGeneration123456789",
    "JWT_EXPIRATION=3600000",
    "SENDGRID_API_KEY=YOUR_SENDGRID_API_KEY",
    "MAIL_HOST=smtp.gmail.com",
    "MAIL_PORT=587",
    "MAIL_USERNAME=rahulmekala22@gmail.com",
    "MAIL_PASSWORD=xulx wktg qvvu kbfm",
    "SPRING_PROFILES_ACTIVE=railway",
    "PORT=8080"
)

foreach ($var in $variables) {
    $key = $var.Split('=')[0]
    $value = $var.Substring($key.Length + 1)
    try {
        railway variables set "$key=$value" --service mlm-backend
        Write-Host "✅ Set $key" -ForegroundColor Green
    } catch {
        Write-Host "❌ Failed to set $key" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "✅ Environment variables setup complete!" -ForegroundColor Green
Write-Host ""
Write-Host "📋 Next Steps:" -ForegroundColor Blue
Write-Host "1. Go to Railway Dashboard: https://railway.app/dashboard" -ForegroundColor White
Write-Host "2. Select project: miraculous-vision" -ForegroundColor White
Write-Host "3. Add GitHub service: Sony-mol/asbackend" -ForegroundColor White
Write-Host "4. Add MySQL database service" -ForegroundColor White
Write-Host "5. Connect database to backend service" -ForegroundColor White
Write-Host ""
Write-Host "🎉 Your MLM backend is ready for deployment!" -ForegroundColor Green
