#!/bin/sh
set -e

# Railway provides PORT environment variable - use it or default to 8080
export PORT=${PORT:-8080}

echo "=========================================="
echo "Starting nginx with PORT=$PORT"
echo "=========================================="

# Substitute PORT in nginx config template
echo "Generating nginx config from template..."
envsubst '${PORT}' < /etc/nginx/templates/default.conf.template > /etc/nginx/conf.d/default.conf

# Verify the config was generated correctly
echo "Generated nginx config:"
grep "listen" /etc/nginx/conf.d/default.conf || {
    echo "ERROR: Failed to generate nginx config with PORT variable"
    exit 1
}

# Copy APK files and download.html from build to volume (if volume is mounted)
# This ensures APKs and HTML files in Git are available in the volume
if [ -d "/usr/share/nginx/html/apks" ] && [ -d "/app/apks" ]; then
    echo "Checking for files to copy to volume..."
    
    # Copy download.html if it exists and is missing in volume
    if [ -f "/app/apks/download.html" ] && [ ! -f "/usr/share/nginx/html/apks/download.html" ]; then
        echo "Copying download.html to volume..."
        cp -v /app/apks/download.html /usr/share/nginx/html/apks/ 2>/dev/null || true
        echo "download.html copied successfully"
    fi
    
    # Count APK files in source and destination
    APK_COUNT_SOURCE=$(find /app/apks -name "*.apk" 2>/dev/null | wc -l)
    APK_COUNT_DEST=$(find /usr/share/nginx/html/apks -name "*.apk" 2>/dev/null | wc -l)
    
    if [ "$APK_COUNT_SOURCE" -gt 0 ] && [ "$APK_COUNT_SOURCE" -gt "$APK_COUNT_DEST" ]; then
        echo "Copying APK files from build to volume..."
        cp -v /app/apks/*.apk /usr/share/nginx/html/apks/ 2>/dev/null || true
        echo "APK files copied successfully"
    elif [ "$APK_COUNT_SOURCE" -gt 0 ]; then
        echo "APK files already exist in volume, skipping copy"
    else
        echo "No APK files found in build directory"
    fi
fi

# Test nginx configuration
echo "Testing nginx configuration..."
nginx -t || {
    echo "ERROR: Nginx configuration test failed"
    exit 1
}

echo "Nginx configuration is valid"
echo "Starting nginx on port $PORT..."

# Start nginx in foreground
exec nginx -g 'daemon off;'

