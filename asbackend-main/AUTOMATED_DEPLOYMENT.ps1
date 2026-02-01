# Automated Railway Deployment Script for MLM Backend
# This script will handle the complete deployment process

Write-Host "🚀 Automated Railway Deployment for MLM Backend" -ForegroundColor Cyan
Write-Host "=============================================" -ForegroundColor Cyan
Write-Host ""

# Function to check if Railway CLI is installed
function Test-RailwayCLI {
    try {
        railway --version | Out-Null
        return $true
    } catch {
        return $false
    }
}

# Function to check if user is logged in
function Test-RailwayLogin {
    try {
        railway whoami | Out-Null
        return $true
    } catch {
        return $false
    }
}

# Check Railway CLI installation
if (-not (Test-RailwayCLI)) {
    Write-Host "❌ Railway CLI not found. Installing..." -ForegroundColor Red
    Write-Host "Please run: npm install -g @railway/cli" -ForegroundColor Yellow
    Write-Host "Then run this script again." -ForegroundColor Yellow
    exit 1
}

Write-Host "✅ Railway CLI found" -ForegroundColor Green

# Check if user is logged in
if (-not (Test-RailwayLogin)) {
    Write-Host "❌ Not logged in to Railway CLI" -ForegroundColor Red
    Write-Host "Please run: railway login" -ForegroundColor Yellow
    Write-Host "Then run this script again." -ForegroundColor Yellow
    exit 1
}

Write-Host "✅ Logged in to Railway CLI" -ForegroundColor Green
Write-Host ""

# Step 1: Link to project
Write-Host "🔗 Step 1: Linking to Railway project..." -ForegroundColor Yellow
Write-Host "Please select your 'miraculous-vision' project when prompted" -ForegroundColor White

try {
    railway link
    Write-Host "✅ Project linked successfully" -ForegroundColor Green
} catch {
    Write-Host "❌ Failed to link project" -ForegroundColor Red
    Write-Host "Please manually run: railway link" -ForegroundColor Yellow
    exit 1
}

Write-Host ""

# Step 2: Create services
Write-Host "🏗️  Step 2: Creating services..." -ForegroundColor Yellow

# Create backend service from GitHub
Write-Host "Creating backend service from GitHub..." -ForegroundColor White
try {
    railway add --template github --repo Sony-mol/asbackend --name mlm-backend
    Write-Host "✅ Backend service created" -ForegroundColor Green
} catch {
    Write-Host "⚠️  Backend service creation failed. You may need to create it manually in the dashboard." -ForegroundColor Yellow
}

# Create MySQL database
Write-Host "Creating MySQL database..." -ForegroundColor White
try {
    railway add mysql --name mlm-database
    Write-Host "✅ MySQL database created" -ForegroundColor Green
} catch {
    Write-Host "⚠️  Database creation failed. You may need to create it manually in the dashboard." -ForegroundColor Yellow
}

Write-Host ""

# Step 3: Set environment variables
Write-Host "⚙️  Step 3: Setting environment variables..." -ForegroundColor Yellow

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

foreach ($key in $envVars.Keys) {
    $value = $envVars[$key]
    try {
        railway variables --set "$key=$value" --service mlm-backend
        Write-Host "✅ Set $key" -ForegroundColor Green
    } catch {
        Write-Host "❌ Failed to set $key" -ForegroundColor Red
    }
}

Write-Host ""

# Step 4: Deploy
Write-Host "🚀 Step 4: Deploying application..." -ForegroundColor Yellow
try {
    railway up --service mlm-backend
    Write-Host "✅ Deployment initiated" -ForegroundColor Green
} catch {
    Write-Host "❌ Deployment failed" -ForegroundColor Red
    Write-Host "Please check the Railway dashboard for details" -ForegroundColor Yellow
}

Write-Host ""

# Step 5: Get service URL
Write-Host "🌐 Step 5: Getting service URL..." -ForegroundColor Yellow
try {
    $serviceUrl = railway domain --service mlm-backend
    if ($serviceUrl) {
        Write-Host "✅ Service URL: $serviceUrl" -ForegroundColor Green
        Write-Host ""
        Write-Host "📝 Test these endpoints:" -ForegroundColor Blue
        Write-Host "Health Check: $serviceUrl/health" -ForegroundColor White
        Write-Host "Swagger UI: $serviceUrl/swagger-ui.html" -ForegroundColor White
        Write-Host "API Docs: $serviceUrl/api-docs" -ForegroundColor White
        Write-Host "Products API: $serviceUrl/api/products" -ForegroundColor White
    } else {
        Write-Host "⚠️  Service URL not available yet. Check Railway dashboard." -ForegroundColor Yellow
    }
} catch {
    Write-Host "⚠️  Could not get service URL" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "🎉 Deployment process completed!" -ForegroundColor Green
Write-Host ""
Write-Host "📋 Next Steps:" -ForegroundColor Blue
Write-Host "1. Check Railway dashboard for deployment status" -ForegroundColor White
Write-Host "2. Monitor build logs for any issues" -ForegroundColor White
Write-Host "3. Test the endpoints once deployment is complete" -ForegroundColor White
Write-Host "4. Connect database to backend service if not done automatically" -ForegroundColor White
Write-Host ""
Write-Host "🔧 Troubleshooting:" -ForegroundColor Yellow
Write-Host "- Check logs: railway logs --service mlm-backend" -ForegroundColor White
Write-Host "- Check status: railway status" -ForegroundColor White
Write-Host "- Restart service: railway restart --service mlm-backend" -ForegroundColor White
Write-Host ""
Write-Host "✅ Your MLM backend deployment is in progress!" -ForegroundColor Green
