package com.example.demo.controller;

import com.example.demo.entity.Users;
import com.example.demo.entity.Product;
import com.example.demo.entity.Wallet;
import com.example.demo.entity.WalletTransaction;
import com.example.demo.entity.Order;
import com.example.demo.entity.enums.TransactionType;
import com.example.demo.entity.enums.TransactionStatus;
import com.example.demo.entity.enums.DeliveryStatus;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.WalletRepository;
import com.example.demo.repository.WalletTransactionRepository;
import com.example.demo.service.ActivityLogService;
import com.example.demo.service.MLMCommissionService;
import com.example.demo.service.AdvancedUserProgressService;
import com.example.demo.util.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.sql.Timestamp;
import java.util.*;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173", "https://admin-mlm-production.up.railway.app", "https://asmlmbackend-production.up.railway.app", "https://admin-mlm.netlify.app", "https://asmlm-production.up.railway.app", "https://cqwealth.up.railway.app", "capacitor://localhost", "ionic://localhost"})
@RequiredArgsConstructor
@Tag(name = "Order Management", description = "Handle order creation, tracking, and management")
public class OrderController {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final ActivityLogService activityLogService;
    private final MLMCommissionService mlmCommissionService;
    private final AdvancedUserProgressService advancedUserProgressService;
    private final com.example.demo.service.RazorpayService razorpayService;
    private final com.example.demo.service.OrderExpiryService orderExpiryService;
    private final JwtService jwtService;
    
    @Operation(summary = "Get all orders", description = "Get all orders with filtering")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAllOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            System.out.println("🔍 Fetching orders with filters...");
            
            // Get all order payments (transactions with ORDER_PAYMENT type)
            List<WalletTransaction> orderPayments = walletTransactionRepository.findAll().stream()
                .filter(t -> t.getType() == TransactionType.ORDER_PAYMENT)
                .toList();
            
            // Apply filters
            if (status != null) {
                orderPayments = orderPayments.stream()
                    .filter(o -> o.getStatus() != null && o.getStatus().toString().equalsIgnoreCase(status))
                    .toList();
            }
            
            if (userId != null) {
                orderPayments = orderPayments.stream()
                    .filter(o -> o.getWallet() != null && o.getWallet().getUser() != null && 
                               o.getWallet().getUser().getUserId().equals(userId))
                    .toList();
            }
            
