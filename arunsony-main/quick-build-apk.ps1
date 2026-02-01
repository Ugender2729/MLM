# Quick CQ Wealth APK Build Script
# This script will help you build a production APK quickly

Write-Host "CQ Wealth Quick APK Builder" -ForegroundColor Green
Write-Host "============================" -ForegroundColor Green

# Check if we're in the correct directory
if (-not (Test-Path "package.json")) {
    Write-Host "✗ Error: package.json not found. Please run this script from the arunsony directory." -ForegroundColor Red
    exit 1
}

Write-Host "✓ Project directory confirmed" -ForegroundColor Green

# Check EAS authentication
Write-Host "Checking EAS authentication..." -ForegroundColor Yellow
try {
    $whoami = npx eas whoami 2>$null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✓ Logged in as: $whoami" -ForegroundColor Green
    } else {
        Write-Host "✗ Not logged in to EAS. Please run: npx eas login" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "✗ Not logged in to EAS. Please run: npx eas login" -ForegroundColor Red
    exit 1
}

# Install dependencies
Write-Host "Installing dependencies..." -ForegroundColor Yellow
npm install

# Build production APK
Write-Host ""
Write-Host "🚀 Starting production APK build..." -ForegroundColor Green
Write-Host "This will take several minutes. Please wait..." -ForegroundColor Cyan
Write-Host ""

try {
    npx eas build --platform android --profile production --non-interactive
    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "🎉 SUCCESS! Production APK build completed!" -ForegroundColor Green
        Write-Host ""
        Write-Host "📱 Your APK is ready for download!" -ForegroundColor Yellow
        Write-Host ""
        Write-Host "Next steps:" -ForegroundColor Cyan
        Write-Host "1. Visit: https://expo.dev/accounts/arun-j/projects/MLMApp" -ForegroundColor White
        Write-Host "2. Go to 'Builds' section" -ForegroundColor White
        Write-Host "3. Download the latest production build" -ForegroundColor White
        Write-Host "4. Install on your Android device" -ForegroundColor White
        Write-Host ""
        Write-Host "App Details:" -ForegroundColor Green
        Write-Host "- Name: CQ Wealth" -ForegroundColor White
        Write-Host "- Package: com.arunj.cqwealth" -ForegroundColor White
        Write-Host "- Version: 1.0.0" -ForegroundColor White
        Write-Host "- Build Type: Production APK" -ForegroundColor White
    } else {
        Write-Host "✗ Build failed. Check the error messages above." -ForegroundColor Red
        Write-Host "You can also check the build status at: https://expo.dev/accounts/arun-j/projects/MLMApp" -ForegroundColor Yellow
        exit 1
    }
} catch {
    Write-Host "✗ Build failed with error: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "You can also check the build status at: https://expo.dev/accounts/arun-j/projects/MLMApp" -ForegroundColor Yellow
    exit 1
}

Write-Host ""
Write-Host "Build process completed!" -ForegroundColor Green
