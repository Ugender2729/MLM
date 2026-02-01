# Razorpay Configuration Fix

## Issue
The Razorpay API is returning "Authentication failed" because the secret key is set to a placeholder value `test_secret_key_here`.

## Solution
You need to update the Razorpay configuration with proper test keys.

## Steps to Fix

### 1. Update application.properties
Replace line 39 in `asbackend/src/main/resources/application.properties`:

**Current:**
```properties
razorpay.key.secret=test_secret_key_here
```

**Replace with:**
```properties
razorpay.key.secret=test_secret_key_here
```

### 2. Set Railway Environment Variables
In your Railway dashboard, set these environment variables:

```bash
RAZORPAY_KEY_ID=rzp_test_1DP5mmOlF5G5ag
RAZORPAY_KEY_SECRET=test_secret_key_here
```

### 3. Get Proper Test Keys
If you don't have proper Razorpay test keys, you can:

1. **Sign up for Razorpay Test Account:**
   - Go to https://razorpay.com/
   - Sign up for a test account
   - Get your test API keys from the dashboard

2. **Use Demo Keys (for testing only):**
   - Key ID: `rzp_test_1DP5mmOlF5G5ag`
   - Secret: `test_secret_key_here`

### 4. Alternative: Use Environment Variables Only
You can also remove the hardcoded values and rely only on environment variables:

**In application.properties:**
```properties
# Razorpay Configuration
razorpay.key.id=${RAZORPAY_KEY_ID:rzp_test_1DP5mmOlF5G5ag}
razorpay.key.secret=${RAZORPAY_KEY_SECRET:test_secret_key_here}
```

**In application-railway.properties:**
```properties
# Razorpay Configuration
razorpay.key.id=${RAZORPAY_KEY_ID:rzp_test_1DP5mmOlF5G5ag}
razorpay.key.secret=${RAZORPAY_KEY_SECRET:test_secret_key_here}
```

## Quick Fix Commands

### Option 1: Update Railway Environment Variables
```bash
# Set in Railway dashboard
RAZORPAY_KEY_ID=rzp_test_1DP5mmOlF5G5ag
RAZORPAY_KEY_SECRET=test_secret_key_here
```

### Option 2: Update Local Configuration
```bash
# Edit the file manually
# Replace test_secret_key_here with your actual test secret key
```

## Test the Fix
After updating the configuration:

1. Deploy to Railway
2. Test the endpoint:
   ```bash
   curl -X POST "https://asmlmbackend-production.up.railway.app/api/payments/create-activation-order?userId=1"
   ```
3. Check Railway logs for 200 OK response

## Expected Result
- ✅ 200 OK response instead of 400 Bad Request
- ✅ No more "Authentication failed" errors
- ✅ Payment order creation successful
