# Quick APK Upload Guide

## 🚀 Fastest Way to Upload APK to Railway

### Step 1: Build Your APK
```powershell
.\build-production-apk.ps1
```

### Step 2: Download APK from Expo
- Visit: https://expo.dev/accounts/arun-j/projects/MLMApp
- Go to "Builds" section
- Download the latest production APK

### Step 3: Upload to Railway

**Option A: Using the Upload Script (Easiest)**
```powershell
.\upload-apk-to-railway.ps1 -ApkPath "path\to\your-app.apk"
```

**Option B: Manual Upload (Git)**
```powershell
# Copy APK to apks directory
Copy-Item "path\to\your-app.apk" -Destination "apks\CQ-Wealth-v1.0.0.apk"

# Commit and push
git add apks/
git commit -m "Add APK v1.0.0"
git push
```

### Step 4: Access Your APK

Once deployed, your APK will be available at:
- **Download Page**: `https://your-railway-domain.com/apks/download.html`
- **Direct Link**: `https://your-railway-domain.com/apks/your-app.apk`

## 📝 APK Naming Convention

Use this format: `CQ-Wealth-v[VERSION].apk`

Examples:
- `CQ-Wealth-v1.0.0.apk`
- `CQ-Wealth-v1.0.1.apk`
- `CQ-Wealth-v1.1.0-production.apk`

## ✅ That's It!

Your users can now download the APK directly from your Railway-hosted website!

