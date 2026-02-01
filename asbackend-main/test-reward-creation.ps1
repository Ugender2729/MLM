# Test Reward Creation API
Write-Host "🧪 Testing Reward Creation API..." -ForegroundColor Cyan

# API endpoint
$apiUrl = "https://asmlmbackend-production.up.railway.app/api/rewards"

# Test payload with valid data
$testPayload = @{
    rewardName = "Test Reward"
    rewardType = "GIFT"
    rewardValue = 100.0
    description = "Test reward for debugging"
} | ConvertTo-Json

Write-Host "📤 Sending payload:" -ForegroundColor Yellow
Write-Host $testPayload -ForegroundColor Gray

try {
    # Make the API call
    $response = Invoke-RestMethod -Uri $apiUrl -Method POST -Body $testPayload -ContentType "application/json" -ErrorAction Stop
    
    Write-Host "✅ Success! Response:" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 3 | Write-Host -ForegroundColor Green
    
} catch {
    Write-Host "❌ Error occurred:" -ForegroundColor Red
    Write-Host "Status Code: $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Red
    Write-Host "Error Message: $($_.Exception.Message)" -ForegroundColor Red
    
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response Body: $responseBody" -ForegroundColor Red
    }
}

Write-Host "`n🧪 Testing with empty reward name..." -ForegroundColor Cyan

# Test with empty reward name
$emptyPayload = @{
    rewardName = ""
    rewardType = "GIFT"
    rewardValue = 100.0
    description = "Test with empty name"
} | ConvertTo-Json

Write-Host "📤 Sending empty payload:" -ForegroundColor Yellow
Write-Host $emptyPayload -ForegroundColor Gray

try {
    $response = Invoke-RestMethod -Uri $apiUrl -Method POST -Body $emptyPayload -ContentType "application/json" -ErrorAction Stop
    
    Write-Host "✅ Success! Response:" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 3 | Write-Host -ForegroundColor Green
    
} catch {
    Write-Host "❌ Error occurred:" -ForegroundColor Red
    Write-Host "Status Code: $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Red
    Write-Host "Error Message: $($_.Exception.Message)" -ForegroundColor Red
    
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response Body: $responseBody" -ForegroundColor Red
    }
}