            // Convert to response format
            List<Map<String, Object>> orderList = new ArrayList<>();
            for (WalletTransaction orderPayment : orderPayments) {
                Map<String, Object> orderData = new HashMap<>();
                orderData.put("id", orderPayment.getId());
                orderData.put("orderNumber", "ORD" + orderPayment.getId());
                orderData.put("totalAmount", orderPayment.getAmount());
                orderData.put("status", orderPayment.getStatus());
                orderData.put("paymentStatus", orderPayment.getStatus());
                orderData.put("deliveryStatus", orderPayment.getDeliveryStatus() != null ? 
                    orderPayment.getDeliveryStatus().toString() : "PENDING");
                orderData.put("createdAt", orderPayment.getCreatedAt());
                
                if (orderPayment.getWallet() != null && orderPayment.getWallet().getUser() != null) {
                    Users user = orderPayment.getWallet().getUser();
                    orderData.put("userId", user.getUserId());
                    orderData.put("userName", user.getName());
                    orderData.put("userEmail", user.getEmail());
                    orderData.put("userPhone", user.getPhoneNumber());
                    orderData.put("referenceCode", user.getReferenceCode());
                }
                
                orderData.put("description", orderPayment.getRemark());
                
                // Shipping details
                orderData.put("shippingName", orderPayment.getShippingName());
                orderData.put("shippingPhone", orderPayment.getShippingPhone());
                orderData.put("shippingAddress", orderPayment.getShippingAddress());
                orderData.put("shippingCity", orderPayment.getShippingCity());
                orderData.put("shippingState", orderPayment.getShippingState());
                orderData.put("shippingPincode", orderPayment.getShippingPincode());
                
                // Razorpay details
                orderData.put("razorpayOrderId", orderPayment.getRazorpayOrderId());
                orderData.put("razorpayPaymentId", orderPayment.getRazorpayPaymentId());
                orderData.put("razorpaySignature", orderPayment.getRazorpaySignature());
                
                // Payment method
                orderData.put("paymentMethod", "RAZORPAY");
                
                // Order expiry information
                if (orderPayment.getCreatedAt() != null) {
                    long createdAt = orderPayment.getCreatedAt().getTime();
                    long expiryTime = createdAt + (30 * 60 * 1000); // 30 minutes
                    long currentTime = System.currentTimeMillis();
                    boolean isExpired = currentTime > expiryTime;
                    
                    orderData.put("expiresAt", new Timestamp(expiryTime));
                    orderData.put("isExpired", isExpired);
                    
                    if (!isExpired && orderPayment.getStatus() == TransactionStatus.PENDING) {
                        long remainingMs = expiryTime - currentTime;
                        long remainingMinutes = remainingMs / (60 * 1000);
                        orderData.put("timeRemaining", Math.max(0, remainingMinutes));
                    } else {
                        orderData.put("timeRemaining", null);
                    }
                }
                
                // Product information (for MLM activation orders)
                if (orderPayment.getAmount() != null && orderPayment.getAmount().compareTo(new BigDecimal("1000")) == 0) {
                    List<Map<String, Object>> products = new ArrayList<>();
                    Map<String, Object> mlmPackage = new HashMap<>();
                    mlmPackage.put("name", "MLM Activation Package");
                    mlmPackage.put("quantity", 1);
                    mlmPackage.put("price", orderPayment.getAmount());
                    mlmPackage.put("description", "Complete MLM activation package with referral system access");
                    products.add(mlmPackage);
                    orderData.put("orderItems", products);
                } else {
                    orderData.put("orderItems", new ArrayList<>());
                }
                
                orderList.add(orderData);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("orders", orderList);
            response.put("total", orderList.size());
            
            System.out.println("✅ Found " + orderList.size() + " orders");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching orders: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch orders: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get detailed order information", description = "Get comprehensive order details by ID")
    @GetMapping("/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getOrderDetails(@PathVariable Long orderId) {
        try {
            System.out.println("🔍 Fetching detailed order information for ID: " + orderId);
            
            // Find the order transaction
            Optional<WalletTransaction> orderTransactionOpt = walletTransactionRepository.findById(orderId);
            if (orderTransactionOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            WalletTransaction orderPayment = orderTransactionOpt.get();
            
            // Verify this is an order payment
            if (orderPayment.getType() != TransactionType.ORDER_PAYMENT) {
                return ResponseEntity.badRequest().body(Map.of("error", "Transaction is not an order payment"));
            }
            
            // Build comprehensive order details
            Map<String, Object> orderDetails = new HashMap<>();
            
            // Basic order information
            orderDetails.put("id", orderPayment.getId());
            orderDetails.put("orderNumber", "ORD" + orderPayment.getId());
            orderDetails.put("totalAmount", orderPayment.getAmount());
            orderDetails.put("status", orderPayment.getStatus());
            orderDetails.put("paymentStatus", orderPayment.getStatus());
            orderDetails.put("deliveryStatus", orderPayment.getDeliveryStatus() != null ? 
                orderPayment.getDeliveryStatus().toString() : "PENDING");
            orderDetails.put("createdAt", orderPayment.getCreatedAt());
            orderDetails.put("description", orderPayment.getRemark());
            
            // User information
            if (orderPayment.getWallet() != null && orderPayment.getWallet().getUser() != null) {
                Users user = orderPayment.getWallet().getUser();
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("userId", user.getUserId());
                userInfo.put("userName", user.getName());
                userInfo.put("userEmail", user.getEmail());
                userInfo.put("userPhone", user.getPhoneNumber());
                userInfo.put("referenceCode", user.getReferenceCode());
                userInfo.put("hasPaidActivation", user.getHasPaidActivation());
                userInfo.put("isFirstOrder", user.getIsFirstOrder());
                orderDetails.put("user", userInfo);
            }
            
            // Shipping details
            Map<String, Object> shippingInfo = new HashMap<>();
            shippingInfo.put("shippingName", orderPayment.getShippingName());
            shippingInfo.put("shippingPhone", orderPayment.getShippingPhone());
            shippingInfo.put("shippingAddress", orderPayment.getShippingAddress());
            shippingInfo.put("shippingCity", orderPayment.getShippingCity());
            shippingInfo.put("shippingState", orderPayment.getShippingState());
            shippingInfo.put("shippingPincode", orderPayment.getShippingPincode());
            orderDetails.put("shipping", shippingInfo);
            
            // Razorpay payment details
            Map<String, Object> paymentInfo = new HashMap<>();
            paymentInfo.put("paymentMethod", "RAZORPAY");
            paymentInfo.put("razorpayOrderId", orderPayment.getRazorpayOrderId());
            paymentInfo.put("razorpayPaymentId", orderPayment.getRazorpayPaymentId());
            paymentInfo.put("razorpaySignature", orderPayment.getRazorpaySignature());
            orderDetails.put("payment", paymentInfo);
            
            // Order timing and expiry
            if (orderPayment.getCreatedAt() != null) {
                long createdAt = orderPayment.getCreatedAt().getTime();
                long expiryTime = createdAt + (30 * 60 * 1000); // 30 minutes
                long currentTime = System.currentTimeMillis();
                boolean isExpired = currentTime > expiryTime;
                
                Map<String, Object> timingInfo = new HashMap<>();
                timingInfo.put("createdAt", orderPayment.getCreatedAt());
                timingInfo.put("expiresAt", new Timestamp(expiryTime));
                timingInfo.put("isExpired", isExpired);
                
                if (!isExpired && orderPayment.getStatus() == TransactionStatus.PENDING) {
                    long remainingMs = expiryTime - currentTime;
                    long remainingMinutes = remainingMs / (60 * 1000);
                    timingInfo.put("timeRemaining", Math.max(0, remainingMinutes));
                } else {
                    timingInfo.put("timeRemaining", null);
                }
                
                orderDetails.put("timing", timingInfo);
            }
            
            // Product information
            List<Map<String, Object>> products = new ArrayList<>();
            if (orderPayment.getAmount() != null && orderPayment.getAmount().compareTo(new BigDecimal("1000")) == 0) {
                Map<String, Object> mlmPackage = new HashMap<>();
                mlmPackage.put("productId", "MLM_ACTIVATION");
                mlmPackage.put("name", "MLM Activation Package");
                mlmPackage.put("quantity", 1);
                mlmPackage.put("unitPrice", orderPayment.getAmount());
                mlmPackage.put("totalPrice", orderPayment.getAmount());
                mlmPackage.put("description", "Complete MLM activation package with referral system access");
                mlmPackage.put("category", "ACTIVATION");
                products.add(mlmPackage);
            }
            orderDetails.put("products", products);
            
            // System information
            Map<String, Object> systemInfo = new HashMap<>();
            systemInfo.put("transactionType", orderPayment.getType().toString());
            systemInfo.put("walletTransactionId", orderPayment.getId());
            systemInfo.put("metaFromUserId", orderPayment.getMetaFromUserId());
            systemInfo.put("lastUpdated", System.currentTimeMillis());
            orderDetails.put("system", systemInfo);
            
            System.out.println("✅ Order details retrieved successfully for order: " + orderDetails.get("orderNumber"));
            return ResponseEntity.ok(orderDetails);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching order details: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch order details: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Create new order with Razorpay integration", description = "Create a new order for products and generate Razorpay payment order")
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, Object>> createOrder(
            @RequestBody Object requestBody,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String shippingAddress,
            @RequestParam(required = false) String shippingName,
            @RequestParam(required = false) String shippingPhone,
            @RequestParam(required = false) String shippingCity,
            @RequestParam(required = false) String shippingState,
            @RequestParam(required = false) String shippingPincode,
            @AuthenticationPrincipal Users currentUser,
            HttpServletRequest httpRequest) {
        try {
            System.out.println("🛒 Creating order for user: " + (currentUser != null ? currentUser.getEmail() : "userId: " + userId));
            
            // Handle both single product and multiple products
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> orderItems;
            if (requestBody instanceof List) {
                orderItems = (List<Map<String, Object>>) requestBody;
            } else if (requestBody instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> singleItem = (Map<String, Object>) requestBody;
                orderItems = List.of(singleItem);
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid request format"));
            }
            
            // Get the user (either from authentication or parameter)
            Users user = currentUser;
            if (user == null && userId != null) {
                Optional<Users> userOpt = userRepository.findById(userId);
                if (userOpt.isEmpty()) {
                    return ResponseEntity.badRequest().body(Map.of("error", "User not found"));
                }
                user = userOpt.get();
            }
            
            if (user == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "User authentication required"));
            }
            
            // Calculate total amount for all products
            BigDecimal totalAmount = BigDecimal.ZERO;
            List<Map<String, Object>> processedItems = new ArrayList<>();
            
            for (Map<String, Object> item : orderItems) {
                Long productId = Long.valueOf(item.get("productId").toString());
                Integer quantity = Integer.valueOf(item.get("quantity").toString());
                
                if (quantity <= 0) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Quantity must be greater than 0"));
                }
                
                // Get product
                Optional<Product> productOpt = productRepository.findById(productId);
                if (productOpt.isEmpty()) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Product not found: " + productId));
                }
                
                Product product = productOpt.get();
                BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
                totalAmount = totalAmount.add(itemTotal);
                
                // Store processed item info
                Map<String, Object> processedItem = new HashMap<>();
                processedItem.put("productId", productId);
                processedItem.put("productName", product.getName());
                processedItem.put("quantity", quantity);
                processedItem.put("price", product.getPrice());
                processedItem.put("itemTotal", itemTotal);
                processedItems.add(processedItem);
            }
            
            // ✅ REMOVED: Blocking check that prevented users from ordering after MLM activation
            // Users should be able to purchase products after completing MLM activation
            
            // Create order - payment is required first
            // Get or create wallet for the user
            Optional<Wallet> walletOpt = walletRepository.findByUser(user);
            Wallet wallet;
            if (walletOpt.isEmpty()) {
                wallet = new Wallet();
                wallet.setUser(user);
                wallet.setWalletBalance(BigDecimal.ZERO);
                wallet = walletRepository.save(wallet);
            } else {
                wallet = walletOpt.get();
            }
            
            // Create PENDING order - user must pay to activate
            WalletTransaction orderPayment = new WalletTransaction();
            orderPayment.setWallet(wallet);
            orderPayment.setAmount(totalAmount);
            orderPayment.setType(TransactionType.ORDER_PAYMENT);
            orderPayment.setStatus(TransactionStatus.PENDING); // PENDING until payment
            
            // Set order description based on whether user has already activated
            if (!user.getHasPaidActivation()) {
                orderPayment.setRemark("MLM Activation Order - ₹" + totalAmount + " (Payment Required)");
            } else {
                orderPayment.setRemark("Product Order - ₹" + totalAmount + " (Payment Required)");
            }
            
            // Set shipping details
            orderPayment.setShippingName(shippingName);
            orderPayment.setShippingPhone(shippingPhone);
            orderPayment.setShippingAddress(shippingAddress);
            orderPayment.setShippingCity(shippingCity);
            orderPayment.setShippingState(shippingState);
            orderPayment.setShippingPincode(shippingPincode);
            
            WalletTransaction savedTransaction = walletTransactionRepository.save(orderPayment);
            
            // 🎯 CREATE RAZORPAY ORDER
            try {
                String receipt = "ORD_" + savedTransaction.getId() + "_" + System.currentTimeMillis();
                Map<String, Object> razorpayOrderRequest = new HashMap<>();
                razorpayOrderRequest.put("amount", totalAmount.multiply(new BigDecimal("100")).intValue()); // Convert to paise
                razorpayOrderRequest.put("currency", "INR");
                razorpayOrderRequest.put("receipt", receipt);
                razorpayOrderRequest.put("notes", Map.of(
                    "orderId", savedTransaction.getId().toString(),
                    "userId", user.getUserId().toString(),
                    "type", "MLM_ACTIVATION"
                ));
                
                Map<String, Object> razorpayOrder = razorpayService.createRazorpayOrder(razorpayOrderRequest);
                
                System.out.println("✅ Razorpay order created: " + razorpayOrder.get("id"));
            
            // Log activity
            activityLogService.logUserAction(
                user.getUserId(),
                "ORDER_CREATED",
                "ORDER",
                savedTransaction.getId(),
                    String.format("Order created with %d products (Total: ₹%s) - Razorpay Order: %s", 
                        orderItems.size(), totalAmount, razorpayOrder.get("id")),
                httpRequest
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Order created successfully. Please complete payment to activate your MLM account.");
            response.put("orderId", savedTransaction.getId());
            response.put("orderNumber", "ORD" + savedTransaction.getId());
            response.put("totalAmount", totalAmount);
            response.put("status", "PENDING");
            response.put("paymentStatus", "PENDING");
            response.put("items", processedItems);
            response.put("shippingAddress", shippingAddress != null ? shippingAddress : "Not specified");
            response.put("activationStatus", "PENDING_PAYMENT");
            response.put("canRefer", false);
                response.put("requiresPayment", true);
                
                // Add Razorpay details as nested object
                Map<String, Object> razorpayOrderDetails = new HashMap<>();
                razorpayOrderDetails.put("id", razorpayOrder.get("id"));
                razorpayOrderDetails.put("amount", razorpayOrder.get("amount"));
                razorpayOrderDetails.put("currency", razorpayOrder.get("currency"));
                razorpayOrderDetails.put("key", razorpayOrder.containsKey("key") ? razorpayOrder.get("key") : "rzp_live_AEcWKhM01jAKqu");
                razorpayOrderDetails.put("receipt", razorpayOrder.get("receipt"));
                response.put("razorpayOrder", razorpayOrderDetails);
                response.put("expiresInMinutes", 30);
                response.put("expiresAt", java.time.LocalDateTime.now().plusMinutes(30).toString());
                
                return ResponseEntity.ok(response);
                
            } catch (Exception razorpayError) {
                System.err.println("❌ Error creating Razorpay order: " + razorpayError.getMessage());
                // Still return order created, but without Razorpay details
                // Frontend can handle this gracefully
                
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Order created but Razorpay integration failed. Please contact support.");
                response.put("orderId", savedTransaction.getId());
                response.put("orderNumber", "ORD" + savedTransaction.getId());
                response.put("totalAmount", totalAmount);
                response.put("status", "PENDING");
                response.put("paymentStatus", "PENDING");
                response.put("items", processedItems);
                response.put("error", "Razorpay integration failed: " + razorpayError.getMessage());
            response.put("requiresPayment", true);
            
            return ResponseEntity.ok(response);
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error creating order: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to create order: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Verify Razorpay payment", description = "Verify Razorpay payment and activate user")
    @PostMapping("/{orderId}/verify-payment")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, Object>> verifyPayment(
            @PathVariable Long orderId,
            @RequestBody Map<String, Object> paymentData,
            @RequestParam(required = false) Long userId,
            @AuthenticationPrincipal Users currentUser,
            HttpServletRequest httpRequest) {
        try {
            System.out.println("🔍 Verifying payment for order: " + orderId);
            
            // Get the user
            Users user = currentUser;
            if (user == null && userId != null) {
                Optional<Users> userOpt = userRepository.findById(userId);
                if (userOpt.isEmpty()) {
                    return ResponseEntity.badRequest().body(Map.of("error", "User not found"));
                }
                user = userOpt.get();
            }
            
            if (user == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "User authentication required"));
            }
            
            // Find the order transaction
            Optional<WalletTransaction> orderOpt = walletTransactionRepository.findById(orderId);
            if (orderOpt.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Order not found"));
            }
            
            WalletTransaction orderTransaction = orderOpt.get();
            
            // Verify this order belongs to the user
            if (orderTransaction.getWallet() == null || 
                orderTransaction.getWallet().getUser() == null ||
                !orderTransaction.getWallet().getUser().getUserId().equals(user.getUserId())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Order does not belong to this user"));
            }
            
            // Check if order is already completed
            if (orderTransaction.getStatus() == TransactionStatus.SUCCESS) {
                return ResponseEntity.badRequest().body(Map.of("error", "Order payment already completed"));
            }
            
            // Check if order has expired
            long timeRemaining = orderExpiryService.getTimeRemaining(orderId);
            if (timeRemaining <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "Order has expired. Please create a new order."));
            }
            
            // Extract Razorpay payment details
            String razorpayPaymentId = paymentData.get("razorpay_payment_id").toString();
            String razorpayOrderId = paymentData.get("razorpay_order_id").toString();
            String razorpaySignature = paymentData.get("razorpay_signature").toString();
            
            // Create verification request
            com.example.demo.dto.PaymentVerificationRequest verificationRequest = 
                new com.example.demo.dto.PaymentVerificationRequest();
            verificationRequest.setRazorpayPaymentId(razorpayPaymentId);
            verificationRequest.setRazorpayOrderId(razorpayOrderId);
            verificationRequest.setRazorpaySignature(razorpaySignature);
            verificationRequest.setUserId(user.getUserId());
            
            // Verify payment with Razorpay
            com.example.demo.dto.PaymentVerificationResponse verificationResponse = 
                razorpayService.verifyPayment(verificationRequest);
            
            if (!verificationResponse.isSuccess()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Payment verification failed",
                    "message", verificationResponse.getMessage()
                ));
            }
            
