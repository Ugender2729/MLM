# Manual APK Upload to Railway Volume

## 🚀 Quick Upload Steps

Since the automatic copy might take time, you can upload the APK manually:

### Step 1: Get Your APK File

Your APK is located at:
```
apks/CQ-Wealth-v1.0.0-production.apk
```

### Step 2: Upload via Railway Dashboard

1. **Go to Railway Dashboard**
   - Visit: https://railway.app
   - Navigate to `miraculous-vision` project

2. **Open Volume**
   - Click on `arunsony-volume` in the left sidebar
   - Go to **"Settings"** tab

3. **Upload APK**
   - Look for a file browser or upload button
   - Click to upload
   - Select: `CQ-Wealth-v1.0.0-production.apk` from your local `apks/` folder
   - Wait for upload to complete

4. **Verify**
   - Check "Metrics" tab - should show ~71MB usage
   - Or test the download URL

### Step 3: Test Download

After upload, test:
```
https://cqwealth.up.railway.app/apks/CQ-Wealth-v1.0.0-production.apk
```

## ✅ Alternative: Use Railway CLI

If Railway dashboard doesn't have file upload, you can use CLI:

```powershell
# Make sure you're in the arunsony directory
cd "C:\Users\DELL\Desktop\CQ Wealth\arunsony"

# Run a command in the container to copy the file
railway run --service arunsony -- sh -c "cp /app/apks/CQ-Wealth-v1.0.0-production.apk /usr/share/nginx/html/apks/ || echo 'File not found in build, need to upload manually'"
```

## 🎯 Recommended: Wait for Auto-Copy

The improved entrypoint script will automatically copy APK files on the next deployment. Just wait a few minutes for the build to complete, then check the logs for "APK files copied successfully" message.

---

**Your APK will be available at:**
`https://cqwealth.up.railway.app/apks/CQ-Wealth-v1.0.0-production.apk`

