# Railway Deployment Fix

## Issue Identified
The deployment is failing because of Dockerfile issues with Maven dependency resolution.

## Solutions Applied

### 1. Fixed Dockerfile
- Removed problematic `mvn dependency:go-offline -B` command
- Simplified the build process
- Copy source code before building

### 2. Created Alternative Dockerfile
- `Dockerfile.railway` - Simplified version for Railway
- More reliable build process

## Deployment Options

### Option 1: Use Fixed Dockerfile
The main `Dockerfile` has been fixed and should work now.

### Option 2: Use Railway Dockerfile
If the main Dockerfile still fails, use `Dockerfile.railway`:

1. Rename current Dockerfile: `mv Dockerfile Dockerfile.backup`
2. Rename Railway Dockerfile: `mv Dockerfile.railway Dockerfile`
3. Deploy

### Option 3: Use Nixpacks (Recommended)
Railway can auto-detect Java/Maven projects. You can:

1. Delete the Dockerfile
2. Let Railway use Nixpacks auto-detection
3. Railway will automatically build your Spring Boot app

## Environment Variables Required

Make sure these are set in Railway dashboard:

```bash
# Razorpay Configuration
RAZORPAY_KEY_ID=rzp_live_AEcWKhM01jAKqu
RAZORPAY_KEY_SECRET=N89cllTVPqHC6CzDCXHlZhxM

# Database Configuration
DB_HOST=mysql-xv4n.railway.internal
DB_PORT=3306
DB_NAME=railway
DB_USERNAME=root
DB_PASSWORD=your_db_password

# JWT Configuration
JWT_SECRET=MySuperSecretKeyForJwtTokenGeneration123456
JWT_EXPIRATION=3600000

# Email Configuration
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=rahulmekala22@gmail.com
MAIL_PASSWORD=xulx wktg qvvu kbfm

# SendGrid
SENDGRID_API_KEY=YOUR_SENDGRID_API_KEY
```

## Quick Fix Commands

### If using Dockerfile:
```bash
cd asbackend
git add .
git commit -m "Fix Dockerfile for Railway deployment"
git push
```

### If using Nixpacks:
```bash
cd asbackend
rm Dockerfile
git add .
git commit -m "Remove Dockerfile, use Nixpacks"
git push
```

## Testing After Deployment

1. Check Railway logs for successful startup
2. Test health endpoint: `https://your-app.railway.app/health`
3. Test payment endpoint: `https://your-app.railway.app/api/payments/create-activation-order?userId=1`

## Expected Results

- ✅ Build completes successfully
- ✅ Application starts without errors
- ✅ Health check passes
- ✅ Payment endpoints work
- ✅ Razorpay integration functional

The deployment should now work! 🚀
