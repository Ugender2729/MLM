# Test Force Delete Rewards API
# This script tests the new force delete functionality for rewards

$baseUrl = "https://asmlmbackend-production.up.railway.app"

Write-Host "🧪 Testing Force Delete Rewards API" -ForegroundColor Cyan
Write-Host "Base URL: $baseUrl" -ForegroundColor Gray
Write-Host ""

# Test 1: Check references for reward ID 17
Write-Host "📋 Step 1: Checking references for Reward ID 17..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/rewards/17/references" -Method GET -ContentType "application/json"
    Write-Host "✅ References found for Reward ID 17:" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 3 | Write-Host
} catch {
    Write-Host "❌ Error checking references for Reward ID 17: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $errorResponse = $_.Exception.Response.GetResponseStream()
        $reader = New-Object System.IO.StreamReader($errorResponse)
        $errorBody = $reader.ReadToEnd()
        Write-Host "Error details: $errorBody" -ForegroundColor Red
    }
}

Write-Host ""

# Test 2: Force delete reward ID 17
Write-Host "🗑️ Step 2: Force deleting Reward ID 17..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/rewards/17/force" -Method DELETE -ContentType "application/json"
    Write-Host "✅ Successfully force deleted Reward ID 17:" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 3 | Write-Host
} catch {
    Write-Host "❌ Error force deleting Reward ID 17: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $errorResponse = $_.Exception.Response.GetResponseStream()
        $reader = New-Object System.IO.StreamReader($errorResponse)
        $errorBody = $reader.ReadToEnd()
        Write-Host "Error details: $errorBody" -ForegroundColor Red
    }
}

Write-Host ""

# Test 3: Check references for reward ID 19
Write-Host "📋 Step 3: Checking references for Reward ID 19..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/rewards/19/references" -Method GET -ContentType "application/json"
    Write-Host "✅ References found for Reward ID 19:" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 3 | Write-Host
} catch {
    Write-Host "❌ Error checking references for Reward ID 19: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $errorResponse = $_.Exception.Response.GetResponseStream()
        $reader = New-Object System.IO.StreamReader($errorResponse)
        $errorBody = $reader.ReadToEnd()
        Write-Host "Error details: $errorBody" -ForegroundColor Red
    }
}

Write-Host ""

# Test 4: Force delete reward ID 19
Write-Host "🗑️ Step 4: Force deleting Reward ID 19..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/rewards/19/force" -Method DELETE -ContentType "application/json"
    Write-Host "✅ Successfully force deleted Reward ID 19:" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 3 | Write-Host
} catch {
    Write-Host "❌ Error force deleting Reward ID 19: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $errorResponse = $_.Exception.Response.GetResponseStream()
        $reader = New-Object System.IO.StreamReader($errorResponse)
        $errorBody = $reader.ReadToEnd()
        Write-Host "Error details: $errorBody" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "🎯 Testing Complete!" -ForegroundColor Cyan
Write-Host "If all tests passed, you should now be able to delete rewards from the admin panel." -ForegroundColor Green
