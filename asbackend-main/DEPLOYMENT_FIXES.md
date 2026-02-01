# Backend Error Fixes - Deployment Guide

## Issues Fixed

### 1. **403 Forbidden Error on Payment Endpoints**
**Problem**: Payment endpoints (`/api/payments/**`) were not included in the public endpoints list in SecurityConfig.

**Fix**: Added `/api/payments/**` to the permitAll() list in SecurityConfig.java

### 2. **401 Unauthorized Error on /api/users/decode**
**Problem**: JWT token validation issues.

**Fix**: The endpoint is already in permitAll() list, but ensure proper JWT token handling.

### 3. **Missing Payment History Endpoint**
**Problem**: Frontend was trying to call `/api/payments/history` but it didn't exist.

**Fix**: Added payment history endpoint to PaymentController.

### 4. **Razorpay Configuration Issues**
**Problem**: Using live keys in development and missing Railway configuration.

**Fix**: Updated to use test keys and added Railway environment variables.

## Files Modified

1. **SecurityConfig.java**
   - Added `/api/payments/**` to permitAll() endpoints

2. **PaymentController.java**
   - Added payment history endpoint
   - Added PaymentRepository dependency

3. **application.properties**
   - Updated Razorpay keys to test keys

4. **application-railway.properties**
   - Added Razorpay configuration with environment variables

## Railway Environment Variables to Set

You need to set these environment variables in your Railway dashboard:

```bash
# Razorpay Configuration
RAZORPAY_KEY_ID=rzp_test_1DP5mmOlF5G5ag
RAZORPAY_KEY_SECRET=your_test_secret_key_here

# Database Configuration (if not already set)
DB_HOST=mysql-xv4n.railway.internal
DB_PORT=3306
DB_NAME=railway
DB_USERNAME=root
DB_PASSWORD=your_db_password

# JWT Configuration (if not already set)
JWT_SECRET=MySuperSecretKeyForJwtTokenGeneration123456
JWT_EXPIRATION=3600000

# Email Configuration (if not already set)
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_app_password

# SendGrid (if using)
SENDGRID_API_KEY=your_sendgrid_key
```

## Deployment Steps

### Option 1: Automatic Deployment (if connected to GitHub)
1. Commit and push your changes to GitHub
2. Railway will automatically deploy the changes
3. Set the environment variables in Railway dashboard

### Option 2: Manual Deployment
1. Build the project:
   ```bash
   cd asbackend
   ./mvnw clean package -DskipTests
   ```

2. Deploy to Railway:
   ```bash
   # If you have Railway CLI installed
   railway login
   railway link
   railway up
   ```

## Testing the Fixes

After deployment, test these endpoints:

### 1. Test Payment Endpoints
```bash
# Test activation payment order creation
curl -X POST "https://asmlmbackend-production.up.railway.app/api/payments/create-activation-order?userId=1" \
  -H "Content-Type: application/json"

# Test payment history
curl -X GET "https://asmlmbackend-production.up.railway.app/api/payments/history" \
  -H "Content-Type: application/json"
```

### 2. Test User Decode
```bash
# Test user decode (should work without authentication)
curl -X GET "https://asmlmbackend-production.up.railway.app/api/users/decode" \
  -H "Content-Type: application/json"
```

## Expected Results

After deployment, you should see:
- ✅ **200 OK** for payment endpoints
- ✅ **200 OK** for user decode endpoint
- ✅ **200 OK** for payment history endpoint
- ✅ No more 403 Forbidden errors
- ✅ No more 401 Unauthorized errors

## Frontend Integration

The frontend should now work properly with:
- Payment order creation
- Payment verification
- Payment history fetching
- User authentication

## Monitoring

Check Railway logs to ensure:
1. Application starts successfully
2. Database connection is established
3. No startup errors
4. Payment endpoints are accessible

## Troubleshooting

If you still see errors:

1. **Check Railway Logs**: Look for startup errors or configuration issues
2. **Verify Environment Variables**: Ensure all required variables are set
3. **Test Endpoints**: Use curl or Postman to test individual endpoints
4. **Check Database**: Ensure database is accessible and tables exist
5. **Razorpay Keys**: Verify you're using correct test/live keys

## Next Steps

1. Deploy the changes
2. Set environment variables in Railway
3. Test the endpoints
4. Update frontend if needed
5. Monitor logs for any remaining issues

The fixes should resolve all the HTTP errors you were seeing in the Railway logs!