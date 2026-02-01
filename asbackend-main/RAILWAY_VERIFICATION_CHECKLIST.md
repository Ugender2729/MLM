# Railway Dashboard Verification Checklist

## 🔍 **What to Check in Your Railway Dashboard**

### 1. **Project Overview**
- [ ] Project name: `asmlmbackend` or similar
- [ ] Service is running and healthy
- [ ] No deployment errors in recent builds

### 2. **Environment Variables** (CRITICAL)
Go to your service → **Variables** tab and verify these are set:

#### **Required Variables:**
```bash
# Razorpay Configuration (MUST BE SET)
RAZORPAY_KEY_ID=rzp_live_AEcWKhM01jAKqu
RAZORPAY_KEY_SECRET=N89cllTVPqHC6CzDCXHlZhxM

# Database Configuration
DB_HOST=mysql-xv4n.railway.internal
DB_PORT=3306
DB_NAME=railway
DB_USERNAME=root
DB_PASSWORD=[your_db_password]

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

# Spring Profile
SPRING_PROFILES_ACTIVE=railway
```

### 3. **Deployment Settings**
- [ ] **Builder**: Should be `DOCKERFILE` or `nixpacks`
- [ ] **Health Check Path**: `/health`
- [ ] **Port**: `8080`
- [ ] **Restart Policy**: `ON_FAILURE`

### 4. **Database Service**
- [ ] MySQL service is running
- [ ] Database connection is healthy
- [ ] No connection errors in logs

### 5. **Build Logs**
Check recent deployment logs for:
- [ ] ✅ Build completed successfully
- [ ] ✅ Application started without errors
- [ ] ✅ Health check passing
- [ ] ❌ No Maven build errors
- [ ] ❌ No dependency resolution issues

### 6. **Runtime Logs**
Check application logs for:
- [ ] ✅ Spring Boot application started
- [ ] ✅ Database connection established
- [ ] ✅ Razorpay configuration loaded
- [ ] ❌ No authentication errors
- [ ] ❌ No missing environment variables

## 🧪 **Test Endpoints**

### Health Check
```bash
curl https://asmlmbackend-production.up.railway.app/health
```
**Expected**: `{"status":"UP"}`

### Payment Test
```bash
curl -X POST "https://asmlmbackend-production.up.railway.app/api/payments/create-activation-order?userId=1"
```
**Expected**: Payment order creation response

### Swagger UI
Visit: `https://asmlmbackend-production.up.railway.app/swagger-ui.html`
**Expected**: API documentation loads

## 🚨 **Common Issues to Look For**

### 1. **Missing Environment Variables**
- Error: `Could not resolve placeholder 'RAZORPAY_KEY_ID'`
- **Fix**: Add missing variables in Railway dashboard

### 2. **Database Connection Issues**
- Error: `Connection refused` or `Access denied`
- **Fix**: Check database credentials and connection string

### 3. **Build Failures**
- Error: `Maven build failed`
- **Fix**: Check Dockerfile and dependencies

### 4. **Port Issues**
- Error: `Port already in use`
- **Fix**: Ensure PORT environment variable is set to 8080

## 📋 **Quick Fix Commands**

If you find issues, you can:

### 1. **Redeploy with Fixed Configuration**
```bash
cd asbackend
git add .
git commit -m "Fix Railway configuration"
git push
```

### 2. **Force Redeploy**
In Railway dashboard:
- Go to **Deployments**
- Click **Redeploy** on latest deployment

### 3. **Check Logs**
- Go to **Logs** tab in Railway dashboard
- Look for error messages
- Check both build and runtime logs

## ✅ **Success Indicators**

Your deployment is successful when:
- [ ] Health check returns `200 OK`
- [ ] Payment endpoints respond correctly
- [ ] No errors in Railway logs
- [ ] Application starts within 2-3 minutes
- [ ] Database connection is established
- [ ] Razorpay configuration is loaded

## 🎯 **Next Steps After Verification**

1. **If everything looks good**: Test the frontend integration
2. **If issues found**: Follow the troubleshooting steps above
3. **If still failing**: Check the specific error messages in logs

Your Railway deployment should be working perfectly with the current configuration! 🚀
