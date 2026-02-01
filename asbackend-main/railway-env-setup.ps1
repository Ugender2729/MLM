# Railway Environment Variables Setup Script (PowerShell)
# This script helps you set up all required environment variables for your MLM backend

Write-Host "🚀 Railway MLM Backend Environment Setup" -ForegroundColor Blue
Write-Host "========================================" -ForegroundColor Blue

# Check if Railway CLI is installed
try {
    $null = Get-Command railway -ErrorAction Stop
    Write-Host "✅ Railway CLI found" -ForegroundColor Green
} catch {
    Write-Host "⚠️  Railway CLI not found. Please install it first:" -ForegroundColor Yellow
    Write-Host "npm install -g @railway/cli" -ForegroundColor White
    Write-Host "railway login" -ForegroundColor White
    exit 1
}

Write-Host ""

# Get project and service information
Write-Host "Please provide the following information:" -ForegroundColor Blue
$PROJECT_ID = Read-Host "Railway Project ID (miraculous-vision)"
$SERVICE_NAME = Read-Host "Backend Service Name (mlm-backend)"
$DB_SERVICE_NAME = Read-Host "Database Service Name (mlm-database)"

# Set defaults if empty
if ([string]::IsNullOrEmpty($PROJECT_ID)) { $PROJECT_ID = "miraculous-vision" }
if ([string]::IsNullOrEmpty($SERVICE_NAME)) { $SERVICE_NAME = "mlm-backend" }
if ([string]::IsNullOrEmpty($DB_SERVICE_NAME)) { $DB_SERVICE_NAME = "mlm-database" }

Write-Host ""
Write-Host "Setting up environment variables for:" -ForegroundColor Blue
Write-Host "Project: $PROJECT_ID"
Write-Host "Backend Service: $SERVICE_NAME"
Write-Host "Database Service: $DB_SERVICE_NAME"
Write-Host ""

# JWT Configuration
Write-Host "🔐 JWT Configuration" -ForegroundColor Yellow
$JWT_SECRET = Read-Host "JWT Secret (leave empty for auto-generated)"
$JWT_EXPIRATION = Read-Host "JWT Expiration (3600000)"

if ([string]::IsNullOrEmpty($JWT_SECRET)) {
    # Generate a random JWT secret
    $JWT_SECRET = [System.Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
}
if ([string]::IsNullOrEmpty($JWT_EXPIRATION)) { $JWT_EXPIRATION = "3600000" }

# SendGrid Configuration
Write-Host ""
Write-Host "📧 SendGrid Configuration" -ForegroundColor Yellow
$SENDGRID_API_KEY = Read-Host "SendGrid API Key"

# Email Configuration
Write-Host ""
Write-Host "📮 Email Configuration" -ForegroundColor Yellow
$MAIL_USERNAME = Read-Host "Email Username (Gmail)"
$MAIL_PASSWORD = Read-Host "Email App Password"

# Application Configuration
Write-Host ""
Write-Host "⚙️  Application Configuration" -ForegroundColor Yellow
$PORT = Read-Host "Port (8080)"
if ([string]::IsNullOrEmpty($PORT)) { $PORT = "8080" }

Write-Host ""
Write-Host "🚀 Setting up environment variables..." -ForegroundColor Green

# Set environment variables for backend service
try {
    railway variables set JWT_SECRET="$JWT_SECRET" --service $SERVICE_NAME
    railway variables set JWT_EXPIRATION="$JWT_EXPIRATION" --service $SERVICE_NAME
    railway variables set SENDGRID_API_KEY="$SENDGRID_API_KEY" --service $SERVICE_NAME
    railway variables set MAIL_HOST="smtp.gmail.com" --service $SERVICE_NAME
    railway variables set MAIL_PORT="587" --service $SERVICE_NAME
    railway variables set MAIL_USERNAME="$MAIL_USERNAME" --service $SERVICE_NAME
    railway variables set MAIL_PASSWORD="$MAIL_PASSWORD" --service $SERVICE_NAME
    railway variables set SPRING_PROFILES_ACTIVE="railway" --service $SERVICE_NAME
    railway variables set PORT="$PORT" --service $SERVICE_NAME
    
    Write-Host ""
    Write-Host "✅ Environment variables set successfully!" -ForegroundColor Green
} catch {
    Write-Host "❌ Error setting environment variables: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "📋 Summary of configured variables:" -ForegroundColor Blue
Write-Host "JWT_SECRET: [HIDDEN]"
Write-Host "JWT_EXPIRATION: $JWT_EXPIRATION"
Write-Host "SENDGRID_API_KEY: [HIDDEN]"
Write-Host "MAIL_HOST: smtp.gmail.com"
Write-Host "MAIL_PORT: 587"
Write-Host "MAIL_USERNAME: $MAIL_USERNAME"
Write-Host "MAIL_PASSWORD: [HIDDEN]"
Write-Host "SPRING_PROFILES_ACTIVE: railway"
Write-Host "PORT: $PORT"
Write-Host ""
Write-Host "📝 Next steps:" -ForegroundColor Yellow
Write-Host "1. Deploy your application"
Write-Host "2. Check the logs for any issues"
Write-Host "3. Test the health endpoint: https://your-app.railway.app/health"
Write-Host "4. Access Swagger UI: https://your-app.railway.app/swagger-ui.html"
Write-Host ""
Write-Host "🎉 Setup complete!" -ForegroundColor Green
