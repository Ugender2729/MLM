Write-Host "Applying Database Indexes..." -ForegroundColor Cyan
Write-Host ""

# Get database credentials
$env:RAILWAY_SILENT = "1"
$vars = railway variables --json | ConvertFrom-Json

$mysqlHost = $vars.MYSQLHOST
$mysqlUser = $vars.MYSQLUSER
$mysqlPassword = $vars.MYSQLPASSWORD
$mysqlDatabase = $vars.MYSQLDATABASE

Write-Host "Database: $mysqlDatabase@$mysqlHost" -ForegroundColor Green
Write-Host ""
Write-Host "Applying indexes (this takes 2-5 minutes)..." -ForegroundColor Yellow
Write-Host ""

# Read SQL file
$sqlContent = Get-Content "COPY_THIS_SQL.sql" -Raw

# Split into individual statements and execute each
$statements = $sqlContent -split ';' | Where-Object { $_.Trim() -ne '' -and -not $_.Trim().StartsWith('--') }

$count = 0
foreach ($statement in $statements) {
    $cleanStatement = $statement.Trim()
    if ($cleanStatement -ne '') {
        $count++
        Write-Host "  Executing index $count..." -ForegroundColor Gray
        $cmd = "railway run mysql -h $mysqlHost -u $mysqlUser -p$mysqlPassword $mysqlDatabase -e `"$cleanStatement`""
        Invoke-Expression $cmd
    }
}

Write-Host ""
Write-Host "Complete! Applied $count indexes." -ForegroundColor Green
Write-Host ""
Write-Host "Verifying indexes..." -ForegroundColor Yellow
railway run mysql -h $mysqlHost -u $mysqlUser -p$mysqlPassword $mysqlDatabase -e "SELECT COUNT(*) as index_count FROM information_schema.statistics WHERE table_schema = '$mysqlDatabase' AND index_name LIKE 'idx_%';"

Write-Host ""
Write-Host "Database optimized successfully!" -ForegroundColor Green
