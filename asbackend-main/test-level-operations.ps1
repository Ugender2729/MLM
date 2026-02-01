# Test Level Operations Script
# Tests: Create Level → Delete Level

Write-Host "🚀 TESTING LEVEL OPERATIONS" -ForegroundColor Cyan
Write-Host "===========================" -ForegroundColor Cyan

$baseUrl = "https://asmlmbackend-production.up.railway.app"

# Step 1: Get existing levels
Write-Host "`n1. GETTING EXISTING LEVELS..." -ForegroundColor Cyan
try {
    $levels = Invoke-RestMethod -Uri "$baseUrl/api/levels" -Method GET
    Write-Host "✅ Found $($levels.Count) existing levels" -ForegroundColor Green
    $levels | ForEach-Object { Write-Host "   - Level $($_.id): $($_.levelNumber) (Tier $($_.tierId), Referrals: $($_.requiredReferrals))" -ForegroundColor Gray }
} catch {
    Write-Host "❌ Failed to get levels: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Step 2: Get existing tiers to use for new level
Write-Host "`n2. GETTING EXISTING TIERS..." -ForegroundColor Cyan
try {
    $tiers = Invoke-RestMethod -Uri "$baseUrl/api/tiers" -Method GET
    Write-Host "✅ Found $($tiers.Count) existing tiers" -ForegroundColor Green
    $tiers | ForEach-Object { Write-Host "   - Tier $($_.id): $($_.name)" -ForegroundColor Gray }
    
    # Use the first tier for our test level
    $testTierId = $tiers[0].id
    Write-Host "   Using Tier $testTierId for new level" -ForegroundColor Yellow
} catch {
    Write-Host "❌ Failed to get tiers: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Step 3: Get existing rewards to use for new level
Write-Host "`n3. GETTING EXISTING REWARDS..." -ForegroundColor Cyan
try {
    $rewards = Invoke-RestMethod -Uri "$baseUrl/api/rewards" -Method GET
    Write-Host "✅ Found $($rewards.Count) existing rewards" -ForegroundColor Green
    $rewards | ForEach-Object { Write-Host "   - Reward $($_.id): $($_.rewardName)" -ForegroundColor Gray }
    
    # Use the first reward for our test level
    $testRewardId = $rewards[0].id
    Write-Host "   Using Reward $testRewardId for new level" -ForegroundColor Yellow
} catch {
    Write-Host "❌ Failed to get rewards: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Step 4: Create a new test level
Write-Host "`n4. CREATING NEW TEST LEVEL..." -ForegroundColor Cyan
$newLevelBody = @{
    levelNumber = 99
    requiredReferrals = 15
    tierId = $testTierId
    rewardId = $testRewardId
} | ConvertTo-Json

try {
    $newLevel = Invoke-RestMethod -Uri "$baseUrl/api/levels" -Method POST -Body $newLevelBody -ContentType "application/json"
    Write-Host "✅ New level created successfully!" -ForegroundColor Green
    Write-Host "   Level ID: $($newLevel.id)" -ForegroundColor Green
    Write-Host "   Level Number: $($newLevel.levelNumber)" -ForegroundColor Green
    Write-Host "   Required Referrals: $($newLevel.requiredReferrals)" -ForegroundColor Green
    Write-Host "   Tier ID: $($newLevel.tierId)" -ForegroundColor Green
    Write-Host "   Reward ID: $($newLevel.rewardId)" -ForegroundColor Green
    
    $newLevelId = $newLevel.id
} catch {
    Write-Host "❌ Failed to create level: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response Body: $responseBody" -ForegroundColor Red
    }
    exit 1
}

# Step 5: Verify the new level exists
Write-Host "`n5. VERIFYING NEW LEVEL EXISTS..." -ForegroundColor Cyan
try {
    $createdLevel = Invoke-RestMethod -Uri "$baseUrl/api/levels/$newLevelId" -Method GET
    Write-Host "✅ Level verification successful!" -ForegroundColor Green
    Write-Host "   Level $($createdLevel.id): $($createdLevel.levelNumber) (Tier $($createdLevel.tierId), Referrals: $($createdLevel.requiredReferrals))" -ForegroundColor Green
} catch {
    Write-Host "❌ Failed to verify level: $($_.Exception.Message)" -ForegroundColor Red
}

# Step 6: Delete the test level
Write-Host "`n6. DELETING TEST LEVEL..." -ForegroundColor Cyan
try {
    $deleteResponse = Invoke-RestMethod -Uri "$baseUrl/api/levels/$newLevelId" -Method DELETE
    Write-Host "✅ Level deleted successfully!" -ForegroundColor Green
} catch {
    Write-Host "❌ Failed to delete level: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response Body: $responseBody" -ForegroundColor Red
    }
}

# Step 7: Verify the level was deleted
Write-Host "`n7. VERIFYING LEVEL DELETION..." -ForegroundColor Cyan
try {
    $deletedLevel = Invoke-RestMethod -Uri "$baseUrl/api/levels/$newLevelId" -Method GET
    Write-Host "❌ Level still exists - deletion may have failed" -ForegroundColor Red
} catch {
    if ($_.Exception.Response.StatusCode -eq 404) {
        Write-Host "✅ Level successfully deleted (404 Not Found)" -ForegroundColor Green
    } else {
        Write-Host "❌ Unexpected error verifying deletion: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host "`n🎉 LEVEL OPERATIONS TEST COMPLETED!" -ForegroundColor Cyan
