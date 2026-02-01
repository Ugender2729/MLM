# Deploy the new commission creation endpoint
Write-Host "🚀 Deploying Commission Creation Endpoint..." -ForegroundColor Green
Write-Host ""

# Navigate to backend directory
Set-Location "C:\Users\samiu\Desktop\arun\cqwealth2\asbackend"

# Build the backend
Write-Host "📦 Building backend application..." -ForegroundColor Yellow
./mvnw clean package -DskipTests

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ Backend build successful!" -ForegroundColor Green
    
    # Deploy to Railway
    Write-Host "🚀 Deploying to Railway..." -ForegroundColor Yellow
    railway up --detach
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ Backend deployed successfully!" -ForegroundColor Green
        Write-Host ""
        Write-Host "🎯 New Endpoint Available:" -ForegroundColor Cyan
        Write-Host "POST /api/commissions/admin/create" -ForegroundColor White
        Write-Host ""
        Write-Host "📋 Endpoint Details:" -ForegroundColor Cyan
        Write-Host "  Purpose: Create commissions manually for admin use" -ForegroundColor White
        Write-Host "  Authentication: Admin token required" -ForegroundColor White
        Write-Host "  Request Body:" -ForegroundColor White
        Write-Host "    - referrerUserId: Long" -ForegroundColor Gray
        Write-Host "    - referredUserId: Long" -ForegroundColor Gray
        Write-Host "    - commissionLevel: Integer" -ForegroundColor Gray
        Write-Host "    - commissionAmount: BigDecimal" -ForegroundColor Gray
        Write-Host "    - orderAmount: BigDecimal" -ForegroundColor Gray
        Write-Host "    - description: String (optional)" -ForegroundColor Gray
        Write-Host ""
        Write-Host "🎯 Next Steps:" -ForegroundColor Cyan
        Write-Host "1. Wait for deployment to complete (2-3 minutes)" -ForegroundColor White
        Write-Host "2. Run: test-manual-commission-creation.ps1" -ForegroundColor White
        Write-Host "3. Create commission for User 155 → User 156" -ForegroundColor White
        Write-Host "4. Approve commission in admin panel" -ForegroundColor White
        Write-Host "5. Verify User 155 shows ₹100 in mobile app" -ForegroundColor White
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
Write-Host "📊 New Endpoint: POST /api/commissions/admin/create" -ForegroundColor Blue