            // Payment verified successfully - update order status
            orderTransaction.setStatus(TransactionStatus.SUCCESS);
            orderTransaction.setDeliveryStatus(DeliveryStatus.CONFIRMED); // Set delivery status to CONFIRMED after payment
            
            // Store Razorpay transaction details
            orderTransaction.setRazorpayOrderId(razorpayOrderId);
            orderTransaction.setRazorpayPaymentId(razorpayPaymentId);
            orderTransaction.setRazorpaySignature(razorpaySignature);
            
            orderTransaction.setRemark("MLM Activation Payment - ₹" + orderTransaction.getAmount() + " (Payment Completed via Razorpay)");
            walletTransactionRepository.save(orderTransaction);
            
            // Check if this is the user's FIRST order BEFORE changing isFirstOrder
            boolean isFirstOrder = user.getIsFirstOrder();
            
            // Activate the user (mark as paid activation)
            user.setHasPaidActivation(true);
            user.setIsFirstOrder(false);
            
            // Generate referral code if user doesn't have one
            if (user.getReferenceCode() == null || user.getReferenceCode().isEmpty()) {
                String referralCode = "REF" + user.getUserId() + System.currentTimeMillis() % 10000;
                user.setReferenceCode(referralCode);
                System.out.println("🎯 Generated referral code for user " + user.getUserId() + ": " + referralCode);
            }
            
