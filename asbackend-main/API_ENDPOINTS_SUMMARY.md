# 🚀 MLM Backend API Endpoints Summary

## 📊 **Total Endpoints: 50+**

### 🔐 **Authentication & User Management (15 endpoints)**
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/users/register` | Register new user | ❌ |
| POST | `/api/users/verify-otp` | Verify OTP | ❌ |
| POST | `/api/users/resend-otp` | Resend OTP | ❌ |
| POST | `/api/users/login` | User login | ❌ |
| POST | `/api/users/refresh-token` | Refresh JWT token | ❌ |
| GET | `/api/users/profile` | Get user profile | ✅ |
| GET | `/api/users` | Get all users | ✅ (Admin) |
| GET | `/api/users/{userId}` | Get user by ID | ✅ |
| PUT | `/api/users/{userId}` | Update user | ✅ |
| POST | `/api/users/create-admin` | Create admin | ✅ (Admin) |
| GET | `/api/users/top-performers` | Top performers | ✅ |
| GET | `/api/users/tier-level-breakdown` | Tier breakdown | ✅ |
| GET | `/api/users/get-otp/{email}` | Get OTP (Testing) | ❌ |
| POST | `/api/users/create-user-direct` | Create user direct | ❌ |
| POST | `/api/users/create-test-user` | Create test user | ❌ |

### 🛍️ **Product Management (5 endpoints)**
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/products` | Get all products | ✅ |
| POST | `/api/products` | Create product | ✅ (Admin) |
| GET | `/api/products/{productId}` | Get product by ID | ✅ |
| PUT | `/api/products/{productId}` | Update product | ✅ (Admin) |
| DELETE | `/api/products/{productId}` | Delete product | ✅ (Admin) |

### 📦 **Order Management (3 endpoints)**
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/orders` | Get all orders | ✅ (Admin) |
| POST | `/api/orders` | Create order | ✅ |
| GET | `/api/orders/statistics` | Order statistics | ✅ (Admin) |

### 💳 **Payment Management (4 endpoints)**
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/payments` | Get all payments | ✅ (Admin) |
| POST | `/api/payments/process` | Process payment | ✅ |
| GET | `/api/payments/statistics` | Payment statistics | ✅ (Admin) |
| GET | `/api/payments/user/{userId}` | User payment history | ✅ |

### 💰 **Withdrawal Management (4 endpoints)**
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/withdrawals` | Get all withdrawals | ✅ (Admin) |
| POST | `/api/withdrawals` | Request withdrawal | ✅ |
| PUT | `/api/withdrawals/{id}/status` | Update withdrawal status | ✅ (Admin) |
| GET | `/api/withdrawals/statistics` | Withdrawal statistics | ✅ (Admin) |

### 💎 **Commission Management (5 endpoints)**
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/commissions/admin/dashboard` | Commission dashboard | ✅ (Admin) |
| GET | `/api/commissions/admin/status/{status}` | Commissions by status | ✅ (Admin) |
| GET | `/api/commissions/monthly-revenue` | Monthly revenue | ✅ |
| PUT | `/api/commissions/admin/bulk-status` | Bulk update status | ✅ (Admin) |
| GET | `/api/commissions/admin/status/PENDING` | Pending commissions | ✅ (Admin) |

### 🏆 **Tier Management (4 endpoints)**
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/admin/tier-management/structure` | Get tier structure | ✅ (Admin) |
| PUT | `/api/admin/tier-management/structure` | Update tier structure | ✅ (Admin) |
| GET | `/api/admin/tier-management/statistics` | Tier statistics | ✅ (Admin) |
| POST | `/api/admin/tier-management/reset` | Reset tier structure | ✅ (Admin) |

### ⚙️ **Settings Management (5 endpoints)**
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/settings/commission-configs` | Get commission configs | ✅ (Admin) |
| PUT | `/api/settings/commission-configs` | Update commission configs | ✅ (Admin) |
| POST | `/api/settings/commission-configs/initialize` | Initialize configs | ✅ (Admin) |
| PUT | `/api/settings/commission-configs/bulk` | Bulk update configs | ✅ (Admin) |
| GET | `/api/settings/system-stats` | System statistics | ✅ (Admin) |

### 📊 **Activity Logs (3 endpoints)**
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/activity-logs` | Get activity logs | ✅ (Admin) |
| GET | `/api/activity-logs/recent` | Recent activity logs | ✅ (Admin) |
| GET | `/api/activity-logs/statistics` | Activity statistics | ✅ (Admin) |

### 🧪 **Testing & Health (2 endpoints)**
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/health` | Health check | ❌ |
| GET | `/api/test` | Test endpoint | ❌ |

---

## 🔑 **Authentication Summary**

### **Public Endpoints (No Auth Required)**
- User registration & OTP verification
- User login
- Health check
- Testing endpoints

### **User Endpoints (JWT Required)**
- Profile management
- Order creation
- Payment processing
- Withdrawal requests
- Commission viewing

### **Admin Endpoints (Admin JWT Required)**
- User management
- Product management
- Order management
- Payment management
- Withdrawal management
- Commission management
- Tier management
- Settings management
- Activity logs

---

## 📱 **Frontend Integration**

### **Base URLs**
```javascript
// Production
const API_BASE = 'https://asmlmbackend-production.up.railway.app';

// Local Development
const API_BASE = 'http://localhost:8080';
```

### **Common Headers**
```javascript
const headers = {
  'Authorization': `Bearer ${token}`,
  'Content-Type': 'application/json'
};
```

### **Error Handling**
```javascript
try {
  const response = await fetch(`${API_BASE}/api/endpoint`, {
    method: 'POST',
    headers,
    body: JSON.stringify(data)
  });
  
  if (!response.ok) {
    throw new Error(`HTTP ${response.status}: ${response.statusText}`);
  }
  
  const result = await response.json();
  return result;
} catch (error) {
  console.error('API Error:', error);
  throw error;
}
```

---

## 🚀 **Quick Access URLs**

### **Swagger UI**
- **Production**: `https://asmlmbackend-production.up.railway.app/swagger-ui.html`
- **Local**: `http://localhost:8080/swagger-ui.html`

### **API Documentation**
- **Production**: `https://asmlmbackend-production.up.railway.app/v3/api-docs`
- **Local**: `http://localhost:8080/v3/api-docs`

---

## 📊 **Statistics**

- **Total Controllers**: 16
- **Total Endpoints**: 50+
- **Authentication Endpoints**: 15
- **Admin Endpoints**: 25+
- **User Endpoints**: 10+
- **Public Endpoints**: 5+

---

**Last Updated**: January 2024  
**Version**: 1.0.0  
**Status**: Production Ready ✅
