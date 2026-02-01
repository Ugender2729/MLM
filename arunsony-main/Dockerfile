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
# expo export outputs to dist/ directory by default
RUN npm run build:web

# Production image
FROM nginx:alpine AS runner

# Install gettext for envsubst
RUN apk add --no-cache gettext

# Copy built files from builder (expo export outputs to dist/)
COPY --from=builder /app/dist /usr/share/nginx/html

# Create apks directory and copy APK files to a temporary location
# These will be copied to the volume on startup if volume is mounted
RUN mkdir -p /app/apks /usr/share/nginx/html/apks
COPY apks/ /app/apks/

# Copy nginx configuration template
COPY nginx.conf.template /etc/nginx/templates/default.conf.template

# Copy custom entrypoint script
COPY docker-entrypoint.sh /docker-entrypoint.sh
RUN chmod +x /docker-entrypoint.sh

# Set PORT environment variable (Railway provides this, default to 8080)
ENV PORT=8080

# Expose port (Railway will use PORT env var, but EXPOSE needs a number)
EXPOSE 8080

# Use custom entrypoint to ensure PORT substitution works
ENTRYPOINT ["/docker-entrypoint.sh"]

