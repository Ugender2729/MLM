@echo off
echo Starting asbackend with Railway database connection...

REM Set Railway database environment variables
REM Using your actual Railway database credentials
set DB_HOST=mysql-xv4n.railway.internal
set DB_PORT=3306
set DB_NAME=railway
set DB_USERNAME=root
set DB_PASSWORD=ICwikoCHAenyigpGfapxdIdWroIErWtX

REM Set other required environment variables
set JWT_SECRET=MySuperSecretKeyForJwtTokenGeneration123456789
set JWT_EXPIRATION=3600000
set SENDGRID_API_KEY=YOUR_SENDGRID_API_KEY
set MAIL_HOST=smtp.gmail.com
set MAIL_PORT=587
set MAIL_USERNAME=rahulmekala22@gmail.com
set MAIL_PASSWORD=xulx wktg qvvu kbfm
set SPRING_PROFILES_ACTIVE=railway
set PORT=8080

echo Environment variables set. Starting application...
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=railway

pause
