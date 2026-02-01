# ============================================
# Apply Indexes One by One via Railway
# ============================================
# Since mysql client isn't available,
# this uses Railway's plugin system
# ============================================

Write-Host ""
Write-Host "🚀 Applying Indexes via Railway Plugin" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Make sure we're linked to MySQL service
Write-Host "📋 Linking to MySQL service..." -ForegroundColor Yellow
railway link

# List of all indexes to create
$indexes = @(
    "CREATE INDEX IF NOT EXISTS idx_users_status ON users(status);",
    "CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);",
    "CREATE INDEX IF NOT EXISTS idx_users_reference_code ON users(reference_code);",
    "CREATE INDEX IF NOT EXISTS idx_users_phone_number ON users(phone_number);",
    "CREATE INDEX IF NOT EXISTS idx_users_referred_by_user_id ON users(referred_by_user_id);",
    "CREATE INDEX IF NOT EXISTS idx_users_tier_id ON users(tier_id);",
    "CREATE INDEX IF NOT EXISTS idx_users_level_id ON users(level_id);",
    "CREATE INDEX IF NOT EXISTS idx_users_created_at ON users(created_at);",
    "CREATE INDEX IF NOT EXISTS idx_users_status_tier ON users(status, tier_id);",
    "CREATE INDEX IF NOT EXISTS idx_users_status_created ON users(status, created_at);",
    "CREATE INDEX IF NOT EXISTS idx_commissions_referrer_id ON commissions(referrer_id);",
    "CREATE INDEX IF NOT EXISTS idx_commissions_user_id ON commissions(user_id);",
    "CREATE INDEX IF NOT EXISTS idx_commissions_status ON commissions(status);",
    "CREATE INDEX IF NOT EXISTS idx_commissions_created_at ON commissions(created_at);",
    "CREATE INDEX IF NOT EXISTS idx_commissions_referrer_status ON commissions(referrer_id, status);",
    "CREATE INDEX IF NOT EXISTS idx_payments_user_id ON payments(user_id);",
    "CREATE INDEX IF NOT EXISTS idx_payments_status ON payments(status);",
    "CREATE INDEX IF NOT EXISTS idx_payments_created_at ON payments(created_at);",
    "CREATE INDEX IF NOT EXISTS idx_payments_user_status ON payments(user_id, status);",
    "CREATE INDEX IF NOT EXISTS idx_orders_user_id ON orders(user_id);",
    "CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status);",
    "CREATE INDEX IF NOT EXISTS idx_orders_created_at ON orders(created_at);",
    "CREATE INDEX IF NOT EXISTS idx_wallets_user_id ON wallets(user_id);",
    "CREATE INDEX IF NOT EXISTS idx_wallet_transactions_wallet_id ON wallet_transactions(wallet_id);",
    "CREATE INDEX IF NOT EXISTS idx_wallet_transactions_type ON wallet_transactions(transaction_type);",
    "CREATE INDEX IF NOT EXISTS idx_withdrawals_user_id ON withdrawals(user_id);",
    "CREATE INDEX IF NOT EXISTS idx_withdrawals_status ON withdrawals(status);",
    "CREATE INDEX IF NOT EXISTS idx_withdrawals_created_at ON withdrawals(created_at);",
    "CREATE INDEX IF NOT EXISTS idx_activity_logs_user_id ON activity_logs(user_id);",
    "CREATE INDEX IF NOT EXISTS idx_activity_logs_action_type ON activity_logs(action_type);",
    "CREATE INDEX IF NOT EXISTS idx_activity_logs_created_at ON activity_logs(created_at);",
    "CREATE INDEX IF NOT EXISTS idx_tiers_name ON tiers(name);",
    "CREATE INDEX IF NOT EXISTS idx_levels_tier_id ON levels(tier_id);",
    "CREATE INDEX IF NOT EXISTS idx_rewards_tier_id ON rewards(tier_id);",
    "CREATE INDEX IF NOT EXISTS idx_user_rewards_user_id ON user_rewards(user_id);",
    "CREATE INDEX IF NOT EXISTS idx_user_rewards_status ON user_rewards(status);"
)

Write-Host "📊 Will create $($indexes.Count) indexes" -ForegroundColor Cyan
Write-Host ""

$confirm = Read-Host "Continue? (yes/no)"
if ($confirm -ne "yes") {
    Write-Host "Cancelled" -ForegroundColor Yellow
    exit 0
}

Write-Host ""
Write-Host "⚙️  Creating indexes..." -ForegroundColor Yellow
Write-Host "  This will take 2-5 minutes..." -ForegroundColor Gray
Write-Host ""

# Save all SQL to a file
$allSQL = $indexes -join "`n"
$allSQL | Out-File -FilePath "indexes_to_apply.sql" -Encoding ASCII

# Try to execute via Railway
Write-Host "Attempting to execute SQL..." -ForegroundColor Gray

# Use Railway's run command with the database
railway run sh -c 'cat indexes_to_apply.sql | mysql -h $MYSQL_HOST -u $MYSQL_USER -p$MYSQL_PASSWORD $MYSQL_DATABASE'

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "✅ Indexes applied successfully!" -ForegroundColor Green
    Write-Host ""
} else {
    Write-Host ""
    Write-Host "⚠️  Automated method didn't work" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "📋 MANUAL SOLUTION:" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Since Railway Query tab and MySQL client aren't available," -ForegroundColor Yellow
    Write-Host "I'll provide you with Railway API credentials to use a web-based MySQL tool:" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Run this command to get your database URL:" -ForegroundColor White
    Write-Host "  railway variables | findstr MYSQL" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Then use one of these free online MySQL clients:" -ForegroundColor White
    Write-Host "  1. phpMyAdmin" -ForegroundColor Gray
    Write-Host "  2. Adminer (https://www.adminer.org/)" -ForegroundColor Gray
    Write-Host "  3. TablePlus (https://tableplus.com/)" -ForegroundColor Gray
    Write-Host ""
}

# Cleanup
if (Test-Path "indexes_to_apply.sql") {
    Remove-Item "indexes_to_apply.sql"
}

Write-Host "🎉 Done!" -ForegroundColor Green
Write-Host ""

