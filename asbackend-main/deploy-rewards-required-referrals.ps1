# PowerShell script to deploy the rewards required referrals feature

Write-Host "🚀 Deploying Rewards Required Referrals Feature..." -ForegroundColor Green
Write-Host ""

# Navigate to backend directory
Set-Location "C:\Users\samiu\Desktop\arun\cqwealth2\asbackend"

Write-Host "📦 Building backend application..." -ForegroundColor Yellow
./mvnw clean package -DskipTests

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ Backend build successful!" -ForegroundColor Green
    
    Write-Host "🗄️ Applying database migration..." -ForegroundColor Yellow
    Write-Host "Please run the following SQL script on your database:" -ForegroundColor Cyan
    Write-Host "File: add-required-referrals-to-rewards.sql" -ForegroundColor White
    Write-Host ""
    Write-Host "This will:" -ForegroundColor Cyan
    Write-Host "1. Add 'required_referrals' column to rewards table" -ForegroundColor White
    Write-Host "2. Update existing rewards with appropriate referral requirements" -ForegroundColor White
    Write-Host "3. Set up the tier mapping (Bronze: 1-4, Silver: 5-7, Gold: 8+)" -ForegroundColor White
    
    Write-Host ""
    Write-Host "🚀 Deploying to Railway..." -ForegroundColor Yellow
    railway up --detach
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ Backend deployed successfully!" -ForegroundColor Green
        Write-Host ""
        Write-Host "🎯 New Features Added:" -ForegroundColor Cyan
        Write-Host "✅ Required Referrals field in Reward entity" -ForegroundColor White
        Write-Host "✅ Updated RewardDTO with requiredReferrals" -ForegroundColor White
        Write-Host "✅ Enhanced RewardService with tier mapping" -ForegroundColor White
        Write-Host "✅ New API endpoints:" -ForegroundColor White
        Write-Host "   - GET /api/rewards/by-referrals/{referrals}" -ForegroundColor Gray
        Write-Host "   - GET /api/rewards/tier-mapping" -ForegroundColor Gray
        Write-Host "✅ Updated admin rewards page with required referrals field" -ForegroundColor White
        
        Write-Host ""
        Write-Host "📋 Next Steps:" -ForegroundColor Cyan
        Write-Host "1. Apply the database migration script" -ForegroundColor White
        Write-Host "2. Update existing rewards with required referrals values" -ForegroundColor White
        Write-Host "3. Test the admin rewards page to add/edit rewards with referrals" -ForegroundColor White
        Write-Host "4. Verify the tier mapping displays correctly" -ForegroundColor White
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
Write-Host "📊 New Endpoints:" -ForegroundColor Blue
Write-Host "   GET /api/rewards/by-referrals/{referrals}" -ForegroundColor Gray
Write-Host "   GET /api/rewards/tier-mapping" -ForegroundColor Gray
