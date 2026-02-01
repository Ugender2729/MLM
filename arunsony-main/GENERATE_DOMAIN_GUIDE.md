# How to Generate Railway Domain URL

This guide explains how to generate a public domain URL for your Railway deployment.

## Method 1: Railway Dashboard (Easiest)

1. **Go to Railway Dashboard**: https://railway.app
2. **Select your project**: `miraculous-vision`
3. **Select your service**: `arunsony`
4. **Go to Settings tab**
5. **Scroll to "Public Networking" section**
6. **In "Generate Service Domain"**:
   - Make sure port is set to `8080` (or the port your app listens on)
   - Click the purple **"Generate Domain"** button
7. **Railway will create a domain** like:
   - `cqwealth.up.railway.app`
8. **Your app will be accessible at**:
   - `https://cqwealth.up.railway.app`

## Method 2: Railway CLI

### Generate Default Domain

```bash
# Navigate to project directory
cd arunsony

# Generate domain (Railway will auto-detect port or use default)
railway domain

# Or specify port explicitly
railway domain --port 8080
```

### Link Custom Domain

```bash
# Link a custom domain
railway domain cqwealth.com --port 8080
```

## Current Configuration

Based on your setup:
- **Service**: `arunsony`
- **Port**: `8080` (as configured in Dockerfile)
- **Default Domain**: Will be generated as `cqwealth.up.railway.app`

## Verify Domain is Working

After generating the domain:

1. **Check domain status**:
   ```bash
   railway domain
   ```

2. **Test the domain**:
   ```bash
   curl https://cqwealth.up.railway.app/health
   ```
   Should return: `healthy`

3. **Visit in browser**:
   - Open: `https://cqwealth.up.railway.app`
   - Should see your app

## Troubleshooting

### Domain Not Generated

- Make sure you're in the correct project and service
- Verify the service is deployed and running
- Check that port 8080 is exposed in your Dockerfile

### Domain Not Accessible

- Wait a few minutes for DNS propagation
- Check Railway logs: `railway logs`
- Verify service is running: `railway status`

### Port Mismatch

If your app listens on a different port:
- Update `PORT` in Dockerfile
- Update port in Railway dashboard
- Redeploy: `railway up`

## Quick Commands

```bash
# Generate domain
railway domain

# View all domains
railway domain

# Link custom domain
railway domain yourdomain.com --port 8080

# View service URL
railway open
```

## Next Steps

1. ✅ Generate default domain via dashboard or CLI
2. ✅ Test the domain URL
3. ✅ (Optional) Link custom domain `cqwealth.com`
4. ✅ Configure DNS for custom domain (see DNS_SETUP_GUIDE.md)



