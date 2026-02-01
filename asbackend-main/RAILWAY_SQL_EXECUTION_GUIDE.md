# 🔍 How to Execute SQL on Railway MySQL - Alternative Methods

## 🎯 You're Currently On: "Data" Tab

I see you're on the Database → Data tab. Here are **alternative ways** to apply the indexes:

---

## 🚀 **METHOD 1: Using Railway CLI (EASIEST)**

### **Step 1: Install Railway CLI (if not installed)**

```powershell
npm install -g @railway/cli
```

### **Step 2: Login to Railway**

```powershell
railway login
```

This will open your browser to authenticate.

### **Step 3: Link to Your Project**

```powershell
cd C:\Users\samiu\Desktop\arun\cqwealthh\asbackend
railway link
```

Select:
- Project: **miraculous-vision**
- Environment: **production**

### **Step 4: Connect to Database and Run SQL**

```powershell
# Execute the SQL file directly
railway run mysql -u root -p railway < src/main/resources/db/migration/V1__add_performance_indexes.sql
```

When prompted for password, enter your database password from Railway.

**OR use interactive mode:**

```powershell
# Open MySQL shell
railway run mysql -u root -p railway

# Then paste the SQL and press Enter
```

---

## 🚀 **METHOD 2: Using MySQL Workbench / DBeaver**

### **Step 1: Get Database Credentials**

In Railway Dashboard:
1. Click on your **MySQL service**
2. Look for **"Variables"** tab (or "Connect" section)
3. Copy these values:
   - MYSQL_URL or DATABASE_URL
   - Or individual: HOST, PORT, USER, PASSWORD, DATABASE

Example:
```
Host: containers-us-west-xxx.railway.app
Port: 3306
User: root
Password: [your password]
Database: railway
```

### **Step 2: Connect with MySQL Client**

**Option A: MySQL Workbench**
1. Download: https://dev.mysql.com/downloads/workbench/
2. New Connection
3. Enter Railway credentials
4. Test Connection
5. Connect

**Option B: DBeaver (Free)**
1. Download: https://dbeaver.io/download/
2. New Database Connection → MySQL
3. Enter Railway credentials
4. Test Connection
5. Connect

### **Step 3: Execute SQL**

1. Open SQL editor
2. Copy content from: `asbackend/COPY_THIS_SQL.sql`
3. Paste in editor
4. Click "Execute" or press F5
5. Wait 2-5 minutes ✅

---

## 🚀 **METHOD 3: Using Railway Connect Command**

### **Simplest Method:**

```powershell
# Navigate to backend
cd asbackend

# Connect to Railway MySQL (opens interactive shell)
railway connect

# When MySQL prompt appears, paste the SQL
# Or read from file:
source src/main/resources/db/migration/V1__add_performance_indexes.sql
```

---

## 🚀 **METHOD 4: Using PowerShell Script (I'll Create It)**

Let me create an automated script for you:

```powershell
# I'll create: apply-indexes-via-cli.ps1
# You just run it and it does everything!
```

---

## 🎯 **RECOMMENDED: Use Railway CLI**

**Why?**
- ✅ Fastest method
- ✅ Direct from terminal
- ✅ No additional software needed
- ✅ Secure connection

**Steps:**

```powershell
# 1. Install Railway CLI (one time)
npm install -g @railway/cli

# 2. Login (one time)
railway login

# 3. Link project (one time)
cd asbackend
railway link

# 4. Apply indexes (the actual step)
railway run bash
# Then in the bash shell:
mysql -u root -p$MYSQLPASSWORD $MYSQLDATABASE < src/main/resources/db/migration/V1__add_performance_indexes.sql
```

---

## 🔧 **I'LL CREATE AN AUTOMATED SCRIPT FOR YOU**

Let me create a script that does this automatically...

---

## ❓ **Can't Find Query Tab?**

Railway might have changed their UI. Here's what to look for:

**In your MySQL service, check for:**
- "Query" tab (might be hidden)
- "Console" option
- "Connect" button
- "Shell" or "Terminal" option

**Or:**
- Some Railway plans don't have Query tab
- Use Railway CLI instead (Method 1 above)

---

## 🎯 **QUICK DECISION**

**Choose your method:**

1. **Have Railway CLI?** → Use Method 1 (Railway CLI)
2. **Want GUI tool?** → Use Method 2 (MySQL Workbench)
3. **Want automated script?** → I'll create it below
4. **Want simplest?** → Let me create a PowerShell script

**Which method do you prefer?** Tell me and I'll create the exact commands! 💪

