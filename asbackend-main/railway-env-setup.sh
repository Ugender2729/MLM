#!/bin/bash

# Railway Environment Variables Setup Script
# This script helps you set up all required environment variables for your MLM backend

echo "🚀 Railway MLM Backend Environment Setup"
echo "========================================"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}This script will help you configure environment variables for your Railway deployment.${NC}"
echo ""

# Check if Railway CLI is installed
if ! command -v railway &> /dev/null; then
    echo -e "${YELLOW}⚠️  Railway CLI not found. Please install it first:${NC}"
    echo "npm install -g @railway/cli"
    echo "railway login"
    exit 1
fi

echo -e "${GREEN}✅ Railway CLI found${NC}"
echo ""

# Get project and service information
echo -e "${BLUE}Please provide the following information:${NC}"
read -p "Railway Project ID (miraculous-vision): " PROJECT_ID
read -p "Backend Service Name (mlm-backend): " SERVICE_NAME
read -p "Database Service Name (mlm-database): " DB_SERVICE_NAME

# Set defaults if empty
PROJECT_ID=${PROJECT_ID:-miraculous-vision}
SERVICE_NAME=${SERVICE_NAME:-mlm-backend}
DB_SERVICE_NAME=${DB_SERVICE_NAME:-mlm-database}

echo ""
echo -e "${BLUE}Setting up environment variables for:${NC}"
echo "Project: $PROJECT_ID"
echo "Backend Service: $SERVICE_NAME"
echo "Database Service: $DB_SERVICE_NAME"
echo ""

# JWT Configuration
echo -e "${YELLOW}🔐 JWT Configuration${NC}"
read -p "JWT Secret (leave empty for auto-generated): " JWT_SECRET
read -p "JWT Expiration (3600000): " JWT_EXPIRATION

JWT_SECRET=${JWT_SECRET:-$(openssl rand -base64 32)}
JWT_EXPIRATION=${JWT_EXPIRATION:-3600000}

# SendGrid Configuration
echo ""
echo -e "${YELLOW}📧 SendGrid Configuration${NC}"
read -p "SendGrid API Key: " SENDGRID_API_KEY

# Email Configuration
echo ""
echo -e "${YELLOW}📮 Email Configuration${NC}"
read -p "Email Username (Gmail): " MAIL_USERNAME
read -p "Email App Password: " MAIL_PASSWORD

# Application Configuration
echo ""
echo -e "${YELLOW}⚙️  Application Configuration${NC}"
read -p "Port (8080): " PORT
PORT=${PORT:-8080}

echo ""
echo -e "${GREEN}🚀 Setting up environment variables...${NC}"

# Set environment variables for backend service
railway variables set JWT_SECRET="$JWT_SECRET" --service $SERVICE_NAME
railway variables set JWT_EXPIRATION="$JWT_EXPIRATION" --service $SERVICE_NAME
railway variables set SENDGRID_API_KEY="$SENDGRID_API_KEY" --service $SERVICE_NAME
railway variables set MAIL_HOST="smtp.gmail.com" --service $SERVICE_NAME
railway variables set MAIL_PORT="587" --service $SERVICE_NAME
railway variables set MAIL_USERNAME="$MAIL_USERNAME" --service $SERVICE_NAME
railway variables set MAIL_PASSWORD="$MAIL_PASSWORD" --service $SERVICE_NAME
railway variables set SPRING_PROFILES_ACTIVE="railway" --service $SERVICE_NAME
railway variables set PORT="$PORT" --service $SERVICE_NAME

echo ""
echo -e "${GREEN}✅ Environment variables set successfully!${NC}"
echo ""
echo -e "${BLUE}📋 Summary of configured variables:${NC}"
echo "JWT_SECRET: [HIDDEN]"
echo "JWT_EXPIRATION: $JWT_EXPIRATION"
echo "SENDGRID_API_KEY: [HIDDEN]"
echo "MAIL_HOST: smtp.gmail.com"
echo "MAIL_PORT: 587"
echo "MAIL_USERNAME: $MAIL_USERNAME"
echo "MAIL_PASSWORD: [HIDDEN]"
echo "SPRING_PROFILES_ACTIVE: railway"
echo "PORT: $PORT"
echo ""
echo -e "${YELLOW}📝 Next steps:${NC}"
echo "1. Deploy your application"
echo "2. Check the logs for any issues"
echo "3. Test the health endpoint: https://your-app.railway.app/health"
echo "4. Access Swagger UI: https://your-app.railway.app/swagger-ui.html"
echo ""
echo -e "${GREEN}🎉 Setup complete!${NC}"
