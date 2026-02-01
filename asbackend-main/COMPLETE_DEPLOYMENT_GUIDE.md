# Complete Railway Deployment Guide - MLM Backend

## 🚀 Step-by-Step Deployment Instructions

### Prerequisites
- Railway account (you already have this)
- GitHub repository: `Sony-mol/asbackend` (already exists)
- Railway project: `miraculous-vision` (already exists)

---

## Step 1: Create Backend Service from GitHub

### Via Railway Dashboard:
1. **Go to Railway Dashboard**
   - Navigate to: https://railway.app/dashboard
   - Select your project: `miraculous-vision`

2. **Add Backend Service**
   - Click the **"+ Create"** button
   - Select **"GitHub Repo"**
   - Choose repository: `Sony-mol/asbackend`
   - Service name: `mlm-backend`
   - Click **"Deploy"**

### Via Railway CLI (Alternative):
```bash
# Install Railway CLI if not already installed
npm install -g @railway/cli

# Login to Railway
railway login

# Link to your project
railway link

# Deploy from GitHub
railway up
```

---

## Step 2: Add MySQL Database Service

### Via Railway Dashboard:
1. **Add Database Service**
   - In the same project, click **"+ Create"** again
   - Select **"Database"** → **"MySQL"**
   - Service name: `mlm-database`
   - Click **"Deploy"**

### Via Railway CLI (Alternative):
```bash
# Add MySQL database
railway add mysql
```

---

## Step 3: Configure Environment Variables

### Method 1: Via Railway Dashboard

1. **Go to Backend Service Settings**
   - Click on your `mlm-backend` service
   - Go to **"Variables"** tab

2. **Add Required Variables**
   Copy and paste these exact variables:

   ```
   # JWT Configuration
   JWT_SECRET=MySuperSecretKeyForJwtTokenGeneration123456789
   JWT_EXPIRATION=3600000
   
   # SendGrid Configuration
   SENDGRID_API_KEY=YOUR_SENDGRID_API_KEY
   
   # Email Configuration
   MAIL_HOST=smtp.gmail.com
   MAIL_PORT=587
   MAIL_USERNAME=rahulmekala22@gmail.com
   MAIL_PASSWORD=xulx wktg qvvu kbfm
   
   # Application Configuration
   SPRING_PROFILES_ACTIVE=railway
   PORT=8080
   ```

3. **Database Variables (Auto-Connected)**
   Railway will automatically provide these when you connect the database:
   - `DATABASE_URL`
   - `DB_USERNAME`
   - `DB_PASSWORD`
   - `DB_HOST`
   - `DB_PORT`
   - `DB_NAME`

### Method 2: Via Railway CLI

```bash
# Set JWT variables
railway variables set JWT_SECRET="MySuperSecretKeyForJwtTokenGeneration123456789" --service mlm-backend
railway variables set JWT_EXPIRATION="3600000" --service mlm-backend

# Set SendGrid variables
railway variables set SENDGRID_API_KEY="YOUR_SENDGRID_API_KEY" --service mlm-backend

# Set Email variables
railway variables set MAIL_HOST="smtp.gmail.com" --service mlm-backend
railway variables set MAIL_PORT="587" --service mlm-backend
railway variables set MAIL_USERNAME="rahulmekala22@gmail.com" --service mlm-backend
railway variables set MAIL_PASSWORD="xulx wktg qvvu kbfm" --service mlm-backend

# Set Application variables
railway variables set SPRING_PROFILES_ACTIVE="railway" --service mlm-backend
railway variables set PORT="8080" --service mlm-backend
```

---

## Step 4: Connect Database to Backend

### Via Railway Dashboard:
1. **Connect Services**
   - Go to your `mlm-backend` service
   - In the **"Variables"** tab
   - Railway should automatically detect the database
   - If not, click **"Connect Database"** and select `mlm-database`

### Via Railway CLI:
```bash
# Connect database to backend service
railway connect mlm-database --service mlm-backend
```

---

## Step 5: Deploy and Monitor

### Deploy:
1. **Automatic Deployment**
   - Railway will automatically build and deploy your application
   - Monitor the build logs in the Railway dashboard

2. **Manual Deploy (if needed)**
   ```bash
   railway up --service mlm-backend
   ```

### Monitor Deployment:
1. **Check Build Logs**
   - Go to your `mlm-backend` service
   - Click on **"Deployments"** tab
   - Monitor the build process

2. **Check Service Logs**
   - Click on **"Logs"** tab
   - Look for any errors or issues

---

## Step 6: Test Your Deployment

### Test Endpoints:
1. **Health Check**
   ```
   GET https://your-app.railway.app/health
   ```

2. **Swagger UI**
   ```
   https://your-app.railway.app/swagger-ui.html
   ```

3. **API Documentation**
   ```
   https://your-app.railway.app/api-docs
   ```

### Test API Endpoints:
1. **Get All Products**
   ```
   GET https://your-app.railway.app/api/products
   ```

2. **Register User**
   ```
   POST https://your-app.railway.app/api/users/register
   Content-Type: application/json
   
   {
     "name": "Test User",
     "email": "test@example.com",
     "phone": "1234567890",
     "password": "password123",
     "referralCode": "REF123"
   }
   ```

---

## Step 7: Verify Database Connection

### Check Database:
1. **Via Railway Dashboard**
   - Go to `mlm-database` service
   - Click **"Query"** tab
   - Run: `SHOW TABLES;`

2. **Via Railway CLI**
   ```bash
   railway connect mlm-database
   mysql -h $DB_HOST -u $DB_USERNAME -p$DB_PASSWORD $DB_NAME -e "SHOW TABLES;"
   ```

---

## Troubleshooting

### Common Issues and Solutions:

1. **Build Failures**
   - Check Java version (should be 17)
   - Verify Maven dependencies
   - Check build logs for specific errors

2. **Database Connection Issues**
   - Verify `DATABASE_URL` format
   - Check database service is running
   - Ensure database variables are properly set

3. **Email Service Issues**
   - Verify SendGrid API key
   - Check Gmail app password
   - Test email configuration

4. **Application Startup Issues**
   - Check application logs
   - Verify all environment variables
   - Ensure proper Spring profile activation

### Useful Commands:
```bash
# Check service status
railway status

# View logs
railway logs --service mlm-backend

# Check variables
railway variables --service mlm-backend

# Restart service
railway restart --service mlm-backend
```

---

## Expected Results

After successful deployment, you should have:

1. ✅ **Backend Service** running on Railway
2. ✅ **MySQL Database** connected and accessible
3. ✅ **All Environment Variables** properly configured
4. ✅ **Health Check** endpoint responding
5. ✅ **Swagger UI** accessible
6. ✅ **API Endpoints** working correctly

### Your MLM System Features:
- 🛍️ Product Management (4 initial products)
- 👥 User Registration with OTP
- 🛒 Order Management System
- 💳 Payment Processing
- 🎯 Referral System (50rs bonuses)
- 📈 Progress Tracking

---

## Next Steps

1. **Test all API endpoints**
2. **Verify database tables are created**
3. **Test user registration flow**
4. **Test order creation and payment**
5. **Test referral system**
6. **Set up monitoring and alerts**

Your MLM backend is now ready for production use! 🎉
