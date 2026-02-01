# 🚀 MLM Backend API Documentation

## 📋 Complete Swagger/OpenAPI Documentation

### Base URL
- **Production**: `https://asmlmbackend-production.up.railway.app`
- **Local**: `http://localhost:8080`

---

## 🔐 **Authentication Endpoints**

### **POST** `/api/users/register`
**Description**: Register a new user and send OTP for verification
**Request Body**:
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "phoneNumber": "+1234567890",
  "password": "password123",
  "referredByCode": "REF123" // Optional
}
```
**Response**: `{"message": "OTP sent to email successfully"}`

### **POST** `/api/users/verify-otp`
**Description**: Verify OTP and complete registration
**Request Body**:
```json
{
  "email": "john@example.com",
  "otp": "123456"
}
```
**Response**: 
```json
{
  "message": "OTP verified successfully. User registered.",
  "userId": 1,
  "name": "John Doe",
  "email": "john@example.com",
  "phoneNumber": "+1234567890",
  "status": "ACTIVE",
  "walletBalance": 0,
  "referralCount": 0
}
```

### **POST** `/api/users/resend-otp`
**Description**: Resend OTP to user's email
**Request Body**:
```json
{
  "email": "john@example.com"
}
```

### **POST** `/api/users/login`
**Description**: User login
**Request Body**:
```json
{
  "email": "john@example.com",
  "password": "password123"
}
```
**Response**:
```json
{
  "accessToken": "jwt_token_here",
  "refreshToken": "refresh_token_here",
  "user": {
    "userId": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "role": "USER"
  }
}
```

### **POST** `/api/users/refresh-token`
**Description**: Refresh JWT token
**Request Body**:
```json
{
  "refreshToken": "refresh_token_here"
}
```

### **GET** `/api/users/profile`
**Description**: Get current user profile
**Headers**: `Authorization: Bearer <token>`
**Response**:
```json
{
  "userId": 1,
  "name": "John Doe",
  "email": "john@example.com",
  "phoneNumber": "+1234567890",
  "status": "ACTIVE",
  "walletBalance": 1000,
  "referralCount": 5,
  "tier": "GOLD",
  "level": "Level 1"
}
```

---

## 👥 **User Management Endpoints**

### **GET** `/api/users`
**Description**: Get all users (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`
**Query Parameters**:
- `page` (default: 0)
- `size` (default: 20)
- `status` (optional)
- `tier` (optional)
- `search` (optional)

### **GET** `/api/users/{userId}`
**Description**: Get user by ID
**Headers**: `Authorization: Bearer <token>`

### **PUT** `/api/users/{userId}`
**Description**: Update user profile
**Headers**: `Authorization: Bearer <token>`
**Request Body**:
```json
{
  "name": "Updated Name",
  "phoneNumber": "+9876543210"
}
```

