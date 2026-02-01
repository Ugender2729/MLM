# Simple deployment script for legacy cleanup endpoint
Write-Host "Deploying Backend Changes for Legacy Data Cleanup..." -ForegroundColor Green

# Build the backend
Write-Host "Building backend application..." -ForegroundColor Yellow
mvn clean package -DskipTests

if ($LASTEXITCODE -eq 0) {
    Write-Host "Backend build successful!" -ForegroundColor Green
    Write-Host "Deploying to Railway..." -ForegroundColor Yellow
    railway up --detach
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Backend deployed successfully!" -ForegroundColor Green
        Write-Host "New Cleanup Endpoint: POST /api/users/cleanup-legacy-data/155" -ForegroundColor Blue
    } else {
        Write-Host "Railway deployment failed!" -ForegroundColor Red
    }
} else {
    Write-Host "Backend build failed!" -ForegroundColor Red
}
