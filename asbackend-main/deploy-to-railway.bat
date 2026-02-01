@echo off
echo 🚀 Complete Railway Deployment for MLM Backend
echo =============================================
echo.

REM Check if Railway CLI is installed
railway --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Railway CLI not found. Please install it first:
    echo npm install -g @railway/cli
    echo railway login
    pause
    exit /b 1
)

echo ✅ Railway CLI found
echo.

echo 📋 Setting up Environment Variables...
echo.

REM Set environment variables
railway variables set JWT_SECRET="MySuperSecretKeyForJwtTokenGeneration123456789" --service mlm-backend
railway variables set JWT_EXPIRATION="3600000" --service mlm-backend
railway variables set SENDGRID_API_KEY="YOUR_SENDGRID_API_KEY" --service mlm-backend
railway variables set MAIL_HOST="smtp.gmail.com" --service mlm-backend
railway variables set MAIL_PORT="587" --service mlm-backend
railway variables set MAIL_USERNAME="rahulmekala22@gmail.com" --service mlm-backend
railway variables set MAIL_PASSWORD="xulx wktg qvvu kbfm" --service mlm-backend
railway variables set SPRING_PROFILES_ACTIVE="railway" --service mlm-backend
railway variables set PORT="8080" --service mlm-backend

echo.
echo ✅ Environment variables set successfully!
echo.

echo 📋 Manual Steps Required:
echo Please complete these steps in Railway Dashboard:
echo.
echo 1. Go to Railway Dashboard: https://railway.app/dashboard
echo 2. Select your project: miraculous-vision
echo 3. Add GitHub service:
echo    - Click '+ Create' → 'GitHub Repo'
echo    - Select: Sony-mol/asbackend
echo    - Name: mlm-backend
echo.
echo 4. Add MySQL Database:
echo    - Click '+ Create' → 'Database' → 'MySQL'
echo    - Name: mlm-database
echo.
echo 5. Connect Database to Backend:
echo    - Go to mlm-backend service
echo    - Variables tab → Connect Database
echo    - Select mlm-database
echo.

echo 🎉 Deployment Setup Complete!
echo.
echo 📚 Additional Resources:
echo - Complete Guide: COMPLETE_DEPLOYMENT_GUIDE.md
echo - Railway Dashboard: https://railway.app/dashboard
echo - GitHub Repo: https://github.com/Sony-mol/asbackend
echo.

pause
