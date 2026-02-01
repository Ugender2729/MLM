# Railway Environment Variables Setup Guide

## Razorpay Live Keys Configuration

Your Razorpay live keys have been updated in the configuration files:
- **Key ID**: `rzp_live_AEcWKhM01jAKqu`
- **Key Secret**: `N89cllTVPqHC6CzDCXHlZhxM`

## Railway Environment Variables Setup

### Step 1: Access Railway Dashboard
1. Go to https://railway.app/
2. Login to your account
3. Navigate to your `asbackend` project

### Step 2: Set Environment Variables
In your Railway project dashboard:

1. **Click on your service** (`asbackend`)
2. **Go to "Variables" tab**
3. **Add the following environment variables:**

```bash
# Razorpay Configuration
RAZORPAY_KEY_ID=rzp_live_AEcWKhM01jAKqu
RAZORPAY_KEY_SECRET=N89cllTVPqHC6CzDCXHlZhxM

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

### Step 3: Add Variables in Railway Dashboard

**For each variable:**
1. Click **"New Variable"**
2. Enter the **Variable Name** (e.g., `RAZORPAY_KEY_ID`)
3. Enter the **Value** (e.g., `rzp_live_AEcWKhM01jAKqu`)
4. Click **"Add"**

**Required Variables:**
- `RAZORPAY_KEY_ID` = `rzp_live_AEcWKhM01jAKqu`
- `RAZORPAY_KEY_SECRET` = `N89cllTVPqHC6CzDCXHlZhxM`

### Step 4: Deploy Changes

After setting environment variables:

1. **If auto-deploy is enabled**: Push changes to GitHub
2. **Manual deploy**: 
   ```bash
   cd asbackend
   ./mvnw clean package -DskipTests
   railway up
   ```

### Step 5: Verify Deployment

Check Railway logs to ensure:
- ✅ Application starts successfully
- ✅ No configuration errors
- ✅ Razorpay keys are loaded correctly

## Testing the Configuration

### Test Payment Endpoint
```bash
curl -X POST "https://asmlmbackend-production.up.railway.app/api/payments/create-activation-order?userId=1" \
  -H "Content-Type: application/json"
```

**Expected Response:**
```json
{
  "orderId": "MLM_ACTIVATION_1_1234567890",
  "razorpayOrderId": "order_xxxxx",
  "currency": "INR",
  "amount": 100000,
  "key": "rzp_live_AEcWKhM01jAKqu",
  "status": "created",
  "message": "Payment order created successfully"
}
```

## Important Notes

### ⚠️ Live Keys Warning
- You're now using **LIVE Razorpay keys**
- This means **real payments** will be processed
- Make sure your Razorpay account is properly configured for production
- Test thoroughly before going live with real users

### 🔒 Security Considerations
- Environment variables are encrypted in Railway
- Never commit live keys to version control
- Use environment variables for all sensitive data
- Regularly rotate your API keys

### 📊 Monitoring
- Monitor Railway logs for any errors
- Check Razorpay dashboard for payment activity
- Set up alerts for failed payments
- Monitor application performance

## Troubleshooting

### Common Issues:

1. **Environment variables not loading:**
   - Restart the Railway service
   - Check variable names are exact (case-sensitive)
   - Verify no extra spaces in values

2. **Payment still failing:**
   - Check Railway logs for detailed error messages
   - Verify Razorpay account is active
   - Ensure sufficient balance in Razorpay account

3. **Deployment issues:**
   - Check build logs in Railway
   - Verify all dependencies are correct
   - Check for compilation errors

## Next Steps

1. ✅ Set environment variables in Railway
2. ✅ Deploy the updated configuration
3. ✅ Test payment endpoints
4. ✅ Monitor logs for any issues
5. ✅ Test complete payment flow in frontend

Your Razorpay integration should now work with live keys! 🎉
