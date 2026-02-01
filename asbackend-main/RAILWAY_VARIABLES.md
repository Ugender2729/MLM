# Railway Environment Variables for MLM Backend

## 🗄️ MySQL Database Variables (Auto-provided by Railway)

When you create a MySQL database service in Railway, these variables are automatically generated and provided:

```
DATABASE_URL=mysql://username:password@host:port/database
DB_USERNAME=root
DB_PASSWORD=generated_password_here
DB_HOST=host.railway.internal
DB_PORT=3306
DB_NAME=railway
```

**Note:** Railway automatically provides these when you connect the database to your backend service. You don't need to set them manually.

---

## ⚙️ Backend Service Variables (Set these manually)

Add these variables to your `mlm-backend` service in Railway:

### JWT Configuration
```
JWT_SECRET=MySuperSecretKeyForJwtTokenGeneration123456789
JWT_EXPIRATION=3600000
```

### SendGrid Email Configuration
```
SENDGRID_API_KEY=YOUR_SENDGRID_API_KEY
```

### Email Configuration
```
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=rahulmekala22@gmail.com
MAIL_PASSWORD=xulx wktg qvvu kbfm
```

### Application Configuration
```
SPRING_PROFILES_ACTIVE=railway
PORT=8080
```

---

## 📋 Complete Variable List for Backend Service

Copy and paste these into your Railway backend service variables:

```
JWT_SECRET=MySuperSecretKeyForJwtTokenGeneration123456789
JWT_EXPIRATION=3600000
SENDGRID_API_KEY=YOUR_SENDGRID_API_KEY
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=rahulmekala22@gmail.com
MAIL_PASSWORD=xulx wktg qvvu kbfm
SPRING_PROFILES_ACTIVE=railway
PORT=8080
```

---

## 🔗 How to Set Variables in Railway Dashboard

1. **Go to your backend service** (`mlm-backend`)
2. **Click on "Variables" tab**
3. **Add each variable** by clicking "New Variable"
4. **Enter the key and value** for each variable above
5. **Click "Add"** for each variable

---

## 🔗 How to Connect Database Variables

1. **In your backend service** (`mlm-backend`)
2. **Go to "Variables" tab**
3. **Click "Connect Database"**
4. **Select your MySQL database service** (`mlm-database`)
5. **Railway will automatically add the database variables**

---

## ✅ Verification

After setting all variables, you should have:

**Backend Service Variables (8 total):**
- JWT_SECRET
- JWT_EXPIRATION
- SENDGRID_API_KEY
- MAIL_HOST
- MAIL_PORT
- MAIL_USERNAME
- MAIL_PASSWORD
- SPRING_PROFILES_ACTIVE
- PORT

**Database Variables (6 total - auto-added):**
- DATABASE_URL
- DB_USERNAME
- DB_PASSWORD
- DB_HOST
- DB_PORT
- DB_NAME

**Total: 15 environment variables** for your MLM backend to work properly.