            userRepository.save(user);
            
            // ✅ USER ACTIVATION COMPLETE - Now process commissions for referrer
            // 🎯 TRIGGER COMMISSION CALCULATION FOR REFERRER (ONLY FOR FIRST ORDER/ACTIVATION)
            // Only process commissions if this is the user's FIRST order (activation)
            // Subsequent product purchases should NOT generate commissions
            if (user.getReferredByUser() != null && isFirstOrder) {
                Users referrer = user.getReferredByUser();
                System.out.println("🎯 Processing commission for referrer (FIRST ORDER): " + referrer.getEmail() + " (ID: " + referrer.getUserId() + ")");
                
                try {
                    // Create a commission order for MLM calculation with proper ID
                    Order commissionOrder = new Order();
                    commissionOrder.setId(orderTransaction.getId()); // Use the actual order ID
                    commissionOrder.setUser(user);
                    commissionOrder.setTotalAmount(orderTransaction.getAmount()); // Use actual order amount
                    commissionOrder.setStatus(com.example.demo.entity.enums.OrderStatus.CONFIRMED);
                    
                    // Process MLM commissions
                    mlmCommissionService.calculateAndDistributeCommissions(user, commissionOrder);
                    System.out.println("✅ Commission processed for referrer: " + referrer.getEmail());
                    
                    // Update referrer's referral count
                    referrer.setReferralCount(referrer.getReferralCount() + 1);
                    userRepository.save(referrer);
                    System.out.println("✅ Referral count updated for: " + referrer.getEmail());

                    // 🚀 Auto progression for referrer using robust service
                    try {
                        advancedUserProgressService.checkAndUpdateUserProgress(referrer);
                        System.out.println("✅ Referrer progression auto-updated for: " + referrer.getEmail());
                    } catch (Exception ex) {
                        System.err.println("⚠️ Failed to auto-update referrer progression: " + ex.getMessage());
                    }
                    
                } catch (Exception e) {
                    System.err.println("❌ Error processing commission: " + e.getMessage());
                    e.printStackTrace();
                }
            } else if (user.getReferredByUser() == null) {
                System.out.println("⚠️ No referrer found for user: " + user.getEmail());
            } else {
                System.out.println("ℹ️ Skipping commission - this is NOT the first order (activation). User already activated.");
            }
            
