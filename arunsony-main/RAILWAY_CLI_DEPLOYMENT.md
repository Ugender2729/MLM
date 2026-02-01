# Railway CLI Deployment Guide

This guide explains how to deploy the `arunsony` project to Railway using the CLI after fixing the build issue.

## Issue Fixed

The deployment was failing because:
- **Error**: `expo export:web can only be used with Webpack. Use expo export for other bundlers.`
- **Cause**: `expo export:web` is deprecated in Expo SDK 53
- **Fix**: Updated to use `npx expo export --platform web` which is the correct command for Expo SDK 53

## Changes Made

1. **package.json**: Updated build scripts:
   ```json
   "build:web": "npx expo export --platform web"
   ```

2. **Dockerfile**: Updated to use `dist/` directory (default Expo export output):
   ```dockerfile
   COPY --from=builder /app/dist /usr/share/nginx/html
   ```

## Prerequisites

1. **Node.js** installed (v18+)
2. **Git** installed
3. **Railway Account** - Sign up at [railway.app](https://railway.app)

## Installation

### Install Railway CLI

**Option 1: Using npm (Recommended)**
```bash
npm install -g @railway/cli
```

**Option 2: Using PowerShell (Windows)**
```powershell
# Using Scoop
scoop install railway

# Or using npm
npm install -g @railway/cli
```

**Option 3: Using Homebrew (macOS)**
```bash
brew install railway
```

### Verify Installation
```bash
railway --version
```

## Authentication

Login to Railway:
```bash
railway login
```

This will open a browser window for authentication.

## Deployment Methods

### Method 1: Using the Deployment Script (Easiest)

1. Navigate to the project directory:
   ```powershell
   cd arunsony
   ```

2. Run the deployment script:
   ```powershell
   .\deploy-railway.ps1
   ```

3. Follow the prompts to link/create a project and deploy.

### Method 2: Manual CLI Deployment

1. **Navigate to project directory:**
   ```bash
   cd arunsony
   ```

2. **Link to existing project or create new:**
   ```bash
   # Link to existing project
   railway link
   
   # OR create new project
   railway init
   ```

3. **Deploy the application:**
   ```bash
   railway up
   ```

   This command will:
   - Build the Docker image
   - Push to Railway
   - Deploy the service

4. **View deployment status:**
   ```bash
   railway status
   ```

5. **View logs:**
   ```bash
   railway logs
   ```

6. **Open in browser:**
   ```bash
   railway open
   ```

## Environment Variables

If you need to set environment variables:

```bash
# Set a variable
railway variables set NODE_ENV=production

# Set multiple variables
railway variables set NODE_ENV=production EXPO_PUBLIC_ENV=production

# View all variables
railway variables
```

## Common Commands

```bash
# Login
railway login

# Link to project
railway link

# Deploy
railway up

# View logs
railway logs

# View logs (follow mode)
railway logs --follow

# Open dashboard
railway open

# Check status
railway status

# View service info
railway service

# Set environment variables
railway variables set KEY=value

# View environment variables
railway variables
```

## Troubleshooting

### Build Fails

1. **Check build logs:**
   ```bash
   railway logs
   ```

2. **Verify package.json scripts:**
   - Ensure `build:web` script exists
   - Verify it uses `npx expo export --platform web`

3. **Test build locally:**
   ```bash
   npm run build:web
   ```
   This should create a `dist/` directory.

### Authentication Issues

```bash
# Logout and login again
railway logout
railway login
```

### Project Not Linked

```bash
# Link to existing project
railway link

# Or create new project
railway init
```

### Port Issues

Railway automatically handles port mapping. The nginx server listens on port 80, and Railway maps it to the PORT environment variable.

## Verification

After deployment:

1. **Check health endpoint:**
   ```bash
   curl https://your-app.up.railway.app/health
   ```
   Should return: `healthy`

2. **Visit the app:**
   ```bash
   railway open
   ```

## Continuous Deployment

After initial deployment via CLI, you can:

1. **Enable GitHub integration** in Railway dashboard:
   - Go to your project settings
   - Connect GitHub repository
   - Railway will auto-deploy on push

2. **Or continue using CLI:**
   ```bash
   railway up
   ```

## Next Steps

1. ✅ Fix applied to build command
2. ✅ Deploy using CLI
3. ✅ Verify deployment
4. ✅ Set up environment variables (if needed)
5. ✅ Configure custom domain (optional)

## Support

- Railway Docs: https://docs.railway.app
- Railway CLI Docs: https://docs.railway.app/develop/cli
- Expo Export Docs: https://docs.expo.dev/distribution/publishing-websites/



