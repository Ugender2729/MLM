# APK Download Setup for Railway

This guide explains how to make APK files available for download through your Railway-hosted web application.

## 📋 Overview

Your Railway deployment is now configured to serve APK files. Users can download APK files directly from your Railway domain.

## 🚀 Setup Complete

The following changes have been made:

1. **Created `/apks` directory** - Storage location for APK files
2. **Updated nginx configuration** - Proper MIME types and download headers for APK files
3. **Updated Dockerfile** - Copies APK files to the nginx web directory
4. **Created download page** - User-friendly download interface at `/apks/download.html`

## 📁 Directory Structure

```
arunsony/
├── apks/
│   ├── .gitkeep
│   ├── download.html
│   └── [your-apk-files].apk
├── Dockerfile (updated)
└── nginx.conf.template (updated)
```

## 📤 How to Upload APK Files

### Option 1: Using Railway CLI (Recommended)

1. **Build your APK** using your existing build scripts:
   ```powershell
   .\build-production-apk.ps1
   ```

2. **Download the APK** from Expo dashboard or your build output

3. **Upload to Railway** using Railway CLI:
   ```powershell
   # Install Railway CLI if not already installed
   npm install -g @railway/cli
   
   # Login to Railway
   railway login
   
   # Link to your project
   railway link
   
   # Upload APK file (replace with your actual APK filename)
   railway run --service your-service-name -- cp /path/to/your-app.apk /app/apks/
   ```

### Option 2: Using Git (Recommended for Version Control)

1. **Place APK in the `apks/` directory**:
   ```powershell
   # Copy your APK to the apks directory
   Copy-Item "path\to\your-app.apk" -Destination "apks\CQ-Wealth-v1.0.0.apk"
   ```

2. **Commit and push**:
   ```powershell
   git add apks/
   git commit -m "Add APK file for download"
   git push
   ```

3. **Railway will automatically rebuild** and include the APK file

### Option 3: Using Railway Dashboard

1. Go to your Railway project dashboard
2. Navigate to your service
3. Use the "Files" or "Volume" feature to upload APK files to the `/app/apks/` directory

## 🌐 Accessing APK Files

Once uploaded, APK files will be accessible at:

- **Direct download**: `https://your-railway-domain.com/apks/your-app.apk`
- **Download page**: `https://your-railway-domain.com/apks/download.html`

## 📱 Download Page Features

The download page (`/apks/download.html`) includes:

- ✅ Beautiful, modern UI
- ✅ Installation instructions
- ✅ Direct download links
- ✅ Mobile-responsive design
- ✅ Auto-detection of APK files (requires manual configuration)

## 🔧 Customizing the Download Page

To customize the download page with your actual APK files:

1. **Edit `apks/download.html`**
2. **Update the `apkFiles` array** in the JavaScript section:
   ```javascript
   const apkFiles = [
       { 
           name: 'CQ-Wealth-v1.0.0.apk', 
           version: '1.0.0', 
           size: '25 MB' 
       },
       // Add more APK files as needed
   ];
   ```

## 📝 Naming Convention

Recommended APK naming format:
```
CQ-Wealth-v[VERSION]-[BUILD].apk
```

Examples:
- `CQ-Wealth-v1.0.0-production.apk`
- `CQ-Wealth-v1.0.1-preview.apk`
- `CQ-Wealth-v1.0.0.apk`

## 🔒 Security Considerations

1. **APK files are served with download headers** - Forces download instead of opening in browser
2. **No caching** - Always serves the latest version
3. **Proper MIME types** - Ensures correct handling by browsers

## 🧪 Testing

1. **Upload a test APK** to the `apks/` directory
2. **Deploy to Railway** (if using Git) or restart service
3. **Test download**:
   - Visit `https://your-domain.com/apks/download.html`
   - Click download link
   - Verify APK downloads correctly

## 📊 Integration with Your App

You can add a download link in your web app:

```tsx
// Example: Add download button in your app
<a href="/apks/download.html" target="_blank">
  Download Android App
</a>
```

Or link directly to a specific APK:
```tsx
<a href="/apks/CQ-Wealth-v1.0.0.apk" download>
  Download APK v1.0.0
</a>
```

## 🔄 Updating APK Files

When you release a new version:

1. **Build new APK** using your build scripts
2. **Upload to `apks/` directory** (using one of the methods above)
3. **Update download page** if needed (version numbers, etc.)
4. **Deploy to Railway**

## ⚠️ Important Notes

- **File size limits**: Railway has file size limits. Very large APK files (>100MB) may need special handling
- **Storage**: APK files are included in your Docker image, which increases build size
- **Versioning**: Consider keeping only the latest 2-3 versions to save space
- **Git**: Large APK files may require Git LFS (Large File Storage)

## 🐛 Troubleshooting

### APK files not accessible

1. **Check file permissions**: Ensure APK files are readable
2. **Verify nginx config**: Check that `/apks/` location is configured
3. **Check file path**: Ensure files are in `/usr/share/nginx/html/apks/` in the container

### Download page not working

1. **Check file exists**: Verify `download.html` is in the `apks/` directory
2. **Check nginx routing**: Ensure nginx isn't redirecting to `/index.html`
3. **Check browser console**: Look for JavaScript errors

### Build fails

1. **Check Dockerfile**: Ensure `COPY apks/` command is correct
2. **Check directory exists**: Ensure `apks/` directory exists before building
3. **Check file paths**: Use relative paths in Dockerfile

## 📚 Additional Resources

- [Railway Documentation](https://docs.railway.app/)
- [Nginx Configuration Guide](https://nginx.org/en/docs/)
- [Expo EAS Build](https://docs.expo.dev/build/introduction/)

## ✅ Checklist

- [x] Created `apks/` directory
- [x] Updated nginx configuration
- [x] Updated Dockerfile
- [x] Created download page
- [ ] Build and upload first APK file
- [ ] Test download functionality
- [ ] Add download link to your web app
- [ ] Document APK versioning strategy

---

**Need help?** Check the Railway logs or contact support if you encounter issues.

