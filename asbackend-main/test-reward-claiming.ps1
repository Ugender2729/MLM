# Test script for reward claiming functionality
# This script tests the user reward endpoints

$baseUrl = "https://asmlmbackend-production.up.railway.app"

Write-Host "🎯 Testing User Reward Claiming System" -ForegroundColor Yellow
Write-Host "=====================================" -ForegroundColor Yellow

# Test user login first
Write-Host "`n1. Testing user login..." -ForegroundColor Cyan
$loginBody = @{
    email = "sandeep214098@gmail.com"
    password = "password123"
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/login" -Method Post -Body $loginBody -ContentType "application/json"
    $token = $loginResponse.token
    $userId = $loginResponse.user.userId
    Write-Host "✅ Login successful. User ID: $userId" -ForegroundColor Green
} catch {
    Write-Host "❌ Login failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

# Test getting user rewards
Write-Host "`n2. Testing get user rewards..." -ForegroundColor Cyan
try {
    $userRewardsResponse = Invoke-RestMethod -Uri "$baseUrl/api/userrewards/user/$userId" -Method Get -Headers $headers
    Write-Host "✅ User rewards retrieved successfully" -ForegroundColor Green
    Write-Host "   Total rewards: $($userRewardsResponse.rewards.Count)" -ForegroundColor White
    
    if ($userRewardsResponse.rewards.Count -gt 0) {
        Write-Host "   First reward: $($userRewardsResponse.rewards[0].rewardName)" -ForegroundColor White
        Write-Host "   Claimed: $($userRewardsResponse.rewards[0].isClaimed)" -ForegroundColor White
    }
} catch {
    Write-Host "❌ Failed to get user rewards: $($_.Exception.Message)" -ForegroundColor Red
}

# Test getting available rewards
Write-Host "`n3. Testing get available rewards..." -ForegroundColor Cyan
try {
    $availableRewardsResponse = Invoke-RestMethod -Uri "$baseUrl/api/userrewards/available/$userId" -Method Get -Headers $headers
    Write-Host "✅ Available rewards retrieved successfully" -ForegroundColor Green
    Write-Host "   Available rewards: $($availableRewardsResponse.availableRewards.Count)" -ForegroundColor White
    
    if ($availableRewardsResponse.availableRewards.Count -gt 0) {
        $firstAvailable = $availableRewardsResponse.availableRewards[0]
        Write-Host "   First available reward: $($firstAvailable.rewardName)" -ForegroundColor White
        Write-Host "   Level: $($firstAvailable.levelNumber)" -ForegroundColor White
        Write-Host "   Required referrals: $($firstAvailable.requiredReferrals)" -ForegroundColor White
        Write-Host "   Current referrals: $($firstAvailable.userCurrentReferrals)" -ForegroundColor White
        
        # Test claiming this reward
        Write-Host "`n4. Testing reward claiming..." -ForegroundColor Cyan
        $claimBody = @{
            userRewardId = $firstAvailable.userRewardId
        } | ConvertTo-Json
        
        try {
            $claimResponse = Invoke-RestMethod -Uri "$baseUrl/api/userrewards/claim" -Method Post -Body $claimBody -Headers $headers
            Write-Host "✅ Reward claimed successfully!" -ForegroundColor Green
            Write-Host "   Claimed reward: $($claimResponse.claimedReward.rewardName)" -ForegroundColor White
            Write-Host "   Claimed at: $($claimResponse.claimedReward.claimedAt)" -ForegroundColor White
        } catch {
            Write-Host "❌ Failed to claim reward: $($_.Exception.Message)" -ForegroundColor Red
        }
    } else {
        Write-Host "   No rewards available to claim" -ForegroundColor Yellow
    }
} catch {
    Write-Host "❌ Failed to get available rewards: $($_.Exception.Message)" -ForegroundColor Red
}

# Test reward statistics (admin only)
Write-Host "`n5. Testing reward statistics..." -ForegroundColor Cyan
try {
    $statsResponse = Invoke-RestMethod -Uri "$baseUrl/api/userrewards/stats" -Method Get -Headers $headers
    Write-Host "✅ Reward statistics retrieved successfully" -ForegroundColor Green
    Write-Host "   Total rewards: $($statsResponse.totalRewards)" -ForegroundColor White
    Write-Host "   Claimed rewards: $($statsResponse.claimedRewards)" -ForegroundColor White
    Write-Host "   Available rewards: $($statsResponse.availableRewards)" -ForegroundColor White
    Write-Host "   Claim rate: $([math]::Round($statsResponse.claimRate, 2))%" -ForegroundColor White
} catch {
    Write-Host "❌ Failed to get reward statistics: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n🎉 Reward claiming system test completed!" -ForegroundColor Green
