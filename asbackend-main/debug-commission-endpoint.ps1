# Debug the commission creation endpoint
$baseUrl = "https://asmlmbackend-production.up.railway.app"

# Admin credentials
$adminEmail = "admin@mlm.com"
$adminPassword = "Admin@123"

Write-Host "Debugging Commission Creation Endpoint..." -ForegroundColor Green
Write-Host ""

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
    Write-Host "Admin login failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "Step 1: Testing with minimal data..." -ForegroundColor Yellow

# Test with minimal required data
$minimalData = @{
    referrerUserId = 155
    referredUserId = 156
    commissionLevel = 1
    commissionAmount = 100
    orderAmount = 1000
} | ConvertTo-Json

Write-Host "Minimal Data:" -ForegroundColor Cyan
Write-Host $minimalData -ForegroundColor White

try {
    $headers = @{
        "Authorization" = "Bearer $token"
        "Content-Type" = "application/json"
    }
    
    Write-Host "Sending request to: $baseUrl/api/commissions/admin/create" -ForegroundColor Gray
    
    $response = Invoke-RestMethod -Uri "$baseUrl/api/commissions/admin/create" -Method POST -Body $minimalData -Headers $headers
    
    Write-Host "✅ SUCCESS!" -ForegroundColor Green
    Write-Host "Response: $($response | ConvertTo-Json)" -ForegroundColor White
    
} catch {
    Write-Host "❌ FAILED!" -ForegroundColor Red
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
    
    if ($_.Exception.Response) {
        $errorStream = $_.Exception.Response.GetResponseStream()
        $reader = New-Object System.IO.StreamReader($errorStream)
        $errorBody = $reader.ReadToEnd()
        Write-Host "Error Details: $errorBody" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "Step 2: Testing with description..." -ForegroundColor Yellow

# Test with description
$dataWithDescription = @{
    referrerUserId = 155
    referredUserId = 156
    commissionLevel = 1
    commissionAmount = 100
    orderAmount = 1000
    description = "Manual commission for User 155 → User 156"
} | ConvertTo-Json

Write-Host "Data with Description:" -ForegroundColor Cyan
Write-Host $dataWithDescription -ForegroundColor White

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/commissions/admin/create" -Method POST -Body $dataWithDescription -Headers $headers
    
    Write-Host "✅ SUCCESS!" -ForegroundColor Green
    Write-Host "Response: $($response | ConvertTo-Json)" -ForegroundColor White
    
} catch {
    Write-Host "❌ FAILED!" -ForegroundColor Red
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
    
    if ($_.Exception.Response) {
        $errorStream = $_.Exception.Response.GetResponseStream()
        $reader = New-Object System.IO.StreamReader($errorStream)
        $errorBody = $reader.ReadToEnd()
        Write-Host "Error Details: $errorBody" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "Step 3: Checking if commission already exists..." -ForegroundColor Yellow

try {
    # Check User 155's commission history
    $historyResponse = Invoke-RestMethod -Uri "$baseUrl/api/commissions/history/155" -Method GET -Headers @{"Authorization" = "Bearer $token"}
    
    Write-Host "User 155 Commission History:" -ForegroundColor Cyan
    if ($historyResponse -and $historyResponse.Count -gt 0) {
        foreach ($commission in $historyResponse) {
            Write-Host "  Commission ID: $($commission.id)" -ForegroundColor White
            Write-Host "  Referred User: $($commission.referredUserId)" -ForegroundColor White
            Write-Host "  Amount: ₹$($commission.commissionAmount)" -ForegroundColor White
            Write-Host "  Status: $($commission.commissionStatus)" -ForegroundColor White
            Write-Host "  Level: $($commission.referralLevel)" -ForegroundColor White
            Write-Host "  ---" -ForegroundColor Gray
        }
    } else {
        Write-Host "  No commissions found" -ForegroundColor White
    }
    
} catch {
    Write-Host "Failed to get commission history: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Debug Summary:" -ForegroundColor Yellow
Write-Host "==============" -ForegroundColor Yellow
Write-Host "If both tests failed, the issue might be:" -ForegroundColor White
Write-Host "1. Missing @PreAuthorize annotation on the endpoint" -ForegroundColor Gray
Write-Host "2. Validation errors in the service method" -ForegroundColor Gray
Write-Host "3. Database connection issues" -ForegroundColor Gray
Write-Host "4. Missing dependencies or configuration" -ForegroundColor Gray