### **POST** `/api/users/create-admin`
**Description**: Create admin user (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`
**Request Body**:
```json
{
  "name": "Admin User",
  "email": "admin@example.com",
  "password": "admin123",
  "phoneNumber": "+1234567890"
}
```

### **GET** `/api/users/top-performers`
**Description**: Get top performing users
**Headers**: `Authorization: Bearer <token>`

### **GET** `/api/users/tier-level-breakdown`
**Description**: Get tier and level breakdown
**Headers**: `Authorization: Bearer <token>`

---

## 🛍️ **Product Management Endpoints**

### **GET** `/api/products`
**Description**: Get all products
**Headers**: `Authorization: Bearer <token>`

### **POST** `/api/products`
**Description**: Create new product (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`
**Request Body**:
```json
{
  "name": "MLM Package",
  "description": "Premium MLM Package",
  "price": 1000,
  "category": "PACKAGE",
  "isActive": true
}
```

### **GET** `/api/products/{productId}`
**Description**: Get product by ID
**Headers**: `Authorization: Bearer <token>`

### **PUT** `/api/products/{productId}`
**Description**: Update product (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`

### **DELETE** `/api/products/{productId}`
**Description**: Delete product (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`

---

## 📦 **Order Management Endpoints**

### **GET** `/api/orders`
**Description**: Get all orders (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`
**Query Parameters**:
- `userId` (optional)
- `status` (optional)
- `page` (default: 0)
- `size` (default: 20)

**Response**:
```json
{
  "orders": [
    {
      "id": 1,
      "amount": 1000,
      "status": "SUCCESS",
      "type": "ORDER_PAYMENT",
      "description": "Order for MLM Package (x1)",
      "createdAt": "2024-01-20T10:00:00Z",
      "userId": 1,
      "userName": "John Doe",
      "userEmail": "john@example.com",
      "productInfo": "Order for MLM Package (x1)"
    }
  ],
  "totalElements": 1
}
```

### **POST** `/api/orders`
**Description**: Create new order (User only)
**Headers**: `Authorization: Bearer <token>`
**Request Body**:
```json
{
  "productId": 1,
  "quantity": 1,
  "paymentMethod": "WALLET"
}
```

### **GET** `/api/orders/statistics`
**Description**: Get order statistics (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`
**Response**:
```json
{
  "totalOrders": 10,
  "pendingOrders": 2,
  "completedOrders": 7,
  "failedOrders": 1,
  "totalRevenue": 10000
}
```

---

## 💳 **Payment Management Endpoints**

### **GET** `/api/payments`
**Description**: Get all payments (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`
**Query Parameters**:
- `userId` (optional)
- `type` (optional)
- `status` (optional)
- `page` (default: 0)
- `size` (default: 20)

**Response**:
```json
{
  "payments": [
    {
      "id": 1,
      "amount": 1000,
      "type": "DEPOSIT",
      "status": "SUCCESS",
      "description": "Wallet deposit",
      "createdAt": "2024-01-20T10:00:00Z",
      "userId": 1,
      "userName": "John Doe",
      "userEmail": "john@example.com"
    }
  ],
  "totalElements": 1
}
```

### **POST** `/api/payments/process`
**Description**: Process payment (User/Admin)
**Headers**: `Authorization: Bearer <token>`
**Request Body**:
```json
{
  "userId": 1,
  "amount": 1000,
  "type": "DEPOSIT",
  "description": "Wallet deposit"
}
```

### **GET** `/api/payments/statistics`
**Description**: Get payment statistics (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`

### **GET** `/api/payments/user/{userId}`
**Description**: Get user payment history
**Headers**: `Authorization: Bearer <token>`

---

## 💰 **Withdrawal Management Endpoints**

### **GET** `/api/withdrawals`
**Description**: Get all withdrawals (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`
**Query Parameters**:
- `userId` (optional)
- `status` (optional)
- `page` (default: 0)
- `size` (default: 20)

**Response**:
```json
{
  "withdrawals": [
    {
      "id": 1,
      "amount": 500,
      "status": "PENDING",
      "type": "WITHDRAW",
      "description": "User withdrawal request",
      "createdAt": "2024-01-20T10:00:00Z",
      "userId": 1,
      "userName": "John Doe",
      "userEmail": "john@example.com"
    }
  ],
  "totalElements": 1
}
```

### **POST** `/api/withdrawals`
**Description**: Request withdrawal (User only)
**Headers**: `Authorization: Bearer <token>`
**Request Body**:
```json
{
  "amount": 500,
  "description": "Withdrawal request"
}
```

### **PUT** `/api/withdrawals/{withdrawalId}/status`
**Description**: Update withdrawal status (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`
**Request Body**:
```json
{
  "status": "SUCCESS",
  "reason": "Approved"
}
```

### **GET** `/api/withdrawals/statistics`
**Description**: Get withdrawal statistics (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`

---

## 💎 **Commission Management Endpoints**

### **GET** `/api/commissions/admin/dashboard`
**Description**: Get commission dashboard (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`
**Response**:
```json
{
  "pendingCommissions": 5,
  "paidCommissions": 10,
  "totalPendingAmount": 2500,
  "totalPaidAmount": 5000,
  "recentCommissions": [...]
}
```

### **GET** `/api/commissions/admin/status/{status}`
**Description**: Get commissions by status (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`
**Path Parameters**:
- `status`: PENDING, PAID, FAILED

### **GET** `/api/commissions/monthly-revenue`
**Description**: Get monthly revenue data
**Headers**: `Authorization: Bearer <token>`

### **PUT** `/api/commissions/admin/bulk-status`
**Description**: Bulk update commission status (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`
**Request Body**:
```json
{
  "commissionIds": [1, 2, 3],
  "status": "PAID",
  "reason": "Bulk approval"
}
```

---

## 🏆 **Tier Management Endpoints**

### **GET** `/api/admin/tier-management/structure`
**Description**: Get tier structure
**Headers**: `Authorization: Bearer <admin_token>`

### **PUT** `/api/admin/tier-management/structure`
**Description**: Update tier structure (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`

### **GET** `/api/admin/tier-management/statistics`
**Description**: Get tier statistics
**Headers**: `Authorization: Bearer <admin_token>`

### **POST** `/api/admin/tier-management/reset`
**Description**: Reset tier structure to default (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`

---

## ⚙️ **Settings Management Endpoints**

### **GET** `/api/settings/commission-configs`
**Description**: Get commission configurations
**Headers**: `Authorization: Bearer <admin_token>`

### **PUT** `/api/settings/commission-configs`
**Description**: Update commission configurations (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`

### **POST** `/api/settings/commission-configs/initialize`
**Description**: Initialize commission configurations (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`

### **PUT** `/api/settings/commission-configs/bulk`
**Description**: Bulk update commission configurations (Admin only)
**Headers**: `Authorization: Bearer <admin_token>`

### **GET** `/api/settings/system-stats`
**Description**: Get system statistics
**Headers**: `Authorization: Bearer <admin_token>`

---

## 📊 **Activity Logs Endpoints**

### **GET** `/api/activity-logs`
**Description**: Get activity logs
**Headers**: `Authorization: Bearer <admin_token>`
**Query Parameters**:
- `page` (default: 0)
- `size` (default: 20)
- `actionType` (optional)
- `category` (optional)
- `severity` (optional)

### **GET** `/api/activity-logs/recent`
**Description**: Get recent activity logs
**Headers**: `Authorization: Bearer <admin_token>`

### **GET** `/api/activity-logs/statistics`
**Description**: Get activity log statistics
**Headers**: `Authorization: Bearer <admin_token>`

---

## 🧪 **Testing Endpoints**

### **GET** `/api/users/get-otp/{email}`
**Description**: Get OTP for testing (Development only)
**Response**: `{"otp": "123456"}`

### **POST** `/api/users/create-user-direct`
**Description**: Create user directly without OTP (Testing only)
**Request Body**: Same as register

### **POST** `/api/users/create-test-user`
**Description**: Create test user with minimal data
**Query Parameters**:
- `email`: User email
- `name`: User name
- `referralCode`: Optional referral code

### **GET** `/api/health`
**Description**: Health check endpoint
**Response**: `{"status": "UP", "timestamp": "2024-01-20T10:00:00Z"}`

---

## 🔒 **Authentication & Authorization**

### **Roles**:
- **USER**: Regular user access
- **ADMIN**: Full administrative access

### **JWT Token Structure**:
```json
{
  "sub": "user@example.com",
  "userId": 1,
  "role": "USER",
  "iat": 1640995200,
  "exp": 1641081600
}
```

### **Headers Required**:
```
Authorization: Bearer <jwt_token>
Content-Type: application/json
```

---

## 📝 **Common Response Formats**

### **Success Response**:
```json
{
  "message": "Operation successful",
  "data": {...}
}
```

### **Error Response**:
```json
{
  "error": "Error message",
  "timestamp": "2024-01-20T10:00:00Z",
  "path": "/api/endpoint"
}
```

### **Pagination Response**:
```json
{
  "content": [...],
  "totalElements": 100,
  "totalPages": 10,
  "size": 20,
  "number": 0
}
```

---

## 🚀 **Quick Start Guide**

1. **Register User**: `POST /api/users/register`
2. **Verify OTP**: `POST /api/users/verify-otp`
3. **Login**: `POST /api/users/login`
4. **Get Profile**: `GET /api/users/profile`
5. **Create Order**: `POST /api/orders`
6. **Request Withdrawal**: `POST /api/withdrawals`

---

## 📞 **Support**

For API support and documentation updates, contact the development team.

**Last Updated**: January 2024
**Version**: 1.0.0
