# Railway CLI Deployment Script for arunsony
# This script helps deploy the project to Railway using CLI

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Railway CLI Deployment Script" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check if Railway CLI is installed
Write-Host "Checking Railway CLI installation..." -ForegroundColor Yellow
$railwayInstalled = Get-Command railway -ErrorAction SilentlyContinue

if (-not $railwayInstalled) {
    Write-Host "Railway CLI not found. Installing..." -ForegroundColor Yellow
    Write-Host "Installing Railway CLI via npm..." -ForegroundColor Yellow
    npm install -g @railway/cli
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Failed to install Railway CLI. Please install manually:" -ForegroundColor Red
        Write-Host "  npm install -g @railway/cli" -ForegroundColor Yellow
        Write-Host "Or visit: https://docs.railway.app/develop/cli" -ForegroundColor Yellow
        exit 1
    }
    Write-Host "Railway CLI installed successfully!" -ForegroundColor Green
} else {
    Write-Host "Railway CLI is already installed." -ForegroundColor Green
}

Write-Host ""
Write-Host "Checking Railway authentication..." -ForegroundColor Yellow
$railwayStatus = railway whoami 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "Not logged in. Please login to Railway..." -ForegroundColor Yellow
    railway login
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Failed to login. Please try again." -ForegroundColor Red
        exit 1
    }
} else {
    Write-Host "Already authenticated with Railway." -ForegroundColor Green
    Write-Host $railwayStatus -ForegroundColor Gray
}

Write-Host ""
Write-Host "Current directory: $(Get-Location)" -ForegroundColor Cyan
Write-Host ""

# Check if we're in the right directory
if (-not (Test-Path "package.json")) {
    Write-Host "Error: package.json not found. Please run this script from the arunsony directory." -ForegroundColor Red
    exit 1
}

if (-not (Test-Path "railway.json")) {
    Write-Host "Error: railway.json not found. Please ensure Railway configuration exists." -ForegroundColor Red
    exit 1
}

Write-Host "Project files found. Ready to deploy!" -ForegroundColor Green
Write-Host ""

# Ask user if they want to link to existing project or create new
Write-Host "Deployment Options:" -ForegroundColor Cyan
Write-Host "1. Link to existing Railway project" -ForegroundColor Yellow
Write-Host "2. Create new Railway project" -ForegroundColor Yellow
Write-Host "3. Deploy to current linked project" -ForegroundColor Yellow
Write-Host ""

$choice = Read-Host "Enter your choice (1/2/3)"

switch ($choice) {
    "1" {
        Write-Host "Linking to existing project..." -ForegroundColor Yellow
        railway link
    }
    "2" {
        Write-Host "Creating new Railway project..." -ForegroundColor Yellow
        railway init
    }
    "3" {
        Write-Host "Deploying to current project..." -ForegroundColor Yellow
    }
    default {
        Write-Host "Invalid choice. Exiting." -ForegroundColor Red
        exit 1
    }
}

Write-Host ""
Write-Host "Starting deployment..." -ForegroundColor Cyan
Write-Host "This will build and deploy your application to Railway." -ForegroundColor Yellow
Write-Host ""

# Deploy using Railway CLI
railway up

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "Deployment completed successfully!" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "To view your deployment:" -ForegroundColor Cyan
    Write-Host "  railway open" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "To view logs:" -ForegroundColor Cyan
    Write-Host "  railway logs" -ForegroundColor Yellow
    Write-Host ""
} else {
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Red
    Write-Host "Deployment failed!" -ForegroundColor Red
    Write-Host "========================================" -ForegroundColor Red
    Write-Host ""
    Write-Host "Check the error messages above for details." -ForegroundColor Yellow
    Write-Host "You can also check logs in Railway dashboard." -ForegroundColor Yellow
    exit 1
}



