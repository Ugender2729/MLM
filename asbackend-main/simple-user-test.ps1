Write-Host "Testing User Level API..." -ForegroundColor Green

$baseUrl = "https://asmlmbackend-production.up.railway.app"
$userId = 1223931

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/users/progress/$userId" -Method GET
    Write-Host "Response: $($response | ConvertTo-Json)" -ForegroundColor Yellow
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}
