# CQ Wealth - Upload APK to Railway Script
# This script helps you upload APK files to Railway for download

param(
    [Parameter(Mandatory=$true)]
    [string]$ApkPath,
    
    [Parameter(Mandatory=$false)]
    [string]$ServiceName = ""
)

Write-Host "CQ Wealth - APK Upload to Railway" -ForegroundColor Green
Write-Host "===================================" -ForegroundColor Green
Write-Host ""

# Check if APK file exists
if (-not (Test-Path $ApkPath)) {
    Write-Host "✗ Error: APK file not found at: $ApkPath" -ForegroundColor Red
    exit 1
}

$apkFile = Get-Item $ApkPath
$apkName = $apkFile.Name
$apkSize = [math]::Round($apkFile.Length / 1MB, 2)

Write-Host "APK File Details:" -ForegroundColor Yellow
Write-Host "  Name: $apkName" -ForegroundColor White
Write-Host "  Size: $apkSize MB" -ForegroundColor White
Write-Host "  Path: $ApkPath" -ForegroundColor White
Write-Host ""

# Check if Railway CLI is installed
Write-Host "Checking Railway CLI..." -ForegroundColor Yellow
try {
    $railwayVersion = railway --version 2>$null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✓ Railway CLI found" -ForegroundColor Green
    } else {
        Write-Host "✗ Railway CLI not found. Installing..." -ForegroundColor Red
        npm install -g @railway/cli
    }
} catch {
    Write-Host "✗ Railway CLI not found. Installing..." -ForegroundColor Red
    npm install -g @railway/cli
}

Write-Host ""
Write-Host "Choose upload method:" -ForegroundColor Yellow
Write-Host "1. Copy APK to local apks/ directory (for Git deployment)" -ForegroundColor White
Write-Host "2. Upload directly to Railway (requires Railway CLI and linked project)" -ForegroundColor White
Write-Host ""

$choice = Read-Host "Enter choice (1 or 2)"

if ($choice -eq "1") {
    # Method 1: Copy to local apks directory
    Write-Host ""
    Write-Host "Copying APK to local apks/ directory..." -ForegroundColor Yellow
    
    $apksDir = Join-Path $PSScriptRoot "apks"
    if (-not (Test-Path $apksDir)) {
        New-Item -ItemType Directory -Path $apksDir | Out-Null
        Write-Host "✓ Created apks/ directory" -ForegroundColor Green
    }
    
    $destination = Join-Path $apksDir $apkName
    Copy-Item $ApkPath -Destination $destination -Force
    
    Write-Host "✓ APK copied to: $destination" -ForegroundColor Green
    Write-Host ""
    Write-Host "Next steps:" -ForegroundColor Yellow
    Write-Host "1. Commit the APK file: git add apks/$apkName" -ForegroundColor White
    Write-Host "2. Commit: git commit -m 'Add APK file: $apkName'" -ForegroundColor White
    Write-Host "3. Push: git push" -ForegroundColor White
    Write-Host "4. Railway will automatically rebuild and deploy" -ForegroundColor White
    
} elseif ($choice -eq "2") {
    # Method 2: Direct upload to Railway
    Write-Host ""
    Write-Host "Uploading directly to Railway..." -ForegroundColor Yellow
    
    # Check if logged in
    try {
        $whoami = railway whoami 2>$null
        if ($LASTEXITCODE -ne 0) {
            Write-Host "✗ Not logged in to Railway. Please run: railway login" -ForegroundColor Red
            exit 1
        }
        Write-Host "✓ Logged in to Railway" -ForegroundColor Green
    } catch {
        Write-Host "✗ Not logged in to Railway. Please run: railway login" -ForegroundColor Red
        exit 1
    }
    
    # Check if project is linked
    if (-not (Test-Path ".railway")) {
        Write-Host "✗ Project not linked to Railway. Please run: railway link" -ForegroundColor Red
        exit 1
    }
    Write-Host "✓ Project linked to Railway" -ForegroundColor Green
    
    # Copy APK to apks directory first
    $apksDir = Join-Path $PSScriptRoot "apks"
    if (-not (Test-Path $apksDir)) {
        New-Item -ItemType Directory -Path $apksDir | Out-Null
    }
    
    $destination = Join-Path $apksDir $apkName
    Copy-Item $ApkPath -Destination $destination -Force
    Write-Host "✓ APK prepared in apks/ directory" -ForegroundColor Green
    
    Write-Host ""
    Write-Host "⚠️  Note: Direct file upload to Railway containers requires:" -ForegroundColor Yellow
    Write-Host "   - Railway Volume or persistent storage configured" -ForegroundColor White
    Write-Host "   - Or use Railway's file upload feature in dashboard" -ForegroundColor White
    Write-Host ""
    Write-Host "Recommended: Use Method 1 (Git deployment) for easier management" -ForegroundColor Cyan
    
} else {
    Write-Host "✗ Invalid choice. Please run the script again." -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "✅ APK upload process completed!" -ForegroundColor Green
Write-Host ""
Write-Host "APK will be available at:" -ForegroundColor Yellow
Write-Host "  Direct: https://your-railway-domain.com/apks/$apkName" -ForegroundColor White
Write-Host "  Page: https://your-railway-domain.com/apks/download.html" -ForegroundColor White

