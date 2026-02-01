# Railway Deployment Guide for MLM Backend

## Overview
This guide will help you deploy your Spring Boot MLM application to Railway with MySQL database and all necessary environment variables.

## Step 1: Create Railway Service from GitHub

1. **Go to Railway Dashboard**
   - Navigate to your "miraculous-vision" project
   - Click on "Architecture" tab

2. **Add New Service**
   - Click the "+ Create" button
   - Select "GitHub Repo"
   - Choose your repository: `Sony-mol/asbackend`
   - Railway will automatically detect it's a Java/Maven project

3. **Service Configuration**
   - Service name: `mlm-backend` (or your preferred name)
   - Railway will use the `railway.json` configuration automatically

## Step 2: Add MySQL Database Service

1. **Add Database Service**
   - In the same project, click "+ Create" again
   - Select "Database" → "MySQL"
   - Service name: `mlm-database`

2. **Database Configuration**
   - Railway will automatically create a MySQL database
   - Note the connection details (they'll be available as environment variables)

## Step 3: Configure Environment Variables

### Database Environment Variables
Railway automatically provides these for MySQL service:
- `DATABASE_URL` - Complete database connection string
- `DB_USERNAME` - Database username
- `DB_PASSWORD` - Database password
- `DB_HOST` - Database host
- `DB_PORT` - Database port
- `DB_NAME` - Database name

### Application Environment Variables
Add these to your backend service:

#### JWT Configuration
```
JWT_SECRET=YourSuperSecretJWTKeyForProduction123456789
JWT_EXPIRATION=3600000
```

#### SendGrid Email Configuration
```
SENDGRID_API_KEY=SG.your_actual_sendgrid_api_key_here
```

#### Email Configuration
```
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_app_password_here
```

#### Application Configuration
```
SPRING_PROFILES_ACTIVE=railway
PORT=8080
```

## Step 4: Connect Services

1. **Link Database to Backend**
   - In your backend service settings
   - Go to "Variables" tab
   - Railway should automatically detect and link the database variables
   - If not, manually add the database connection variables

2. **Verify Environment Variables**
   - Ensure all required variables are set
   - Check that `DATABASE_URL` is properly formatted

## Step 5: Deploy and Test

1. **Deploy**
   - Railway will automatically build and deploy your application
   - Monitor the build logs for any issues

2. **Test Endpoints**
   - Health check: `https://your-app.railway.app/health`
   - Swagger UI: `https://your-app.railway.app/swagger-ui.html`
   - API docs: `https://your-app.railway.app/api-docs`

## Environment Variables Summary

### Required Variables for Backend Service:
```
# Database (Auto-provided by Railway MySQL service)
DATABASE_URL=mysql://username:password@host:port/database
DB_USERNAME=root
DB_PASSWORD=generated_password
DB_HOST=host.railway.internal
DB_PORT=3306
DB_NAME=railway

# JWT Security
JWT_SECRET=YourSuperSecretJWTKeyForProduction123456789
JWT_EXPIRATION=3600000

# SendGrid Email
SENDGRID_API_KEY=SG.your_actual_sendgrid_api_key_here

# Email Configuration
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_app_password_here

# Application
SPRING_PROFILES_ACTIVE=railway
PORT=8080
```

## Troubleshooting

### Common Issues:
1. **Build Failures**: Check Maven dependencies and Java version
2. **Database Connection**: Verify `DATABASE_URL` format
3. **Email Issues**: Check SendGrid API key and email credentials
4. **Health Check**: Ensure `/health` endpoint is accessible

### Logs:
- Check Railway service logs for detailed error messages
- Use Railway's log explorer for real-time monitoring

## Security Notes:
- Never commit sensitive environment variables to Git
- Use Railway's environment variable system for all secrets
- Rotate API keys and passwords regularly
- Use strong JWT secrets for production

## Next Steps:
1. Set up custom domain (optional)
2. Configure SSL certificates
3. Set up monitoring and alerts
4. Configure backup strategies for database
