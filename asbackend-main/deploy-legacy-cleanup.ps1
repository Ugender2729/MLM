# PowerShell script to deploy backend changes for legacy data cleanup
# This script deploys the updated UserController with the cleanup endpoint

Write-Host "🚀 Deploying Backend Changes for Legacy Data Cleanup..." -ForegroundColor Green
Write-Host ""

# Navigate to backend directory
Set-Location "C:\Users\samiu\Desktop\arun\cqwealth2\asbackend"

# Build and deploy the backend
Write-Host "📦 Building backend application..." -ForegroundColor Yellow
mvn clean package -DskipTests

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ Backend build successful!" -ForegroundColor Green
    
    # Deploy to Railway (if Railway CLI is available)
    Write-Host "🚀 Deploying to Railway..." -ForegroundColor Yellow
    railway up --detach
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ Backend deployed successfully!" -ForegroundColor Green
        Write-Host ""
        Write-Host "🎯 Next Steps:" -ForegroundColor Cyan
        Write-Host "1. Wait for deployment to complete (2-3 minutes)" -ForegroundColor White
        Write-Host "2. Run the cleanup script: test-legacy-cleanup-endpoint.ps1" -ForegroundColor White
        Write-Host "3. Verify User 155's commission stats show 0 instead of 50" -ForegroundColor White
    } else {
        Write-Host "❌ Railway deployment failed!" -ForegroundColor Red
        Write-Host "Please check Railway logs and try again." -ForegroundColor Red
    }
} else {
    Write-Host "❌ Backend build failed!" -ForegroundColor Red
    Write-Host "Please check the build errors and fix them before deploying." -ForegroundColor Red
}

Write-Host ""
Write-Host "🔗 Backend URL: https://asmlmbackend-production.up.railway.app" -ForegroundColor Blue
Write-Host "📊 New Cleanup Endpoint: POST /api/users/cleanup-legacy-data/155" -ForegroundColor Blue
