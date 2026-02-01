# Railway Volume Setup for APK Storage

## 🎯 Why Add a Volume?

Currently, APK files are included in your Docker image, which means:
- ❌ Every APK update requires a full Docker rebuild
- ❌ Larger Docker images (slower deployments)
- ❌ APK files are lost if the service restarts

**With a Volume:**
- ✅ Upload APKs instantly without rebuilding
- ✅ Persistent storage across deployments
- ✅ Smaller Docker images
- ✅ Easy APK management via Railway dashboard

## 📋 Recommended Additional Services

Based on your current setup, here are services that could be useful:

### 1. **Volume for APK Storage** ⭐ (Highly Recommended)
- **Purpose**: Store APK files persistently
- **Benefit**: Upload APKs without rebuilding Docker image
- **Cost**: Minimal (pay for storage used)

### 2. **Redis** (Optional - for caching)
- **Purpose**: Cache API responses, session data
- **Benefit**: Faster response times
- **When needed**: If you have high traffic or need session management

### 3. **Monitoring Service** (Optional)
- **Purpose**: Better observability
- **Benefit**: Track APK downloads, errors, performance
- **Note**: You already have basic observability

## 🚀 Setting Up APK Storage Volume

### Step 1: Create Volume in Railway

1. **Go to Railway Dashboard**
   - Navigate to your `miraculous-vision` project
   - Click **"+ Create"** button (top right)

2. **Select "Volume"**
   - Choose "Volume" from the dropdown
   - Name it: `apk-storage` or `arunsony-apks`

3. **Mount to Service**
   - After creating, click on the volume
   - Click "Connect" or "Mount"
   - Select your `arunsony` service
   - Set mount path: `/app/apks` or `/usr/share/nginx/html/apks`

### Step 2: Update Dockerfile

Update your Dockerfile to use the volume:

```dockerfile
# Multi-stage build for Expo Web App on Railway
FROM node:18-alpine AS base

# Install dependencies only when needed
FROM base AS deps
WORKDIR /app

# Copy package files
COPY package.json package-lock.json* ./
RUN npm ci

# Build the application
FROM base AS builder
WORKDIR /app

# Copy dependencies from deps stage
COPY --from=deps /app/node_modules ./node_modules
COPY . .

# Build the web version
RUN npm run build:web

# Production image
FROM nginx:alpine AS runner

# Install gettext for envsubst
RUN apk add --no-cache gettext

# Copy built files from builder
COPY --from=builder /app/dist /usr/share/nginx/html

# Create apks directory (will be mounted from volume)
RUN mkdir -p /usr/share/nginx/html/apks

# Copy nginx configuration template
COPY nginx.conf.template /etc/nginx/templates/default.conf.template

# Copy custom entrypoint script
COPY docker-entrypoint.sh /docker-entrypoint.sh
RUN chmod +x /docker-entrypoint.sh

# Set PORT environment variable
ENV PORT=8080

# Expose port
EXPOSE 8080

# Use custom entrypoint
ENTRYPOINT ["/docker-entrypoint.sh"]
```

### Step 3: Update Railway Service Configuration

1. **Go to your `arunsony` service**
2. **Navigate to "Settings"**
3. **Find "Volumes" section**
4. **Add volume mount:**
   - **Volume**: `apk-storage` (or your volume name)
   - **Mount Path**: `/usr/share/nginx/html/apks`

### Step 4: Upload APK Files

#### Option A: Via Railway Dashboard
1. Go to your service
2. Click on the volume
3. Use the file browser to upload APK files

#### Option B: Via Railway CLI
```powershell
# Install Railway CLI
npm install -g @railway/cli

# Login
railway login

# Link to project
railway link

# Upload APK
railway run --service arunsony -- cp /local/path/to/app.apk /usr/share/nginx/html/apks/
```

#### Option C: Via Git (Current Method)
Keep using Git, but files will persist in the volume even after redeployments.

## 📊 Current vs. Volume-Based Setup

### Current Setup (APKs in Docker Image)
```
Docker Build → Includes APKs → Deploy → APKs available
```
- ✅ Simple setup
- ❌ Slow updates (rebuild required)
- ❌ Larger images

### Volume-Based Setup
```
Docker Build → Deploy → Volume mounted → Upload APKs anytime
```
- ✅ Fast updates (no rebuild)
- ✅ Persistent storage
- ✅ Smaller images
- ⚠️ Requires volume setup

## 🔧 Alternative: Keep Current Setup

If you prefer the current setup (APKs in Docker image), that's fine! It works well for:
- ✅ Small number of APK files
- ✅ Infrequent updates
- ✅ Simpler deployment process

## 📝 Quick Decision Guide

**Add Volume if:**
- You'll update APKs frequently
- You want instant APK uploads
- You want to reduce Docker image size
- You want persistent storage

**Keep Current Setup if:**
- APK updates are rare
- You prefer simpler deployments
- Current setup works fine for you

## 🎯 Recommendation

For your use case, **adding a volume is recommended** because:
1. You'll likely release new APK versions regularly
2. Faster deployment times
3. Better user experience (instant APK availability)
4. More professional setup

## 📚 Next Steps

1. **Decide**: Volume or current setup?
2. **If Volume**: Follow Step 1-4 above
3. **Test**: Upload an APK and verify it's accessible
4. **Update docs**: Note the change in your deployment process

---

**Need help?** Railway's volume documentation: https://docs.railway.app/storage/volumes

