# CQ Wealth App Icon Setup Guide

## Overview
This guide will help you update your CQ Wealth app with the provided logo and build a production APK.

## App Icon Requirements

### Required Icon Files
Your app needs these icon files in the `assets` folder:

1. **icon.png** - Main app icon (1024x1024px recommended)
2. **adaptive-icon.png** - Android adaptive icon (1024x1024px)
3. **splash-icon.png** - Splash screen icon (1024x1024px)
4. **favicon.png** - Web favicon (32x32px or 64x64px)

## Step-by-Step Icon Setup

### 1. Prepare Your CQ Wealth Logo
- Save your CQ Wealth logo as a high-resolution PNG file
- Recommended size: 1024x1024 pixels
- Name it `cqwealth-logo.png`
- Place it in the `assets` folder

### 2. Update Icon Files
Run these commands in PowerShell from the `arunsony` directory:

```powershell
# Copy your logo to replace all icon files
Copy-Item "assets/cqwealth-logo.png" "assets/icon.png" -Force
Copy-Item "assets/cqwealth-logo.png" "assets/adaptive-icon.png" -Force
Copy-Item "assets/cqwealth-logo.png" "assets/splash-icon.png" -Force
Copy-Item "assets/cqwealth-logo.png" "assets/favicon.png" -Force
```

### 3. Verify Icon Files
Check that all icon files are updated:
```powershell
Get-ChildItem assets/*.png | Select-Object Name, Length
```

## Building Production APK

### Prerequisites
1. **EAS CLI**: Install with `npm install -g @expo/eas-cli`
2. **EAS Account**: Sign up at https://expo.dev/signup
3. **Login**: Run `npx eas login`

### Build Commands

#### Option 1: Using the Build Script
```powershell
.\build-production-apk.ps1
```

#### Option 2: Manual Build
```powershell
# Install dependencies
npm install

# Build production APK
npx eas build --platform android --profile production
```

### Build Profiles Available
- **development**: Debug build with development client
- **preview**: Release build for testing
- **production**: Final production build

## App Configuration

### Current App Settings
- **App Name**: CQ Wealth
- **Package Name**: com.arunj.cqwealth
- **Version**: 1.0.0
- **Project ID**: bec0a6b5-e134-4e37-9ffe-5941b0b6903b

### Key Features Included
- Razorpay payment integration
- MLM commission system
- User authentication
- Referral system
- Withdrawal management
- Product catalog

## Download Your APK

After the build completes:

1. Visit your Expo dashboard: https://expo.dev/accounts/arun-j/projects/MLMApp
2. Go to the "Builds" section
3. Download the latest production build
3. Install on your Android device

## Troubleshooting

### Common Issues
1. **EAS CLI not found**: Run `npm install -g @expo/eas-cli`
2. **Not logged in**: Run `npx eas login`
3. **Build fails**: Check the build logs in the Expo dashboard
4. **Icon not updating**: Clear app cache and rebuild

### Build Optimization
- The build process may take 5-15 minutes
- Ensure stable internet connection
- Check Expo dashboard for build progress

## Support
- Expo Documentation: https://docs.expo.dev/
- EAS Build Guide: https://docs.expo.dev/build/introduction/
- Project Repository: Your current workspace