            // Log activity
            activityLogService.logUserAction(
                user.getUserId(),
                "PAYMENT_VERIFIED",
                "PAYMENT",
                orderTransaction.getId(),
                String.format("Payment verified for order %d (₹%s) - User activated via Razorpay", orderId, orderTransaction.getAmount()),
                httpRequest
            );
            
            System.out.println("✅ Payment verified - User activated successfully");
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Payment verified successfully! MLM account activated.");
            response.put("orderId", orderTransaction.getId());
            response.put("orderNumber", "ORD" + orderTransaction.getId());
            response.put("totalAmount", orderTransaction.getAmount());
            response.put("status", "CONFIRMED");
            response.put("paymentStatus", "COMPLETED");
            response.put("deliveryStatus", "CONFIRMED");
            response.put("referralCode", user.getReferenceCode());
            response.put("activationStatus", "ACTIVATED");
            response.put("canRefer", true);
            response.put("paymentId", razorpayPaymentId);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error verifying payment: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to verify payment: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Complete order payment (Legacy)", description = "Complete payment for an order and activate user (without Razorpay)")
    @PostMapping("/{orderId}/complete-payment")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, Object>> completeOrderPayment(
            @PathVariable Long orderId,
            @RequestParam(required = false) Long userId,
            @RequestBody(required = false) Map<String, Object> requestBody,
            @AuthenticationPrincipal Users currentUser,
            HttpServletRequest httpRequest) {
        try {
            System.out.println("💳 Completing payment for order: " + orderId);
            
            // Get the user
            Users user = currentUser;
            if (user == null && userId != null) {
                Optional<Users> userOpt = userRepository.findById(userId);
                if (userOpt.isEmpty()) {
                    return ResponseEntity.badRequest().body(Map.of("error", "User not found"));
                }
                user = userOpt.get();
            }
            
            if (user == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "User authentication required"));
            }
            
            // Find the order transaction
            Optional<WalletTransaction> orderOpt = walletTransactionRepository.findById(orderId);
            if (orderOpt.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Order not found"));
            }
            
            WalletTransaction orderTransaction = orderOpt.get();
            
            // Verify this order belongs to the user
            if (orderTransaction.getWallet() == null || 
                orderTransaction.getWallet().getUser() == null ||
                !orderTransaction.getWallet().getUser().getUserId().equals(user.getUserId())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Order does not belong to this user"));
            }
            
            // Check if order is already completed
            if (orderTransaction.getStatus() == TransactionStatus.SUCCESS) {
                return ResponseEntity.badRequest().body(Map.of("error", "Order payment already completed"));
            }
            
            // Update order status to SUCCESS (payment completed)
            orderTransaction.setStatus(TransactionStatus.SUCCESS);
            orderTransaction.setDeliveryStatus(DeliveryStatus.CONFIRMED); // Set delivery status to CONFIRMED after payment
            orderTransaction.setRemark("MLM Activation Payment - ₹" + orderTransaction.getAmount() + " (Payment Completed)");
            
            // 🔧 FIX: Save Razorpay payment details to the transaction
            // Get Razorpay details from the request body if available
            if (requestBody != null && !requestBody.isEmpty()) {
                
                // Extract Razorpay details from request
                String razorpayOrderId = (String) requestBody.get("razorpay_order_id");
                String razorpayPaymentId = (String) requestBody.get("razorpay_payment_id");
                String razorpaySignature = (String) requestBody.get("razorpay_signature");
                
                if (razorpayOrderId != null && !razorpayOrderId.isEmpty()) {
                    orderTransaction.setRazorpayOrderId(razorpayOrderId);
                    System.out.println("✅ Saved Razorpay Order ID: " + razorpayOrderId);
                }
                
                if (razorpayPaymentId != null && !razorpayPaymentId.isEmpty()) {
                    orderTransaction.setRazorpayPaymentId(razorpayPaymentId);
                    System.out.println("✅ Saved Razorpay Payment ID: " + razorpayPaymentId);
                }
                
                if (razorpaySignature != null && !razorpaySignature.isEmpty()) {
                    orderTransaction.setRazorpaySignature(razorpaySignature);
                    System.out.println("✅ Saved Razorpay Signature: " + razorpaySignature.substring(0, Math.min(20, razorpaySignature.length())) + "...");
                }
            }
            
            walletTransactionRepository.save(orderTransaction);
            
            // Check if this is the user's FIRST order BEFORE changing isFirstOrder
            boolean isFirstOrder = user.getIsFirstOrder();
            
            // Activate the user (mark as paid activation)
            user.setHasPaidActivation(true);
            user.setIsFirstOrder(false);
            
            // Generate referral code if user doesn't have one
            if (user.getReferenceCode() == null || user.getReferenceCode().isEmpty()) {
                String referralCode = "REF" + user.getUserId() + System.currentTimeMillis() % 10000;
                user.setReferenceCode(referralCode);
                System.out.println("🎯 Generated referral code for user " + user.getUserId() + ": " + referralCode);
            }
            
            userRepository.save(user);
            
            // ✅ USER ACTIVATION COMPLETE - Now process commissions for referrer
            // 🎯 TRIGGER COMMISSION CALCULATION FOR REFERRER (ONLY FOR FIRST ORDER/ACTIVATION)
            // Only process commissions if this is the user's FIRST order (activation)
            // Subsequent product purchases should NOT generate commissions
            if (user.getReferredByUser() != null && isFirstOrder) {
                Users referrer = user.getReferredByUser();
                System.out.println("🎯 Processing commission for referrer (FIRST ORDER): " + referrer.getEmail() + " (ID: " + referrer.getUserId() + ")");
                
                try {
                    // Create a commission order for MLM calculation with proper ID
                    Order commissionOrder = new Order();
                    commissionOrder.setId(orderTransaction.getId()); // Use the actual order ID
                    commissionOrder.setUser(user);
                    commissionOrder.setTotalAmount(orderTransaction.getAmount()); // Use actual order amount
                    commissionOrder.setStatus(com.example.demo.entity.enums.OrderStatus.CONFIRMED);
                    
                    // Process MLM commissions
                    mlmCommissionService.calculateAndDistributeCommissions(user, commissionOrder);
                    System.out.println("✅ Commission processed for referrer: " + referrer.getEmail());
                    
                    // Update referrer's referral count
                    referrer.setReferralCount(referrer.getReferralCount() + 1);
                    userRepository.save(referrer);
                    System.out.println("✅ Referral count updated for: " + referrer.getEmail());

                    // 🚀 Auto progression for referrer using robust service
                    try {
                        advancedUserProgressService.checkAndUpdateUserProgress(referrer);
                        System.out.println("✅ Referrer progression auto-updated for: " + referrer.getEmail());
                    } catch (Exception ex) {
                        System.err.println("⚠️ Failed to auto-update referrer progression: " + ex.getMessage());
                    }
                    
                } catch (Exception e) {
                    System.err.println("❌ Error processing commission: " + e.getMessage());
                    e.printStackTrace();
                }
            } else if (user.getReferredByUser() == null) {
                System.out.println("⚠️ No referrer found for user: " + user.getEmail());
            } else {
                System.out.println("ℹ️ Skipping commission - this is NOT the first order (activation). User already activated.");
            }
            
