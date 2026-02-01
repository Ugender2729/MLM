# Test the withdrawal transaction ID fix
$baseUrl = "https://asmlmbackend-production.up.railway.app"

# User credentials (User 155 - Harika)
$userEmail = "harikavanapalli33@gmail.com"
$userPassword = "Harika@13"

Write-Host "Testing Withdrawal Transaction ID Fix..." -ForegroundColor Green
Write-Host ""

# Get user token
$loginBody = @{
    email = $userEmail
    password = $userPassword
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/login" -Method POST -Body $loginBody -ContentType "application/json"
    $token = $loginResponse.accessToken
    $userId = $loginResponse.userId
    Write-Host "User login successful! User ID: $userId" -ForegroundColor Green
} catch {
    Write-Host "User login failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "Step 1: Getting User Withdrawals..." -ForegroundColor Yellow

try {
    $headers = @{
        "Authorization" = "Bearer $token"
        "Content-Type" = "application/json"
    }
    
    $withdrawalsResponse = Invoke-RestMethod -Uri "$baseUrl/api/withdrawals/user/$userId" -Method GET -Headers $headers
    
    Write-Host "Withdrawals found: $($withdrawalsResponse.total)" -ForegroundColor Cyan
    
    if ($withdrawalsResponse.withdrawals -and $withdrawalsResponse.withdrawals.Count -gt 0) {
        $latestWithdrawal = $withdrawalsResponse.withdrawals[0]
        $withdrawalId = $latestWithdrawal.id
        
        Write-Host "Latest Withdrawal Details:" -ForegroundColor Cyan
        Write-Host "  ID: $($latestWithdrawal.id)" -ForegroundColor White
        Write-Host "  Amount: Rs $($latestWithdrawal.amount)" -ForegroundColor White
        Write-Host "  Status: $($latestWithdrawal.status)" -ForegroundColor White
        Write-Host "  Transaction ID: $($latestWithdrawal.transactionId)" -ForegroundColor White
        
        if ($latestWithdrawal.transactionId) {
            Write-Host "  ✅ Transaction ID is now available!" -ForegroundColor Green
        } else {
            Write-Host "  ❌ Transaction ID is still missing" -ForegroundColor Red
        }
        
        Write-Host ""
        Write-Host "Step 2: Testing Detailed Withdrawal API..." -ForegroundColor Yellow
        
        try {
            $detailsResponse = Invoke-RestMethod -Uri "$baseUrl/api/withdrawals/user/$userId/$withdrawalId" -Method GET -Headers $headers
            
            Write-Host "Detailed Withdrawal Response:" -ForegroundColor Cyan
            Write-Host "  ID: $($detailsResponse.id)" -ForegroundColor White
            Write-Host "  Amount: Rs $($detailsResponse.amount)" -ForegroundColor White
            Write-Host "  Status: $($detailsResponse.status)" -ForegroundColor White
            Write-Host "  Transaction ID: $($detailsResponse.transactionId)" -ForegroundColor White
            Write-Host "  Payment Method: $($detailsResponse.paymentMethod)" -ForegroundColor White
            Write-Host "  Created At: $($detailsResponse.createdAt)" -ForegroundColor White
            
            if ($detailsResponse.transactionId) {
                Write-Host "  ✅ Detailed API returns transaction ID!" -ForegroundColor Green
            } else {
                Write-Host "  ❌ Detailed API missing transaction ID" -ForegroundColor Red
            }
            
        } catch {
            Write-Host "❌ Failed to get withdrawal details: $($_.Exception.Message)" -ForegroundColor Red
            
            if ($_.Exception.Response) {
                $errorStream = $_.Exception.Response.GetResponseStream()
                $reader = New-Object System.IO.StreamReader($errorStream)
                $errorBody = $reader.ReadToEnd()
                Write-Host "Error Details: $errorBody" -ForegroundColor Red
            }
        }
        
    } else {
        Write-Host "No withdrawals found for user" -ForegroundColor Yellow
    }
    
} catch {
    Write-Host "❌ Failed to get withdrawals: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "SUMMARY:" -ForegroundColor Yellow
Write-Host "========" -ForegroundColor Yellow
Write-Host "✅ Added transactionId field to WithdrawalRequest entity" -ForegroundColor Green
Write-Host "✅ Created missing /api/withdrawals/user/{userId}/{withdrawalId} endpoint" -ForegroundColor Green
Write-Host "✅ Updated getUserWithdrawals to include transactionId" -ForegroundColor Green
Write-Host "✅ Transaction ID auto-generated as WD{id}-{timestamp}" -ForegroundColor Green

Write-Host ""
Write-Host "Expected Result:" -ForegroundColor Cyan
Write-Host "The mobile app should now show a proper transaction ID instead of 'Not available'" -ForegroundColor White
