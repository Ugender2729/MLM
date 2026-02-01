# Simple commission system test
$baseUrl = "https://asmlmbackend-production.up.railway.app"

# Admin credentials
$adminEmail = "admin@mlm.com"
$adminPassword = "Admin@123"

Write-Host "Testing Commission System..." -ForegroundColor Green

# Get admin token
$loginBody = @{
    email = $adminEmail
    password = $adminPassword
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/login" -Method POST -Body $loginBody -ContentType "application/json"
    $token = $loginResponse.accessToken
    Write-Host "Admin login successful!" -ForegroundColor Green
} catch {
    Write-Host "Admin login failed" -ForegroundColor Red
    exit 1
}

# Test specific users from admin panel
$testUsers = @(141, 138, 122, 142, 155)

Write-Host ""
Write-Host "Testing Commission Stats:" -ForegroundColor Yellow

foreach ($userId in $testUsers) {
    Write-Host ""
    Write-Host "User ${userId}:" -ForegroundColor Cyan
    
    try {
        $statsResponse = Invoke-RestMethod -Uri "$baseUrl/api/commissions/stats/${userId}" -Method GET -Headers @{"Authorization" = "Bearer $token"}
        
        Write-Host "  MLM Commissions: $($statsResponse.totalCommissions)" -ForegroundColor White
        Write-Host "  Legacy Bonuses: $($statsResponse.walletCommissionTotal)" -ForegroundColor White
        Write-Host "  Total Earnings: $($statsResponse.totalEarnings)" -ForegroundColor White
        
        if ($statsResponse.totalCommissions -gt 0) {
            Write-Host "  Has MLM commissions!" -ForegroundColor Green
        } else {
            Write-Host "  No MLM commissions yet" -ForegroundColor Gray
        }
        
    } catch {
        Write-Host "  Failed to get stats" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "Testing Admin Commission Dashboard..." -ForegroundColor Yellow

try {
    $adminResponse = Invoke-RestMethod -Uri "$baseUrl/api/commissions/all" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    if ($adminResponse -and $adminResponse.Count -gt 0) {
        Write-Host "Admin dashboard working! Found $($adminResponse.Count) commissions" -ForegroundColor Green
    } else {
        Write-Host "No commissions in admin dashboard" -ForegroundColor Gray
    }
    
} catch {
    Write-Host "Failed to get admin commissions" -ForegroundColor Red
}

Write-Host ""
Write-Host "Commission system test complete!" -ForegroundColor Green