            // Log activity
            activityLogService.logUserAction(
                user.getUserId(),
                "PAYMENT_COMPLETED",
                "PAYMENT",
                orderTransaction.getId(),
                String.format("Payment completed for order %d (₹%s) - User activated", orderId, orderTransaction.getAmount()),
                httpRequest
            );
            
            System.out.println("✅ Payment completed - User activated successfully");
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Payment completed successfully! MLM account activated.");
            response.put("orderId", orderTransaction.getId());
            response.put("orderNumber", "ORD" + orderTransaction.getId());
            response.put("totalAmount", orderTransaction.getAmount());
            response.put("status", "CONFIRMED");
            response.put("paymentStatus", "COMPLETED");
            response.put("referralCode", user.getReferenceCode());
            response.put("activationStatus", "ACTIVATED");
            response.put("canRefer", true);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error completing payment: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to complete payment: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Complete order payment with Razorpay details", description = "Complete payment for an order with Razorpay payment details")
    @PostMapping("/{orderId}/complete-razorpay-payment")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, Object>> completeRazorpayOrderPayment(
            @PathVariable Long orderId,
            @RequestBody Map<String, Object> razorpayDetails,
            @RequestParam(required = false) Long userId,
            @AuthenticationPrincipal Users currentUser,
            HttpServletRequest httpRequest) {
        try {
            System.out.println("💳 Completing Razorpay payment for order: " + orderId);
            System.out.println("🔍 Razorpay details received: " + razorpayDetails);
            
            // Get the user
            Users user = currentUser;
            if (user == null && userId != null) {
                Optional<Users> userOpt = userRepository.findById(userId);
                if (userOpt.isEmpty()) {
                    return ResponseEntity.badRequest().body(Map.of("error", "User not found"));
                }
                user = userOpt.get();
            }
            
            if (user == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "User authentication required"));
            }
            
            // Find the order transaction
            Optional<WalletTransaction> orderOpt = walletTransactionRepository.findById(orderId);
            if (orderOpt.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Order not found"));
            }
            
            WalletTransaction orderTransaction = orderOpt.get();
            
            // Verify this order belongs to the user
            if (orderTransaction.getWallet() == null || 
                orderTransaction.getWallet().getUser() == null ||
                !orderTransaction.getWallet().getUser().getUserId().equals(user.getUserId())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Order does not belong to this user"));
            }
            
            // Check if order is already completed
            if (orderTransaction.getStatus() == TransactionStatus.SUCCESS) {
                return ResponseEntity.badRequest().body(Map.of("error", "Order payment already completed"));
            }
            
            // Extract Razorpay details
            String razorpayOrderId = (String) razorpayDetails.get("razorpay_order_id");
            String razorpayPaymentId = (String) razorpayDetails.get("razorpay_payment_id");
            String razorpaySignature = (String) razorpayDetails.get("razorpay_signature");
            
            // Validate Razorpay details
            if (razorpayOrderId == null || razorpayPaymentId == null || razorpaySignature == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Missing Razorpay payment details"));
            }
            
            // Update order status to SUCCESS (payment completed)
            orderTransaction.setStatus(TransactionStatus.SUCCESS);
            orderTransaction.setDeliveryStatus(DeliveryStatus.CONFIRMED);
            orderTransaction.setRemark("MLM Activation Payment - ₹" + orderTransaction.getAmount() + " (Payment Completed)");
            
            // 🔧 FIX: Save Razorpay payment details to the transaction
            orderTransaction.setRazorpayOrderId(razorpayOrderId);
            orderTransaction.setRazorpayPaymentId(razorpayPaymentId);
            orderTransaction.setRazorpaySignature(razorpaySignature);
            
            System.out.println("✅ Saved Razorpay Order ID: " + razorpayOrderId);
            System.out.println("✅ Saved Razorpay Payment ID: " + razorpayPaymentId);
            System.out.println("✅ Saved Razorpay Signature: " + razorpaySignature.substring(0, Math.min(20, razorpaySignature.length())) + "...");
            
            walletTransactionRepository.save(orderTransaction);
            
            // Check if this is the user's FIRST order BEFORE changing isFirstOrder
            boolean isFirstOrder = user.getIsFirstOrder();
            
            // Activate the user (mark as paid activation)
            user.setHasPaidActivation(true);
            user.setIsFirstOrder(false);
            
            // Generate referral code if user doesn't have one
            if (user.getReferenceCode() == null || user.getReferenceCode().isEmpty()) {
                String referralCode = "REF" + user.getUserId() + System.currentTimeMillis() % 10000;
                user.setReferenceCode(referralCode);
                System.out.println("🎯 Generated referral code for user " + user.getUserId() + ": " + referralCode);
            }
            
            userRepository.save(user);
            
