# Test APK Download from Railway
# This script tests if your APK is accessible via Railway

param(
    [Parameter(Mandatory=$false)]
    [string]$Domain = ""
)

Write-Host "CQ Wealth - APK Download Test" -ForegroundColor Green
Write-Host "=============================" -ForegroundColor Green
Write-Host ""

# Get domain from user if not provided
if ([string]::IsNullOrEmpty($Domain)) {
    Write-Host "Enter your Railway domain (e.g., cqwealth.up.railway.app):" -ForegroundColor Yellow
    $Domain = Read-Host
}

if ([string]::IsNullOrEmpty($Domain)) {
    Write-Host "✗ Error: Domain is required" -ForegroundColor Red
    exit 1
}

# Remove https:// if present
$Domain = $Domain -replace '^https?://', ''
$Domain = $Domain.TrimEnd('/')

Write-Host "Testing APK download from: $Domain" -ForegroundColor Yellow
Write-Host ""

# Test 1: Download page
Write-Host "Test 1: Download Page" -ForegroundColor Cyan
$downloadPageUrl = "https://$Domain/apks/download.html"
Write-Host "  URL: $downloadPageUrl" -ForegroundColor White

try {
    $response = Invoke-WebRequest -Uri $downloadPageUrl -Method Get -UseBasicParsing -TimeoutSec 10
    if ($response.StatusCode -eq 200) {
        Write-Host "  ✓ Download page is accessible" -ForegroundColor Green
    } else {
        Write-Host "  ✗ Download page returned status: $($response.StatusCode)" -ForegroundColor Red
    }
} catch {
    Write-Host "  ✗ Download page error: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# Test 2: Direct APK download
Write-Host "Test 2: Direct APK Download" -ForegroundColor Cyan
$apkUrl = "https://$Domain/apks/CQ-Wealth-v1.0.0-production.apk"
Write-Host "  URL: $apkUrl" -ForegroundColor White

try {
    $response = Invoke-WebRequest -Uri $apkUrl -Method Head -UseBasicParsing -TimeoutSec 10
    if ($response.StatusCode -eq 200) {
        $contentLength = $response.Headers['Content-Length']
        $contentType = $response.Headers['Content-Type']
        $sizeMB = [math]::Round([int]$contentLength / 1MB, 2)
        
        Write-Host "  ✓ APK is accessible!" -ForegroundColor Green
        Write-Host "  ✓ Size: $sizeMB MB" -ForegroundColor Green
        Write-Host "  ✓ Content-Type: $contentType" -ForegroundColor Green
        Write-Host ""
        Write-Host "🎉 SUCCESS! Your APK is ready for download!" -ForegroundColor Green
        Write-Host ""
        Write-Host "Download links:" -ForegroundColor Yellow
        Write-Host "  Direct: $apkUrl" -ForegroundColor White
        Write-Host "  Page: https://$Domain/apks/download.html" -ForegroundColor White
    } else {
        Write-Host "  ✗ APK returned status: $($response.StatusCode)" -ForegroundColor Red
    }
} catch {
    Write-Host "  ✗ APK not accessible: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host ""
    Write-Host "Possible issues:" -ForegroundColor Yellow
    Write-Host "  1. APK file not copied to volume yet" -ForegroundColor White
    Write-Host "  2. Volume mount path incorrect" -ForegroundColor White
    Write-Host "  3. Nginx configuration issue" -ForegroundColor White
    Write-Host ""
    Write-Host "Next steps:" -ForegroundColor Yellow
    Write-Host "  1. Check Railway logs for APK copy messages" -ForegroundColor White
    Write-Host "  2. Verify volume is mounted correctly" -ForegroundColor White
    Write-Host "  3. Manually upload APK via Railway dashboard" -ForegroundColor White
}

Write-Host ""

