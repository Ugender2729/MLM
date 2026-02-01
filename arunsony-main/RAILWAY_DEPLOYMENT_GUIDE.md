# Railway Deployment Guide for arunsony

This guide explains how to deploy the `arunsony` Expo web app to Railway using GitHub integration, similar to the `admin-mlm-as` deployment.

## Prerequisites

1. **GitHub Account** - Your code should be in a GitHub repository
2. **Railway Account** - Sign up at [railway.app](https://railway.app)
3. **Node.js** - Version 18+ (for local testing)

## Required Files (Already Present)

Your project already has all the necessary files for Railway deployment:

✅ **railway.json** - Railway configuration
✅ **Dockerfile** - Multi-stage Docker build for Expo web
✅ **nginx.conf** - Nginx server configuration
✅ **.dockerignore** - Optimizes Docker builds (just created)
✅ **package.json** - Contains build scripts

## Deployment Steps

### Step 1: Push Code to GitHub

1. Ensure all your code is committed and pushed to GitHub:
   ```bash
   git add .
   git commit -m "Prepare for Railway deployment"
   git push origin main
   ```

### Step 2: Create Railway Project

1. Go to [railway.app](https://railway.app) and sign in
2. Click **"New Project"**
3. Select **"Deploy from GitHub repo"**
4. Choose your repository containing the `arunsony` folder
5. Railway will detect the project automatically

### Step 3: Configure Railway Service

1. **Select Root Directory**: 
   - In Railway dashboard, go to your service settings
   - Set **Root Directory** to `arunsony` (if your repo has multiple folders)
   - Or leave blank if `arunsony` is the root of your repo

2. **Build Configuration**:
   - Railway will automatically detect `railway.json` and use Dockerfile
   - No additional configuration needed

3. **Environment Variables** (if needed):
   - Go to **Variables** tab in Railway
   - Add any environment variables your app needs:
     - `NODE_ENV=production`
     - `EXPO_PUBLIC_ENV=production` (if you use Expo environment variables)
     - Any API keys or backend URLs (if configurable)

### Step 4: Deploy

1. Railway will automatically:
   - Build the Docker image
   - Run `npm ci` to install dependencies
   - Execute `npm run build:web` to build the Expo web app
   - Serve the app using nginx

2. **Monitor the Build**:
   - Watch the build logs in Railway dashboard
   - Check for any errors during build

### Step 5: Get Your Deployment URL

1. Once deployed, Railway will provide a URL like:
   - `https://your-project-name.up.railway.app`
2. You can also set a custom domain in Railway settings

## Configuration Files Explained

### railway.json
```json
{
  "build": {
    "builder": "DOCKERFILE",
    "dockerfilePath": "Dockerfile"
  },
  "deploy": {
    "startCommand": "nginx -g 'daemon off;'",
    "restartPolicyType": "ON_FAILURE",
    "restartPolicyMaxRetries": 10
  }
}
```
- Uses Dockerfile for building
- Starts nginx server
- Auto-restarts on failure

### Dockerfile
- **Stage 1 (deps)**: Installs npm dependencies
- **Stage 2 (builder)**: Builds Expo web app (`npm run build:web`)
- **Stage 3 (runner)**: Serves with nginx

### nginx.conf
- Serves static files from `/usr/share/nginx/html`
- Handles client-side routing (SPA support)
- Includes gzip compression and security headers
- Health check endpoint at `/health`

## Differences from admin-mlm-as

| Feature | admin-mlm-as | arunsony |
|---------|-------------|----------|
| Builder | NIXPACKS | Dockerfile |
| Build Tool | Vite | Expo |
| Server | Node.js (serve) | Nginx |
| Config File | railway.toml + railway.json | railway.json |

## Troubleshooting

### Build Fails
- Check build logs in Railway dashboard
- Verify `package.json` has `build:web` script
- Ensure Node.js version is compatible (18+)

### App Not Loading
- Check Railway service logs
- Verify nginx is running
- Check if port 80 is exposed correctly

### Environment Variables Not Working
- Ensure variables are set in Railway dashboard
- For Expo, use `EXPO_PUBLIC_` prefix for client-side variables
- Restart service after adding variables

### Client-Side Routing Issues
- Verify `nginx.conf` has `try_files $uri $uri/ /index.html;`
- Check that built files are in `web-build` directory

## Health Check

Your app includes a health check endpoint:
- URL: `https://your-app.up.railway.app/health`
- Should return: `healthy`

## Continuous Deployment

Railway automatically deploys when you push to GitHub:
- Push to `main` branch → Auto-deploy
- You can configure branch settings in Railway dashboard

## Manual Deployment

If you need to trigger a manual deployment:
1. Go to Railway dashboard
2. Click **"Deploy"** → **"Redeploy"**

## Next Steps

1. ✅ Push code to GitHub
2. ✅ Create Railway project
3. ✅ Configure service
4. ✅ Deploy
5. ✅ Test your deployed app
6. ✅ Set up custom domain (optional)

## Support

- Railway Docs: https://docs.railway.app
- Expo Web: https://docs.expo.dev/workflow/web/
- Railway Discord: https://discord.gg/railway