            // ✅ USER ACTIVATION COMPLETE - Now process commissions for referrer
            // Process commissions for referrer (if applicable)
            if (user.getReferredByUser() != null && isFirstOrder) {
                Users referrer = user.getReferredByUser();
                System.out.println("🎯 Processing commission for referrer (FIRST ORDER): " + referrer.getEmail());
                
                try {
                    Order commissionOrder = new Order();
                    commissionOrder.setId(orderTransaction.getId());
                    commissionOrder.setUser(user);
                    commissionOrder.setTotalAmount(orderTransaction.getAmount());
                    commissionOrder.setStatus(com.example.demo.entity.enums.OrderStatus.CONFIRMED);
                    
                    mlmCommissionService.calculateAndDistributeCommissions(user, commissionOrder);
                    System.out.println("✅ Commission processed for referrer: " + referrer.getEmail());
                    
                    referrer.setReferralCount(referrer.getReferralCount() + 1);
                    userRepository.save(referrer);
                    
                    // Auto progression for referrer
                    try {
                        advancedUserProgressService.checkAndUpdateUserProgress(referrer);
                        System.out.println("✅ Referrer progression auto-updated for: " + referrer.getEmail());
                    } catch (Exception ex) {
                        System.err.println("⚠️ Failed to auto-update referrer progression: " + ex.getMessage());
                    }
                    
                } catch (Exception e) {
                    System.err.println("❌ Error processing commission: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            
            // Log activity
            activityLogService.logUserAction(
                user.getUserId(),
                "RAZORPAY_PAYMENT_COMPLETED",
                "PAYMENT",
                orderTransaction.getId(),
                String.format("Razorpay payment completed for order %d (₹%s) - Payment ID: %s", orderId, orderTransaction.getAmount(), razorpayPaymentId),
                httpRequest
            );
            
            System.out.println("✅ Razorpay payment completed - User activated successfully");
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Payment completed successfully! MLM account activated.");
            response.put("orderId", orderTransaction.getId());
            response.put("orderNumber", "ORD" + orderTransaction.getId());
            response.put("totalAmount", orderTransaction.getAmount());
            response.put("status", "CONFIRMED");
            response.put("paymentStatus", "COMPLETED");
            response.put("referralCode", user.getReferenceCode());
            response.put("activationStatus", "ACTIVATED");
            response.put("canRefer", true);
            
            // Include Razorpay details in response
            Map<String, Object> paymentDetails = new HashMap<>();
            paymentDetails.put("paymentMethod", "RAZORPAY");
            paymentDetails.put("razorpayOrderId", razorpayOrderId);
            paymentDetails.put("razorpayPaymentId", razorpayPaymentId);
            response.put("paymentDetails", paymentDetails);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error completing Razorpay payment: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to complete Razorpay payment: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get order status and time remaining", description = "Check order status and time remaining before expiry")
    @GetMapping("/{orderId}/status")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, Object>> getOrderStatus(
            @PathVariable Long orderId,
            @RequestParam(required = false) Long userId,
            @AuthenticationPrincipal Users currentUser) {
        try {
            System.out.println("🔍 Checking status for order: " + orderId);
            
            // Get the user
            Users user = currentUser;
            if (user == null && userId != null) {
                Optional<Users> userOpt = userRepository.findById(userId);
                if (userOpt.isEmpty()) {
                    return ResponseEntity.badRequest().body(Map.of("error", "User not found"));
                }
                user = userOpt.get();
            }
            
            if (user == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "User authentication required"));
            }
            
            // Find the order transaction
            Optional<WalletTransaction> orderOpt = walletTransactionRepository.findById(orderId);
            if (orderOpt.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Order not found"));
            }
            
            WalletTransaction orderTransaction = orderOpt.get();
            
            // Verify this order belongs to the user
            if (orderTransaction.getWallet() == null || 
                orderTransaction.getWallet().getUser() == null ||
                !orderTransaction.getWallet().getUser().getUserId().equals(user.getUserId())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Order does not belong to this user"));
            }
            
            // Get time remaining
            long timeRemaining = orderExpiryService.getTimeRemaining(orderId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("orderId", orderTransaction.getId());
            response.put("orderNumber", "ORD" + orderTransaction.getId());
            response.put("status", orderTransaction.getStatus());
            response.put("amount", orderTransaction.getAmount());
            response.put("createdAt", orderTransaction.getCreatedAt());
            response.put("timeRemainingMinutes", timeRemaining);
            response.put("isExpired", timeRemaining <= 0);
            if (orderTransaction.getCreatedAt() != null) {
                LocalDateTime expiresAt = orderTransaction.getCreatedAt().toLocalDateTime().plusMinutes(30);
                response.put("expiresAt", expiresAt);
            } else {
                response.put("expiresAt", null);
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error checking order status: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to check order status: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get order statistics", description = "Get order statistics for dashboard")
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getOrderStatistics() {
        try {
            System.out.println("📊 Fetching order statistics...");
            
            List<WalletTransaction> allOrderPayments = walletTransactionRepository.findAll().stream()
                .filter(t -> t.getType() == TransactionType.ORDER_PAYMENT)
                .toList();
            
            long totalOrders = allOrderPayments.size();
            long pendingOrders = allOrderPayments.stream()
                .filter(o -> TransactionStatus.PENDING.equals(o.getStatus()))
                .count();
            long confirmedOrders = allOrderPayments.stream()
                .filter(o -> TransactionStatus.SUCCESS.equals(o.getStatus()))
                .count();
            long failedOrders = allOrderPayments.stream()
                .filter(o -> TransactionStatus.FAILED.equals(o.getStatus()))
                .count();
            
            BigDecimal totalRevenue = allOrderPayments.stream()
                .filter(o -> TransactionStatus.SUCCESS.equals(o.getStatus()))
                .map(WalletTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal pendingRevenue = allOrderPayments.stream()
                .filter(o -> TransactionStatus.PENDING.equals(o.getStatus()))
                .map(WalletTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalOrders", totalOrders);
            stats.put("pendingOrders", pendingOrders);
            stats.put("confirmedOrders", confirmedOrders);
            stats.put("failedOrders", failedOrders);
            stats.put("totalRevenue", totalRevenue);
            stats.put("pendingRevenue", pendingRevenue);
            
            System.out.println("✅ Order statistics calculated");
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching order statistics: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch order statistics: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get user orders", description = "Get all orders for a specific user")
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getUserOrders(
            @PathVariable Long userId,
            @AuthenticationPrincipal Users currentUser,
            HttpServletRequest httpRequest) {
        try {
            System.out.println("🔍 Fetching orders for user: " + userId);
            
            // Manual user extraction from JWT token as fallback
            Users authenticatedUser = currentUser;
            if (authenticatedUser == null) {
                System.err.println("❌ Authentication failed: currentUser is null");
                System.err.println("❌ Request headers: " + httpRequest.getHeader("Authorization"));
                System.err.println("❌ Request path: " + httpRequest.getRequestURI());
                
                // Try to extract user manually from JWT token
                String authHeader = httpRequest.getHeader("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    try {
                        Map<String, Object> claims = jwtService.decodeToken(token);
                        String email = (String) claims.get("email");
                        if (email != null) {
                            Optional<Users> userOpt = userRepository.findByEmail(email);
                            if (userOpt.isPresent()) {
                                authenticatedUser = userOpt.get();
                                System.out.println("✅ Manually extracted user from JWT: " + authenticatedUser.getEmail());
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("❌ Failed to extract user from JWT: " + e.getMessage());
                    }
                }
                
                if (authenticatedUser == null) {
                    return ResponseEntity.status(401).body(Map.of("error", "Authentication failed: User not authenticated"));
                }
            }
            
            // Check if user is accessing their own data or is admin
            if (!authenticatedUser.getUserId().equals(userId) && !authenticatedUser.getRole().toString().equals("ADMIN")) {
                return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
            }
            
            // Get all order payments for this user
            List<WalletTransaction> userOrderPayments = walletTransactionRepository.findAll().stream()
                .filter(t -> t.getType() == TransactionType.ORDER_PAYMENT)
                .filter(t -> t.getWallet() != null && t.getWallet().getUser() != null && 
                           t.getWallet().getUser().getUserId().equals(userId))
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt())) // Sort by date descending
                .toList();
            
            // Convert to response format
            List<Map<String, Object>> orderList = new ArrayList<>();
            for (WalletTransaction orderPayment : userOrderPayments) {
                Map<String, Object> orderData = new HashMap<>();
                orderData.put("id", orderPayment.getId());
                orderData.put("orderNumber", "ORD" + orderPayment.getId());
                orderData.put("totalAmount", orderPayment.getAmount());
                orderData.put("status", orderPayment.getStatus());
                orderData.put("paymentStatus", orderPayment.getStatus());
                orderData.put("deliveryStatus", orderPayment.getDeliveryStatus() != null ? 
                    orderPayment.getDeliveryStatus().toString() : "PENDING");
                orderData.put("createdAt", orderPayment.getCreatedAt());
                orderData.put("description", orderPayment.getRemark());
                
                // Shipping details
                orderData.put("shippingName", orderPayment.getShippingName());
                orderData.put("shippingPhone", orderPayment.getShippingPhone());
                orderData.put("shippingAddress", orderPayment.getShippingAddress());
                orderData.put("shippingCity", orderPayment.getShippingCity());
                orderData.put("shippingState", orderPayment.getShippingState());
                orderData.put("shippingPincode", orderPayment.getShippingPincode());
                
                // Razorpay details
                orderData.put("razorpayOrderId", orderPayment.getRazorpayOrderId());
                orderData.put("razorpayPaymentId", orderPayment.getRazorpayPaymentId());
                orderData.put("razorpaySignature", orderPayment.getRazorpaySignature());
                
                orderList.add(orderData);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Orders retrieved successfully");
            response.put("data", Map.of("orders", orderList, "total", orderList.size()));
            
            System.out.println("✅ Retrieved " + orderList.size() + " orders for user: " + userId);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching user orders: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch user orders: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Update order delivery status", description = "Update the delivery status of an order (Admin only)")
    @PutMapping("/{orderId}/delivery-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateDeliveryStatus(
            @PathVariable Long orderId,
            @RequestBody Map<String, Object> updateRequest) {
        try {
            System.out.println("🚚 Updating delivery status for order ID: " + orderId);
            
            // Find the order transaction
            Optional<WalletTransaction> orderOpt = walletTransactionRepository.findById(orderId);
            if (orderOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            WalletTransaction orderTransaction = orderOpt.get();
            
            // Verify this is an ORDER_PAYMENT type
            if (orderTransaction.getType() != TransactionType.ORDER_PAYMENT) {
                return ResponseEntity.badRequest().body(Map.of("error", "This transaction is not an order payment"));
            }
            
            // Update delivery status if provided
            if (updateRequest.containsKey("deliveryStatus")) {
                String newDeliveryStatus = updateRequest.get("deliveryStatus").toString();
                
                DeliveryStatus deliveryStatus;
                try {
                    deliveryStatus = DeliveryStatus.valueOf(newDeliveryStatus.toUpperCase());
                } catch (IllegalArgumentException e) {
                    return ResponseEntity.badRequest().body(Map.of(
                        "error", "Invalid delivery status",
                        "validStatuses", Arrays.toString(DeliveryStatus.values())
                    ));
                }
                
                orderTransaction.setDeliveryStatus(deliveryStatus);
                walletTransactionRepository.save(orderTransaction);
                System.out.println("✅ Order " + orderId + " delivery status updated to: " + deliveryStatus);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", orderTransaction.getId());
            response.put("orderNumber", "ORD" + orderTransaction.getId());
            response.put("deliveryStatus", orderTransaction.getDeliveryStatus());
            response.put("paymentStatus", orderTransaction.getStatus());
            response.put("message", "Delivery status updated successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error updating delivery status: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to update delivery status: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Update order status (Legacy)", description = "Update the status of an order")
    @PutMapping("/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestBody Map<String, Object> updateRequest) {
        try {
            System.out.println("🔄 Updating order status for order ID: " + orderId);
            
            // Find the order transaction
            Optional<WalletTransaction> orderOpt = walletTransactionRepository.findById(orderId);
            if (orderOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            WalletTransaction orderTransaction = orderOpt.get();
            
            // Update status if provided
            if (updateRequest.containsKey("status")) {
                String newStatus = updateRequest.get("status").toString();
                
                // Map order statuses to transaction statuses
                TransactionStatus transactionStatus;
                switch (newStatus.toLowerCase()) {
                    case "pending":
                        transactionStatus = TransactionStatus.PENDING;
                        break;
                    case "processing":
                    case "shipped":
                    case "delivered":
                        transactionStatus = TransactionStatus.SUCCESS;
                        break;
                    case "cancelled":
                        transactionStatus = TransactionStatus.FAILED;
                        break;
                    default:
                        transactionStatus = TransactionStatus.PENDING;
                        break;
                }
                
                orderTransaction.setStatus(transactionStatus);
                walletTransactionRepository.save(orderTransaction);
                System.out.println("✅ Order " + orderId + " status updated to: " + newStatus + " (mapped to " + transactionStatus + ")");
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", orderTransaction.getId());
            response.put("status", orderTransaction.getStatus());
            response.put("message", "Order status updated successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error updating order status: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to update order status: " + e.getMessage()));
        }
    }
}
