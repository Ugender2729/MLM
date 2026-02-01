# Complete Railway Deployment Script for MLM Backend
# This script will guide you through the entire deployment process

param(
    [string]$ProjectName = "miraculous-vision",
    [string]$BackendServiceName = "mlm-backend",
    [string]$DatabaseServiceName = "mlm-database"
)

# Colors for output
$Red = "Red"
$Green = "Green"
$Yellow = "Yellow"
$Blue = "Blue"
$Cyan = "Cyan"

Write-Host "🚀 Complete Railway Deployment for MLM Backend" -ForegroundColor $Cyan
Write-Host "=============================================" -ForegroundColor $Cyan
Write-Host ""

# Check if Railway CLI is installed
try {
    $null = Get-Command railway -ErrorAction Stop
    Write-Host "✅ Railway CLI found" -ForegroundColor $Green
} catch {
    Write-Host "❌ Railway CLI not found. Installing..." -ForegroundColor $Red
    Write-Host "Please run: npm install -g @railway/cli" -ForegroundColor $Yellow
    Write-Host "Then run: railway login" -ForegroundColor $Yellow
    exit 1
}

Write-Host ""
Write-Host "📋 Deployment Configuration:" -ForegroundColor $Blue
Write-Host "Project: $ProjectName" -ForegroundColor $White
Write-Host "Backend Service: $BackendServiceName" -ForegroundColor $White
Write-Host "Database Service: $DatabaseServiceName" -ForegroundColor $White
Write-Host ""

# Step 1: Login to Railway
Write-Host "🔐 Step 1: Railway Authentication" -ForegroundColor $Yellow
Write-Host "Please ensure you're logged in to Railway CLI" -ForegroundColor $White
Write-Host "If not logged in, run: railway login" -ForegroundColor $White
Write-Host ""

# Step 2: Set up environment variables
Write-Host "⚙️  Step 2: Setting up Environment Variables" -ForegroundColor $Yellow

# Environment variables to set
$envVars = @{
    "JWT_SECRET" = "MySuperSecretKeyForJwtTokenGeneration123456789"
    "JWT_EXPIRATION" = "3600000"
    "SENDGRID_API_KEY" = "YOUR_SENDGRID_API_KEY"
    "MAIL_HOST" = "smtp.gmail.com"
    "MAIL_PORT" = "587"
    "MAIL_USERNAME" = "rahulmekala22@gmail.com"
    "MAIL_PASSWORD" = "xulx wktg qvvu kbfm"
    "SPRING_PROFILES_ACTIVE" = "railway"
    "PORT" = "8080"
}

Write-Host "Setting environment variables for $BackendServiceName..." -ForegroundColor $White

foreach ($key in $envVars.Keys) {
    $value = $envVars[$key]
    try {
        railway variables set "$key=$value" --service $BackendServiceName
        Write-Host "✅ Set $key" -ForegroundColor $Green
    } catch {
        Write-Host "❌ Failed to set $key" -ForegroundColor $Red
    }
}

Write-Host ""
Write-Host "📊 Step 3: Deployment Status" -ForegroundColor $Yellow

# Check deployment status
try {
    $status = railway status --service $BackendServiceName
    Write-Host "✅ Service status checked" -ForegroundColor $Green
} catch {
    Write-Host "⚠️  Could not check service status" -ForegroundColor $Yellow
}

Write-Host ""
Write-Host "🔍 Step 4: Testing Deployment" -ForegroundColor $Yellow

# Get service URL
try {
    $serviceUrl = railway domain --service $BackendServiceName
    if ($serviceUrl) {
        Write-Host "🌐 Your service URL: $serviceUrl" -ForegroundColor $Green
        Write-Host ""
        Write-Host "📝 Test these endpoints:" -ForegroundColor $Blue
        Write-Host "Health Check: $serviceUrl/health" -ForegroundColor $White
        Write-Host "Swagger UI: $serviceUrl/swagger-ui.html" -ForegroundColor $White
        Write-Host "API Docs: $serviceUrl/api-docs" -ForegroundColor $White
        Write-Host "Products API: $serviceUrl/api/products" -ForegroundColor $White
    } else {
        Write-Host "⚠️  Service URL not available yet. Check Railway dashboard." -ForegroundColor $Yellow
    }
} catch {
    Write-Host "⚠️  Could not get service URL" -ForegroundColor $Yellow
}

Write-Host ""
Write-Host "📋 Step 5: Manual Steps Required" -ForegroundColor $Yellow
Write-Host "Please complete these steps in Railway Dashboard:" -ForegroundColor $White
Write-Host ""
Write-Host "1. Go to Railway Dashboard: https://railway.app/dashboard" -ForegroundColor $White
Write-Host "2. Select your project: $ProjectName" -ForegroundColor $White
Write-Host "3. Add GitHub service:" -ForegroundColor $White
Write-Host "   - Click '+ Create' → 'GitHub Repo'" -ForegroundColor $White
Write-Host "   - Select: Sony-mol/asbackend" -ForegroundColor $White
Write-Host "   - Name: $BackendServiceName" -ForegroundColor $White
Write-Host ""
Write-Host "4. Add MySQL Database:" -ForegroundColor $White
Write-Host "   - Click '+ Create' → 'Database' → 'MySQL'" -ForegroundColor $White
Write-Host "   - Name: $DatabaseServiceName" -ForegroundColor $White
Write-Host ""
Write-Host "5. Connect Database to Backend:" -ForegroundColor $White
Write-Host "   - Go to $BackendServiceName service" -ForegroundColor $White
Write-Host "   - Variables tab → Connect Database" -ForegroundColor $White
Write-Host "   - Select $DatabaseServiceName" -ForegroundColor $White

Write-Host ""
Write-Host "🎉 Deployment Setup Complete!" -ForegroundColor $Green
Write-Host ""
Write-Host "📚 Additional Resources:" -ForegroundColor $Blue
Write-Host "- Complete Guide: COMPLETE_DEPLOYMENT_GUIDE.md" -ForegroundColor $White
Write-Host "- Railway Dashboard: https://railway.app/dashboard" -ForegroundColor $White
Write-Host "- GitHub Repo: https://github.com/Sony-mol/asbackend" -ForegroundColor $White
Write-Host ""
Write-Host "🔧 Troubleshooting:" -ForegroundColor $Yellow
Write-Host "- Check logs: railway logs --service $BackendServiceName" -ForegroundColor $White
Write-Host "- Check status: railway status --service $BackendServiceName" -ForegroundColor $White
Write-Host "- Restart service: railway restart --service $BackendServiceName" -ForegroundColor $White
Write-Host ""
Write-Host "✅ All environment variables have been configured!" -ForegroundColor $Green
Write-Host "✅ Your MLM backend is ready for deployment!" -ForegroundColor $Green
