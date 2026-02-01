# Upload APK to Railway Volume - Quick Guide

## ✅ Volume Connected!

Your `arunsony-volume` is now connected to your `arunsony` service at `/usr/share/nginx/html/apks`.

## 📤 Next Steps: Upload Your APK

### Option 1: Via Railway Dashboard (Easiest)

1. **Go to your volume:**
   - Click on `arunsony-volume` in the left sidebar
   - Go to the **"Settings"** tab (not Metrics)

2. **Upload APK:**
   - Look for a file browser or upload button
   - Click to upload your APK file
   - Select: `apks/CQ-Wealth-v1.0.0-production.apk`

3. **Verify:**
   - The file should appear in the volume
   - Check the "Metrics" tab to see volume usage increase

### Option 2: Via Railway CLI (Recommended)

```powershell
# Make sure you're in the arunsony directory
cd "C:\Users\DELL\Desktop\CQ Wealth\arunsony"

# Check if Railway CLI is installed
railway --version

# Login (if not already)
railway login

# Link to your project (if not already linked)
railway link

# Upload APK to volume
railway run --service arunsony -- cp apks/CQ-Wealth-v1.0.0-production.apk /usr/share/nginx/html/apks/
```

### Option 3: Via Git (Current Method Still Works)

You can still use Git to deploy APKs, but now they'll persist in the volume:

```powershell
# Copy APK to apks directory (if not already there)
Copy-Item "path\to\your-apk.apk" -Destination "apks\CQ-Wealth-v1.0.0-production.apk"

# Commit and push
git add apks/
git commit -m "Add APK v1.0.0"
git push
```

**Note:** With the volume mounted, files in the `apks/` directory will be copied to the volume during deployment.

## 🧪 Test the Setup

After uploading, test that the APK is accessible:

1. **Get your Railway domain:**
   - Go to `arunsony` service → Settings → Domains
   - Copy your domain (e.g., `cqwealth.up.railway.app`)

2. **Test download:**
   - Visit: `https://your-domain.com/apks/CQ-Wealth-v1.0.0-production.apk`
   - The APK should download

3. **Test download page:**
   - Visit: `https://your-domain.com/apks/download.html`
   - You should see the download button

## 🔄 Future APK Updates

Now that the volume is set up, updating APKs is super easy:

1. **Build new APK** (using your build scripts)
2. **Upload to volume** (via dashboard or CLI)
3. **No Docker rebuild needed!** 🎉

## ⚠️ Important Notes

- **Volume path:** `/usr/share/nginx/html/apks`
- **APK location:** Files in the volume are served directly by nginx
- **Persistence:** Files in the volume persist across deployments
- **Size limit:** Check your Railway plan for volume size limits

## 🐛 Troubleshooting

### APK not accessible?

1. **Check volume mount:**
   - Go to `arunsony` service → Settings → Volumes
   - Verify volume is mounted at `/usr/share/nginx/html/apks`

2. **Check file exists:**
   - Go to `arunsony-volume` → Settings
   - Verify APK file is in the volume

3. **Check nginx config:**
   - Verify `/apks/` location is configured in `nginx.conf.template`

4. **Restart service:**
   - Sometimes a restart helps: `arunsony` service → Settings → Restart

## ✅ Success Checklist

- [ ] Volume connected to `arunsony` service
- [ ] APK file uploaded to volume
- [ ] APK accessible via direct URL
- [ ] Download page shows APK
- [ ] Test download on mobile device

---

**You're almost there!** Just upload the APK and you're done! 🚀

