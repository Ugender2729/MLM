# CQ Wealth Production APK Build Script
# This script will build a production APK for your CQ Wealth application

Write-Host "CQ Wealth Production APK Builder" -ForegroundColor Green
Write-Host "=================================" -ForegroundColor Green

# Check if we're in the correct directory
if (-not (Test-Path "package.json")) {
    Write-Host "✗ Error: package.json not found. Please run this script from the arunsony directory." -ForegroundColor Red
    exit 1
}

# Check if EAS CLI is installed
Write-Host "Checking EAS CLI installation..." -ForegroundColor Yellow
try {
    $easVersion = npx eas --version 2>$null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✓ EAS CLI found: $easVersion" -ForegroundColor Green
    } else {
        Write-Host "✗ EAS CLI not found. Installing..." -ForegroundColor Red
        npm install -g @expo/eas-cli
    }
} catch {
    Write-Host "✗ EAS CLI not found. Installing..." -ForegroundColor Red
    npm install -g @expo/eas-cli
}

# Check if user is logged in to EAS
Write-Host "Checking EAS authentication..." -ForegroundColor Yellow
try {
    $whoami = npx eas whoami 2>$null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✓ Logged in as: $whoami" -ForegroundColor Green
    } else {
        Write-Host "✗ Not logged in to EAS. Please run: npx eas login" -ForegroundColor Red
        Write-Host "You can sign up at: https://expo.dev/signup" -ForegroundColor Yellow
        exit 1
    }
} catch {
    Write-Host "✗ Not logged in to EAS. Please run: npx eas login" -ForegroundColor Red
    Write-Host "You can sign up at: https://expo.dev/signup" -ForegroundColor Yellow
    exit 1
}

# Install dependencies
Write-Host "Installing dependencies..." -ForegroundColor Yellow
npm install

# Build production APK
Write-Host "Building production APK..." -ForegroundColor Yellow
Write-Host "This may take several minutes..." -ForegroundColor Cyan

try {
    npx eas build --platform android --profile production
    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "🎉 Production APK build completed successfully!" -ForegroundColor Green
        Write-Host ""
        Write-Host "Next steps:" -ForegroundColor Yellow
        Write-Host "1. Check your Expo dashboard at: https://expo.dev/accounts/arun-j/projects/MLMApp" -ForegroundColor White
        Write-Host "2. Download the APK from the build page" -ForegroundColor White
        Write-Host "3. Install the APK on your Android device" -ForegroundColor White
        Write-Host ""
        Write-Host "Build details:" -ForegroundColor Green
        Write-Host "- App Name: CQ Wealth" -ForegroundColor White
        Write-Host "- Package: com.arunj.cqwealth" -ForegroundColor White
        Write-Host "- Version: 1.0.0" -ForegroundColor White
        Write-Host "- Build Type: Production APK" -ForegroundColor White
    } else {
        Write-Host "✗ Build failed. Check the error messages above." -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "✗ Build failed with error: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "Build process completed!" -ForegroundColor Green
