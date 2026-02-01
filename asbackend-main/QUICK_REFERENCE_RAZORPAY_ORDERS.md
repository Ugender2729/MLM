# 🚀 Quick Reference: Razorpay Order Integration

## 📋 Quick Start

### **1. Create Order with Razorpay**

```bash
POST /api/orders
Authorization: Bearer YOUR_JWT_TOKEN
Content-Type: application/json

{
  "productId": 1,
  "quantity": 1
}
```

**Response:**
```json
{
  "orderId": 123,
  "razorpayOrderId": "order_ABC123",
  "razorpayKey": "rzp_live_xxx",
  "razorpayAmount": 100000,
  "expiresInMinutes": 30,
  "expiresAt": "2024-01-15T10:30:00"
}
```

---

### **2. Verify Payment**

```bash
POST /api/orders/{orderId}/verify-payment
Authorization: Bearer YOUR_JWT_TOKEN
Content-Type: application/json

{
  "razorpay_payment_id": "pay_ABC123",
  "razorpay_order_id": "order_ABC123",
  "razorpay_signature": "signature_xyz"
}
```

**Response:**
```json
{
  "message": "Payment verified successfully! MLM account activated.",
  "orderId": 123,
  "status": "CONFIRMED",
  "referralCode": "REF123456",
  "activationStatus": "ACTIVATED",
  "canRefer": true
}
```

---

### **3. Check Order Status**

```bash
GET /api/orders/{orderId}/status
Authorization: Bearer YOUR_JWT_TOKEN
```

**Response:**
```json
{
  "orderId": 123,
  "status": "PENDING",
  "timeRemainingMinutes": 25,
  "isExpired": false,
  "expiresAt": "2024-01-15T10:30:00"
}
```

---

## 🔄 Complete Flow

```
1. Create Order → Get Razorpay Details
2. Open Razorpay Checkout → User Pays
3. Verify Payment → Activate User
4. Commission Distributed → Referrer Gets Reward
5. Order Expires (30 min) → Auto Cancel
```

---

## ⏰ Order Expiry

| Time | Status | Action |
|------|--------|--------|
| 0-30 min | PENDING | User can pay |
| 30+ min | FAILED | Order expired |

**Scheduled Job:** Runs every 15 minutes

---

## 🎯 Key Features

✅ Razorpay integration  
✅ Payment verification  
✅ Order expiry (30 min)  
✅ Commission distribution  
✅ Activity logging  
✅ Webhook support  

---

## 📞 Support

- **Documentation:** `RAZORPAY_ORDER_INTEGRATION_COMPLETE.md`
- **Logs:** Check `application.log`
- **Database:** Check `wallet_transaction` table

---

## 🔧 Configuration

```properties
# Razorpay
razorpay.key.id=rzp_live_xxx
razorpay.key.secret=xxx
razorpay.webhook.secret=xxx

# Order Expiry
order.expiry.minutes=30
```

---

**Last Updated:** January 2024  
**Status:** ✅ Production Ready

