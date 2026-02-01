# Port Configuration Fix for Railway Deployment

## Issue
The application was showing "Application failed to respond" error because nginx was not listening on the port that Railway expects.

## Root Cause
- Railway dynamically assigns a PORT environment variable
- Nginx was hardcoded to listen on port 80
- The PORT environment variable substitution was not working correctly

## Solution Applied

### 1. Created nginx.conf.template
- Template file with `${PORT}` placeholder
- Will be substituted at runtime with Railway's PORT value

### 2. Created docker-entrypoint.sh
- Script that reads Railway's PORT environment variable
- Substitutes PORT in nginx config template using `envsubst`
- Validates nginx config before starting
- Starts nginx on the correct port

### 3. Updated Dockerfile
- Installs `gettext` package (provides `envsubst` command)
- Copies nginx template and entrypoint script
- Uses custom entrypoint to handle PORT substitution

## How It Works

1. Railway provides `PORT` environment variable (e.g., `8080`)
2. Entrypoint script reads `PORT=${PORT:-8080}`
3. `envsubst` substitutes `${PORT}` in template with actual port
4. Nginx config is generated with correct port
5. Nginx starts listening on that port
6. Railway routes traffic to that port

## Files Changed

- `nginx.conf.template` - Template with PORT placeholder
- `docker-entrypoint.sh` - Script to handle PORT substitution
- `Dockerfile` - Updated to use template and entrypoint
- `railway.json` - Removed hardcoded startCommand (now uses entrypoint)

## Testing

After deployment, check logs:
```bash
railway logs
```

You should see:
```
Starting nginx with PORT=8080
Generated nginx config:
listen 8080;
Starting nginx on port 8080...
```

## Verification

1. Check that nginx is listening on correct port:
   - Look for "Starting nginx on port XXXX" in logs
   - Verify "listen XXXX" in generated config

2. Test the application:
   ```bash
   curl https://cqwealth.up.railway.app/health
   ```

3. Should return: `healthy`

## Next Steps

1. Deploy the updated code
2. Verify logs show correct PORT
3. Test the application URL
4. If still not working, check Railway dashboard for PORT value

## Troubleshooting

### Port Still Not Working
- Check Railway variables: `railway variables | grep PORT`
- Verify entrypoint script is executable: `chmod +x docker-entrypoint.sh`
- Check nginx config in logs: Look for "listen" in startup logs

### Nginx Not Starting
- Check entrypoint script syntax
- Verify `gettext` package is installed
- Check nginx template file exists

### Application Still Not Responding
- Verify PORT matches Railway's expected port
- Check Railway dashboard → Settings → Networking
- Ensure domain is pointing to correct port



