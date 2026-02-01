# 🚀 MLM Backend API Documentation

## 📋 Complete Swagger/OpenAPI Documentation

This document provides comprehensive documentation for all API endpoints in the MLM (Multi-Level Marketing) Backend System.

---

## 🌐 **Access Points**

### **Production Server**
- **Base URL**: `https://asmlmbackend-production.up.railway.app`
- **Swagger UI**: `https://asmlmbackend-production.up.railway.app/swagger-ui.html`
- **API Docs**: `https://asmlmbackend-production.up.railway.app/v3/api-docs`

### **Local Development**
- **Base URL**: `http://localhost:8080`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **API Docs**: `http://localhost:8080/v3/api-docs`

---

## 🔐 **Authentication**

### **JWT Token Structure**
```json
{
  "sub": "user@example.com",
  "userId": 1,
  "role": "USER",
  "iat": 1640995200,
  "exp": 1641081600
}
```

### **Required Headers**
```
Authorization: Bearer <jwt_token>
Content-Type: application/json
```

### **User Roles**
- **USER**: Regular user access
- **ADMIN**: Full administrative access

---

## 📊 **API Endpoints Summary**

### **Total Endpoints: 50+**

| Category | Endpoints | Description |
|----------|-----------|-------------|
| 🔐 **Authentication** | 15 | User registration, login, OTP verification |
| 👥 **User Management** | 10 | User CRUD operations, profiles |
| 🛍️ **Products** | 5 | Product management |
| 📦 **Orders** | 3 | Order creation and tracking |
| 💳 **Payments** | 4 | Payment processing |
| 💰 **Withdrawals** | 4 | Withdrawal requests |
| 💎 **Commissions** | 5 | Commission management |
| 🏆 **Tier Management** | 4 | Tier structure management |
| ⚙️ **Settings** | 5 | System configuration |
| 📊 **Activity Logs** | 3 | System activity tracking |
| 🧪 **Testing** | 2 | Health checks and testing |

---

## 🚀 **Quick Start Guide**

### **1. User Registration Flow**
```bash
# Step 1: Register user
POST /api/users/register
{
  "name": "John Doe",
  "email": "john@example.com",
  "phoneNumber": "+1234567890",
  "password": "password123",
  "referredByCode": "REF123"
}

# Step 2: Verify OTP
POST /api/users/verify-otp
{
  "email": "john@example.com",
  "otp": "123456"
}

# Step 3: Login
POST /api/users/login
{
  "email": "john@example.com",
  "password": "password123"
}
```

### **2. Admin Operations**
```bash
# Get all users
GET /api/users
Authorization: Bearer <admin_token>

# Create product
POST /api/products
Authorization: Bearer <admin_token>
{
  "name": "MLM Package",
  "price": 1000,
  "description": "Premium MLM Package"
}
```

### **3. User Operations**
```bash
# Get profile
GET /api/users/profile
Authorization: Bearer <user_token>

# Create order
POST /api/orders
Authorization: Bearer <user_token>
{
  "productId": 1,
  "quantity": 1,
  "paymentMethod": "WALLET"
}
```

---

## 📱 **Frontend Integration**

### **JavaScript/React Example**
```javascript
// API Configuration
const API_BASE = 'https://asmlmbackend-production.up.railway.app';

// Common fetch function
async function apiCall(endpoint, method = 'GET', data = null, token = null) {
  const headers = {
    'Content-Type': 'application/json'
  };
  
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  
  const config = {
    method,
    headers,
    ...(data && { body: JSON.stringify(data) })
  };
  
  try {
    const response = await fetch(`${API_BASE}${endpoint}`, config);
    
    if (!response.ok) {
      throw new Error(`HTTP ${response.status}: ${response.statusText}`);
    }
    
    return await response.json();
  } catch (error) {
    console.error('API Error:', error);
    throw error;
  }
}

// Usage examples
const userProfile = await apiCall('/api/users/profile', 'GET', null, userToken);
const orders = await apiCall('/api/orders', 'GET', null, adminToken);
```

---

## 🔧 **Testing Endpoints**

### **Development Testing**
```bash
# Get OTP for testing
GET /api/users/get-otp/{email}

# Create test user
POST /api/users/create-test-user?email=test@example.com&name=Test User

# Health check
GET /api/health
```

---

## 📊 **Response Formats**

### **Success Response**
```json
{
  "message": "Operation successful",
  "data": {...},
  "timestamp": "2024-01-20T10:00:00Z"
}
```

### **Error Response**
```json
{
  "error": "Error message",
  "timestamp": "2024-01-20T10:00:00Z",
  "path": "/api/endpoint",
  "status": 400
}
```

### **Pagination Response**
```json
{
  "content": [...],
  "totalElements": 100,
  "totalPages": 10,
  "size": 20,
  "number": 0,
  "first": true,
  "last": false
}
```

---

## 🛡️ **Security Features**

### **CORS Configuration**
- **Allowed Origins**: 
  - `http://localhost:3000`
  - `http://localhost:5173`
  - `https://admin-mlm.netlify.app`
  - `https://asmlmbackend-production.up.railway.app`

### **JWT Security**
- **Token Expiration**: 24 hours
- **Refresh Token**: 7 days
- **Algorithm**: HS256

### **Role-Based Access**
- **USER**: Can access own data and create orders
- **ADMIN**: Full system access

---

## 📈 **Performance & Monitoring**

### **Health Check**
```bash
GET /api/health
Response: {"status": "UP", "timestamp": "2024-01-20T10:00:00Z"}
```

### **Activity Logging**
- All user actions are logged
- Admin actions are tracked
- System events are recorded

---

## 🔄 **API Versioning**

- **Current Version**: v1.0.0
- **Base Path**: `/api`
- **Backward Compatibility**: Maintained

---

## 📞 **Support & Documentation**

### **Swagger UI Features**
- Interactive API testing
- Request/response examples
- Authentication testing
- Schema documentation

### **Additional Resources**
- **API Documentation**: `API_DOCUMENTATION.md`
- **Endpoint Summary**: `API_ENDPOINTS_SUMMARY.md`
- **Frontend Integration**: `admin-mlm/src/config/api.js`

---

## 🚀 **Deployment Status**

- ✅ **Production**: Deployed on Railway
- ✅ **Frontend**: Deployed on Netlify
- ✅ **Database**: MySQL on Railway
- ✅ **Documentation**: Complete Swagger UI

---

**Last Updated**: January 2024  
**Version**: 1.0.0  
**Status**: Production Ready ✅
