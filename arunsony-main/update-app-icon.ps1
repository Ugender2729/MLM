# CQ Wealth App Icon Update Script
# This script will help you update the app icon with the CQ Wealth logo

Write-Host "CQ Wealth App Icon Update" -ForegroundColor Green
Write-Host "=========================" -ForegroundColor Green

# Check if assets directory exists
if (Test-Path "assets") {
    Write-Host "Assets directory found" -ForegroundColor Green
} else {
    Write-Host "Assets directory not found. Creating..." -ForegroundColor Red
    New-Item -ItemType Directory -Path "assets" | Out-Null
}

Write-Host ""
Write-Host "To update your app icon with the CQ Wealth logo:" -ForegroundColor Yellow
Write-Host "1. Save your CQ Wealth logo as a PNG file (1024x1024 pixels recommended)" -ForegroundColor White
Write-Host "2. Name it 'cqwealth-logo.png' and place it in the assets folder" -ForegroundColor White
Write-Host "3. Run the following commands to generate all required icon sizes:" -ForegroundColor White
Write-Host ""
Write-Host "   # Copy the logo to replace existing icons" -ForegroundColor Cyan
Write-Host "   Copy-Item 'assets/cqwealth-logo.png' 'assets/icon.png' -Force" -ForegroundColor Cyan
Write-Host "   Copy-Item 'assets/cqwealth-logo.png' 'assets/adaptive-icon.png' -Force" -ForegroundColor Cyan
Write-Host "   Copy-Item 'assets/cqwealth-logo.png' 'assets/splash-icon.png' -Force" -ForegroundColor Cyan
Write-Host "   Copy-Item 'assets/cqwealth-logo.png' 'assets/favicon.png' -Force" -ForegroundColor Cyan
Write-Host ""
Write-Host "4. After updating the icons, run: npm run build:production" -ForegroundColor Yellow

# Auto-apply splash-icon.png as icon/adaptive icon if present
if (Test-Path "assets/splash-icon.png") {
    Write-Host "Auto-applying splash-icon.png as app icon..." -ForegroundColor Green
    Copy-Item 'assets/splash-icon.png' 'assets/icon.png' -Force
    Copy-Item 'assets/splash-icon.png' 'assets/adaptive-icon.png' -Force
    Copy-Item 'assets/splash-icon.png' 'assets/favicon.png' -Force
    Write-Host "Copied splash-icon.png to icon/adaptive-icon/favicon" -ForegroundColor Green
} else {
    Write-Host "assets/splash-icon.png not found; skipping auto-apply" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Current app configuration:" -ForegroundColor Green
Write-Host "- App Name: CQ Wealth" -ForegroundColor White
Write-Host "- Package: com.arunj.cqwealth" -ForegroundColor White
Write-Host "- Version: 1.0.0" -ForegroundColor White
Write-Host "- Project ID: bec0a6b5-e134-4e37-9ffe-5941b0b6903b" -ForegroundColor White
