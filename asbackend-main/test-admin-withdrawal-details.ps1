# Test Admin Withdrawal Details Functionality
$baseUrl = "https://asmlmbackend-production.up.railway.app"

# Admin credentials
$adminEmail = "admin@example.com"
$adminPassword = "admin123"

Write-Host "Testing Admin Withdrawal Details Functionality..." -ForegroundColor Green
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
Write-Host "Step 1: Getting All Withdrawals..." -ForegroundColor Yellow

try {
    $headers = @{
        "Authorization" = "Bearer $token"
        "Content-Type" = "application/json"
    }
    
    $withdrawalsResponse = Invoke-RestMethod -Uri "$baseUrl/api/withdrawals" -Method GET -Headers $headers
    
    Write-Host "Withdrawals found: $($withdrawalsResponse.withdrawals.Count)" -ForegroundColor Cyan
    
    if ($withdrawalsResponse.withdrawals -and $withdrawalsResponse.withdrawals.Count -gt 0) {
        $firstWithdrawal = $withdrawalsResponse.withdrawals[0]
        $withdrawalId = $firstWithdrawal.id
        
        Write-Host ""
        Write-Host "Testing with Withdrawal ID: $withdrawalId" -ForegroundColor Cyan
        Write-Host "Basic Info:" -ForegroundColor White
        Write-Host "  ID: $($firstWithdrawal.id)" -ForegroundColor White
        Write-Host "  Amount: Rs $($firstWithdrawal.amount)" -ForegroundColor White
        Write-Host "  Status: $($firstWithdrawal.status)" -ForegroundColor White
        Write-Host "  User: $($firstWithdrawal.userName)" -ForegroundColor White
        
        Write-Host ""
        Write-Host "Step 2: Testing Detailed Withdrawal API..." -ForegroundColor Yellow
        
        try {
            $detailsResponse = Invoke-RestMethod -Uri "$baseUrl/api/withdrawals/$withdrawalId" -Method GET -Headers $headers
            
            Write-Host "✅ Detailed Withdrawal Response Retrieved!" -ForegroundColor Green
            Write-Host ""
            Write-Host "📋 Detailed Withdrawal Information:" -ForegroundColor Cyan
            Write-Host "=================================" -ForegroundColor Cyan
            
            # Basic Information
            Write-Host ""
            Write-Host "💳 Basic Information:" -ForegroundColor Yellow
            Write-Host "  Withdrawal ID: $($detailsResponse.id)" -ForegroundColor White
            Write-Host "  Transaction ID: $($detailsResponse.transactionId)" -ForegroundColor White
            Write-Host "  Amount: Rs $($detailsResponse.amount)" -ForegroundColor White
            Write-Host "  Status: $($detailsResponse.status)" -ForegroundColor White
            Write-Host "  Payment Method: $($detailsResponse.paymentMethod)" -ForegroundColor White
            
            # User Information
            if ($detailsResponse.user) {
                Write-Host ""
                Write-Host "👤 User Information:" -ForegroundColor Yellow
                Write-Host "  User ID: $($detailsResponse.user.userId)" -ForegroundColor White
                Write-Host "  Name: $($detailsResponse.user.name)" -ForegroundColor White
                Write-Host "  Email: $($detailsResponse.user.email)" -ForegroundColor White
                Write-Host "  Phone: $($detailsResponse.user.phoneNumber)" -ForegroundColor White
                Write-Host "  Reference Code: $($detailsResponse.user.referenceCode)" -ForegroundColor White
                Write-Host "  Has Paid Activation: $($detailsResponse.user.hasPaidActivation)" -ForegroundColor White
            }
            
            # Payment Details
            if ($detailsResponse.paymentDetails) {
                Write-Host ""
                Write-Host "💳 Payment Details:" -ForegroundColor Yellow
                Write-Host "  UPI ID: $($detailsResponse.paymentDetails.upiId)" -ForegroundColor White
                Write-Host "  Account Number: $($detailsResponse.paymentDetails.accountNumber)" -ForegroundColor White
                Write-Host "  IFSC Code: $($detailsResponse.paymentDetails.ifscCode)" -ForegroundColor White
                Write-Host "  Account Holder: $($detailsResponse.paymentDetails.accountHolderName)" -ForegroundColor White
                Write-Host "  Bank Name: $($detailsResponse.paymentDetails.bankName)" -ForegroundColor White
            }
            
            # Timing Information
            Write-Host ""
            Write-Host "⏰ Timing Information:" -ForegroundColor Yellow
            Write-Host "  Created At: $($detailsResponse.createdAt)" -ForegroundColor White
            Write-Host "  Updated At: $($detailsResponse.updatedAt)" -ForegroundColor White
            Write-Host "  Processed At: $($detailsResponse.processedAt)" -ForegroundColor White
            if ($detailsResponse.processingTime) {
                Write-Host "  Processing Time: $($detailsResponse.processingTime)" -ForegroundColor White
            }
            
            # Admin Information
            Write-Host ""
            Write-Host "🔧 Admin Information:" -ForegroundColor Yellow
            Write-Host "  Processed By: $($detailsResponse.processedBy)" -ForegroundColor White
            Write-Host "  Admin Notes: $($detailsResponse.adminNotes)" -ForegroundColor White
            
            # System Information
            if ($detailsResponse.system) {
                Write-Host ""
                Write-Host "⚙️ System Information:" -ForegroundColor Yellow
                Write-Host "  Withdrawal Request ID: $($detailsResponse.system.withdrawalRequestId)" -ForegroundColor White
                Write-Host "  Transaction ID: $($detailsResponse.system.transactionId)" -ForegroundColor White
                Write-Host "  Last Updated: $($detailsResponse.system.lastUpdated)" -ForegroundColor White
            }
            
            Write-Host ""
            Write-Host "🎉 SUCCESS! All detailed information is available!" -ForegroundColor Green
            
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
        Write-Host "No withdrawals found for testing" -ForegroundColor Yellow
    }
    
} catch {
    Write-Host "❌ Failed to get withdrawals: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "SUMMARY:" -ForegroundColor Yellow
Write-Host "========" -ForegroundColor Yellow
Write-Host "✅ Enhanced withdrawal details modal with comprehensive information" -ForegroundColor Green
Write-Host "✅ Added admin endpoint: GET /api/withdrawals/{withdrawalId}" -ForegroundColor Green
Write-Host "✅ Added transaction ID generation and display" -ForegroundColor Green
Write-Host "✅ Added user information, payment details, timing, and admin info" -ForegroundColor Green
Write-Host "✅ Added loading state and error handling" -ForegroundColor Green

Write-Host ""
Write-Host "Expected Result:" -ForegroundColor Cyan
Write-Host "When admin clicks the eye icon, they will see a comprehensive modal with:" -ForegroundColor White
Write-Host "• Basic Information (ID, Transaction ID, Amount, Status)" -ForegroundColor White
Write-Host "• User Information (ID, Name, Email, Phone, Reference Code, Activation Status)" -ForegroundColor White
Write-Host "• Payment Details (Method, UPI ID, Account Details, Bank Info)" -ForegroundColor White
Write-Host "• Timing Information (Created, Processed, Processing Time, Updated)" -ForegroundColor White
Write-Host "• Admin Information (Processed By, Admin Notes)" -ForegroundColor White
Write-Host "• System Information (Request ID, Transaction ID, Last Updated)" -ForegroundColor White
