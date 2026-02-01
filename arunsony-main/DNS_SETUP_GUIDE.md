# DNS Setup Guide for cqwealth.com

This guide explains how to configure DNS for your custom domain `cqwealth.com` on Railway to fix the SSL certificate error.

## Current Status

- ✅ Custom domain `cqwealth.com` is configured in Railway
- ❌ DNS records are not properly configured (showing "Waiting for DNS update")
- ❌ SSL certificate cannot be issued until DNS is verified

## Steps to Fix SSL Certificate Error

### Step 1: Get DNS Instructions from Railway

1. Go to Railway Dashboard: https://railway.app
2. Navigate to your project: `miraculous-vision`
3. Select the `arunsony` service
4. Go to **Settings** tab
5. Under **Networking** → **Public Networking**
6. Find `cqwealth.com` domain
7. Click **"Show instructions"** next to the domain

### Step 2: Configure DNS Records

Railway will provide you with DNS records to add. Typically, you need to add:

#### Option A: CNAME Record (Recommended)
```
Type: CNAME
Name: @ (or leave blank for root domain)
Value: [Railway-provided value, usually something like: cqwealth.up.railway.app]
TTL: 3600 (or default)
```

#### Option B: A Record (If CNAME not supported for root domain)
```
Type: A
Name: @ (or leave blank for root domain)
Value: [Railway-provided IP address]
TTL: 3600 (or default)
```

### Step 3: Where to Add DNS Records

1. **Log in to your domain registrar** (e.g., GoDaddy, Namecheap, Google Domains, etc.)
2. **Navigate to DNS Management**:
   - GoDaddy: Domain → DNS → Manage Zones
   - Namecheap: Domain List → Manage → Advanced DNS
   - Google Domains: DNS → Custom records
   - Cloudflare: DNS → Records

3. **Add the DNS record** provided by Railway
4. **Save the changes**

### Step 4: Wait for DNS Propagation

- DNS changes can take **5 minutes to 48 hours** to propagate
- Usually takes **15-30 minutes** in most cases
- You can check propagation status using:
  - https://dnschecker.org
  - https://www.whatsmydns.net

### Step 5: Verify DNS in Railway

1. Go back to Railway dashboard
2. Check the domain status - it should change from "Waiting for DNS update" to "Active"
3. Railway will automatically issue an SSL certificate once DNS is verified

### Step 6: Test Your Domain

Once DNS is verified and SSL certificate is issued:

1. Visit: https://cqwealth.com
2. You should see your app without SSL errors
3. The padlock icon should appear in the browser

## Troubleshooting

### DNS Still Not Working After 24 Hours

1. **Verify DNS records are correct**:
   ```bash
   # Check CNAME record
   nslookup -type=CNAME cqwealth.com
   
   # Check A record
   nslookup -type=A cqwealth.com
   ```

2. **Clear DNS cache**:
   ```powershell
   # Windows
   ipconfig /flushdns
   ```

3. **Check if records are correct in your DNS provider**

### SSL Certificate Still Not Issued

1. **Wait a few minutes** after DNS verification (Railway needs time to issue cert)
2. **Check Railway logs** for any certificate errors
3. **Try accessing the Railway default domain** first:
   - `https://cqwealth.up.railway.app`
   - If this works, the issue is only with the custom domain

### Domain Shows "Active" but SSL Error Persists

1. **Clear browser cache and cookies**
2. **Try in incognito/private mode**
3. **Check if certificate is actually issued**:
   - Click the padlock icon in browser
   - View certificate details
   - Verify it's issued by Railway/Let's Encrypt

## Alternative: Use Railway Default Domain

If you're having issues with the custom domain, you can use Railway's default domain temporarily:

- URL: `https://cqwealth.up.railway.app`
- This domain has SSL certificate automatically configured
- No DNS configuration needed

## Quick Checklist

- [ ] Got DNS instructions from Railway dashboard
- [ ] Added DNS records in domain registrar
- [ ] Waited for DNS propagation (15-30 minutes)
- [ ] Verified DNS in Railway dashboard
- [ ] SSL certificate issued automatically
- [ ] Tested https://cqwealth.com in browser
- [ ] No SSL errors showing

## Support

- Railway DNS Docs: https://docs.railway.app/networking/domains
- Railway Support: https://railway.app/help



