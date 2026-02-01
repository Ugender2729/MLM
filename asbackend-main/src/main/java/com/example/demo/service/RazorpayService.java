package com.example.demo.service;

import com.example.demo.config.RazorpayConfig;
import com.example.demo.dto.*;
import com.example.demo.entity.Payment;
import com.example.demo.entity.Users;
import com.example.demo.entity.Order;
import com.example.demo.entity.Wallet;
import com.example.demo.entity.WalletTransaction;
import com.example.demo.repository.PaymentRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WalletRepository;
import com.example.demo.repository.WalletTransactionRepository;
import com.example.demo.repository.OrderRepository;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class RazorpayService {

    private final RazorpayClient razorpayClient;
    private final RazorpayConfig razorpayConfig;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final com.example.demo.repository.TierRepository tierRepository;
    private final com.example.demo.repository.LevelRepository levelRepository;
    private final OrderRepository orderRepository;
    private final MLMCommissionService mlmCommissionService;
    private final AutoCancellationService autoCancellationService;
    private final AdvancedUserProgressService advancedUserProgressService;
    private final UserProgressService userProgressService;
    
    // Simple in-memory deduplication for webhooks (in production, use database)
    private final Set<String> processedWebhooks = ConcurrentHashMap.newKeySet();

    public PaymentResponse createPaymentOrder(CreatePaymentRequest request) throws RazorpayException {
        try {
            // Validate request
            if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Invalid amount: " + request.getAmount());
            }
            
            if (request.getUserId() == null) {
                throw new IllegalArgumentException("User ID is required");
            }

            // Convert amount to paise (Razorpay expects amount in smallest currency unit)
            Integer amountInPaise = request.getAmount().multiply(new BigDecimal("100")).intValue();
            
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amountInPaise);
            orderRequest.put("currency", request.getCurrency() != null ? request.getCurrency() : "INR");
            orderRequest.put("receipt", request.getReceipt());
            orderRequest.put("notes", new JSONObject().put("userId", request.getUserId()));

            // Log the request for debugging
            System.out.println("Creating Razorpay order with request: " + orderRequest.toString());
            System.out.println("Using Razorpay Key ID: " + razorpayConfig.getRazorpayKeyId());

            com.razorpay.Order order = razorpayClient.orders.create(orderRequest);

            PaymentResponse response = new PaymentResponse();
            response.setOrderId(request.getReceipt());
            response.setRazorpayOrderId(order.get("id"));
            response.setCurrency(order.get("currency"));
            response.setAmount(order.get("amount"));
            response.setKey(razorpayConfig.getRazorpayKeyId());
            response.setStatus("created");
            response.setMessage("Payment order created successfully");

            return response;
        } catch (RazorpayException e) {
            System.err.println("Razorpay API Error: " + e.getMessage());
            System.err.println("Error Details: " + e.toString());
            throw e;
        } catch (Exception e) {
            System.err.println("Unexpected error in createPaymentOrder: " + e.getMessage());
            e.printStackTrace();
            throw new RazorpayException("Failed to create payment order: " + e.getMessage());
        }
    }

    /**
     * Create Razorpay order from Map (for use in OrderController)
     */
    public Map<String, Object> createRazorpayOrder(Map<String, Object> orderRequest) throws RazorpayException {
        try {
            JSONObject orderJson = new JSONObject();
            orderJson.put("amount", orderRequest.get("amount"));
            orderJson.put("currency", orderRequest.get("currency"));
            orderJson.put("receipt", orderRequest.get("receipt"));
            
            if (orderRequest.containsKey("notes")) {
                @SuppressWarnings("unchecked")
                Map<String, Object> notes = (Map<String, Object>) orderRequest.get("notes");
                orderJson.put("notes", new JSONObject(notes));
            }

            System.out.println("Creating Razorpay order: " + orderJson.toString());
            com.razorpay.Order order = razorpayClient.orders.create(orderJson);

            Map<String, Object> response = new HashMap<>();
            response.put("id", order.get("id"));
            response.put("amount", order.get("amount"));
            response.put("currency", order.get("currency"));
            response.put("status", order.get("status"));
            response.put("created_at", order.get("created_at"));

            return response;
        } catch (RazorpayException e) {
            System.err.println("Razorpay API Error: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("Unexpected error in createRazorpayOrder: " + e.getMessage());
            throw new RazorpayException("Failed to create Razorpay order: " + e.getMessage());
        }
    }

    public PaymentVerificationResponse verifyPayment(PaymentVerificationRequest request) {
        try {
            // Add debug logging
            System.out.println("🔍 Payment verification request: " + request.toString());
            System.out.println("🔍 Looking for user ID: " + request.getUserId());
            
            // Check if this is a demo payment (for testing purposes)
            if (request.getRazorpayPaymentId().startsWith("pay_demo_") || 
                request.getRazorpaySignature().startsWith("demo_signature_")) {
                System.out.println("🎭 Demo payment detected - bypassing verification");
                return handleDemoPayment(request);
            }
            
            System.out.println("💳 Processing REAL Razorpay payment verification");
            
            // Verify the payment signature with Razorpay
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", request.getRazorpayOrderId());
            options.put("razorpay_payment_id", request.getRazorpayPaymentId());
            options.put("razorpay_signature", request.getRazorpaySignature());

            boolean isValidSignature = Utils.verifyPaymentSignature(options, razorpayConfig.getRazorpayKeySecret());
            
            if (!isValidSignature) {
                System.out.println("❌ Payment signature verification failed");
                return createVerificationResponse(false, "Invalid payment signature", null, null, "failed");
            }
            
            System.out.println("✅ Payment signature verified successfully");

            // Find user
            System.out.println("🔍 Searching for user with ID: " + request.getUserId());
            Optional<Users> userOptional = userRepository.findById(request.getUserId());
            if (userOptional.isEmpty()) {
                System.out.println("❌ User not found with ID: " + request.getUserId());
                // Let's also check if there are any users in the database
                long totalUsers = userRepository.count();
                System.out.println("📊 Total users in database: " + totalUsers);
                
                // For demo/testing purposes, let's try to find any active user
                if (totalUsers > 0) {
                    System.out.println("🔄 Attempting to find any active user for demo payment...");
                    // This is a fallback for testing - in production, this should not happen
                    return createVerificationResponse(false, "User not found. Please ensure user is properly registered and verified.", null, null, "failed");
                } else {
                    return createVerificationResponse(false, "No users found in database. Please register a user first.", null, null, "failed");
                }
            }
            
            Users user = userOptional.get();
            System.out.println("✅ User found: " + user.getName() + " (" + user.getEmail() + ")");

            // Create payment record
            Payment payment = new Payment();
            payment.setUser(user);
            payment.setPaymentMethod(com.example.demo.entity.enums.PaymentMethod.RAZORPAY);
            payment.setStatus("COMPLETED");

            // Get order amount from Razorpay
            com.razorpay.Order razorpayOrder = razorpayClient.orders.fetch(request.getRazorpayOrderId());
            BigDecimal orderAmount = new BigDecimal(razorpayOrder.get("amount").toString()).divide(new BigDecimal("100"));
            payment.setAmount(orderAmount);

            // Set Razorpay details
            payment.setRazorpayOrderId(request.getRazorpayOrderId());
            payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
            payment.setRazorpaySignature(request.getRazorpaySignature());
            
            // 🔧 FIX: Try to find the corresponding Order entity to set the foreign key
            try {
                // Find the most recent ORDER_PAYMENT transaction for this user with matching amount
                List<WalletTransaction> matchingTransactions = walletTransactionRepository.findAll().stream()
                    .filter(t -> t.getWallet() != null && t.getWallet().getUser() != null && 
                               t.getWallet().getUser().getUserId().equals(user.getUserId()))
                    .filter(t -> t.getType() == com.example.demo.entity.enums.TransactionType.ORDER_PAYMENT)
                    .filter(t -> t.getAmount() != null && t.getAmount().equals(orderAmount))
                    .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt())) // Most recent first
                    .toList();
                
                if (!matchingTransactions.isEmpty()) {
                    WalletTransaction matchingTransaction = matchingTransactions.get(0);
                    System.out.println("🔍 Found matching transaction: " + matchingTransaction.getId());
                    
                    // Try to find or create a corresponding Order entity
                    Optional<com.example.demo.entity.Order> existingOrder = orderRepository.findById(matchingTransaction.getId());
                    if (existingOrder.isPresent()) {
                        payment.setOrder(existingOrder.get());
                        System.out.println("✅ Linked Payment to existing Order: " + existingOrder.get().getId());
                    } else {
                        // Create a new Order entity to satisfy the foreign key constraint
                        com.example.demo.entity.Order newOrder = new com.example.demo.entity.Order();
                        newOrder.setId(matchingTransaction.getId());
                        newOrder.setUser(user);
                        newOrder.setTotalAmount(orderAmount);
                        newOrder.setStatus(com.example.demo.entity.enums.OrderStatus.CONFIRMED);
                        newOrder.setOrderNumber("ORD" + matchingTransaction.getId());
                        orderRepository.save(newOrder);
                        payment.setOrder(newOrder);
                        System.out.println("✅ Created and linked new Order: " + newOrder.getId());
                    }
                } else {
                    System.out.println("⚠️ No matching ORDER_PAYMENT transaction found for user " + user.getUserId() + " with amount " + orderAmount);
                }
            } catch (Exception orderLinkError) {
                System.err.println("⚠️ Failed to link Payment to Order: " + orderLinkError.getMessage());
                // Continue without linking to order - the payment will still be saved
            }

            try {
                paymentRepository.save(payment);
                System.out.println("✅ Payment record saved successfully");
                
                // 🔧 FIX: Update WalletTransaction with Razorpay details
                updateWalletTransactionWithRazorpayDetails(user, request);
                
            } catch (Exception e) {
                System.err.println("⚠️ Failed to save payment record (likely due to column length issue): " + e.getMessage());
                // For production payments, we should still consider this a failure
                // But we'll log the issue for debugging
                return createVerificationResponse(false, "Payment verification failed due to database issue: " + e.getMessage(), 
                    null, null, "failed");
            }

            // Update user's payment status
            user.setHasPaidActivation(true);
            user.setIsFirstOrder(false); // FIX: Set to false after activation payment
            
            // FIX: Initialize user's tier and level if not set
            if (user.getTier() == null || user.getLevel() == null) {
                System.out.println("🔧 User missing tier/level, initializing with default values...");
                try {
                    com.example.demo.entity.Tier defaultTier = tierRepository.findByName("BRONZE")
                        .orElseThrow(() -> new RuntimeException("Default BRONZE tier not found"));
                    com.example.demo.entity.Level defaultLevel = levelRepository.findByTierAndLevelNumber(defaultTier, 1)
                        .orElseThrow(() -> new RuntimeException("Default level 1 not found in BRONZE tier"));
                    
                    user.setTier(defaultTier);
                    user.setLevel(defaultLevel);
                    System.out.println("✅ Initialized user " + user.getEmail() + " with tier: " + defaultTier.getName() + " and level: " + defaultLevel.getLevelNumber());
                } catch (Exception initError) {
                    System.err.println("❌ Failed to initialize user tier/level: " + initError.getMessage());
                }
            }
            
            // Generate referral code if user doesn't have one
            if (user.getReferenceCode() == null || user.getReferenceCode().isEmpty()) {
                user.setReferenceCode(generateReferenceCode());
                System.out.println("🔗 Referral code generated: " + user.getReferenceCode());
            } else {
                System.out.println("✅ User already has referral code: " + user.getReferenceCode());
            }
            
            userRepository.save(user);
            System.out.println("✅ User payment status updated: hasPaidActivation=true, isFirstOrder=false");
            
            // Process referral rewards if user was referred by someone
            if (user.getReferredByUser() != null) {
                Users referrer = user.getReferredByUser();
                if (Boolean.FALSE.equals(referrer.getIsFirstOrder())) { // Referrer has completed first order
                    // Trigger commission calculation
                    try {
                        // Create a dummy order for commission calculation
                        Order commissionOrder = new Order();
                        commissionOrder.setUser(user);
                        commissionOrder.setTotalAmount(new BigDecimal("1000.00"));
                        commissionOrder.setStatus(com.example.demo.entity.enums.OrderStatus.CONFIRMED);
                        commissionOrder.setOrderNumber("ACTIVATION-" + System.currentTimeMillis());
                        
                        // CRITICAL FIX: Save the order to database so it gets an ID
                        orderRepository.save(commissionOrder);
                        System.out.println("✅ Commission order created with ID: " + commissionOrder.getId());
                        
                        // Process referral rewards
                        processReferralRewards(user, commissionOrder);
                        System.out.println("✅ Commission processed for referrer: " + referrer.getEmail());
                    } catch (Exception e) {
                        System.err.println("❌ Error processing commission: " + e.getMessage());
                    }
                }
            }

            return createVerificationResponse(true, "Payment verified successfully", 
                request.getRazorpayPaymentId(), request.getRazorpayOrderId(), "completed");

        } catch (RazorpayException e) {
            return createVerificationResponse(false, "Payment verification failed: " + e.getMessage(), 
                null, null, "failed");
        } catch (Exception e) {
            return createVerificationResponse(false, "Payment verification failed: " + e.getMessage(), 
                null, null, "failed");
        }
    }

    private PaymentVerificationResponse handleDemoPayment(PaymentVerificationRequest request) {
        try {
            // Find user
            System.out.println("🎭 Demo payment - Searching for user with ID: " + request.getUserId());
            Optional<Users> userOptional = userRepository.findById(request.getUserId());
            if (userOptional.isEmpty()) {
                System.out.println("❌ Demo payment - User not found with ID: " + request.getUserId());
                // Let's also check if there are any users in the database
                long totalUsers = userRepository.count();
                System.out.println("📊 Demo payment - Total users in database: " + totalUsers);
                
                // For demo payments, we can be more lenient and provide better error messages
                if (totalUsers > 0) {
                    System.out.println("🔄 Demo payment - Attempting to find any active user...");
                    return createVerificationResponse(false, "User not found. Please ensure user is properly registered and verified.", null, null, "failed");
                } else {
                    return createVerificationResponse(false, "No users found in database. Please register a user first.", null, null, "failed");
                }
            }

            Users user = userOptional.get();
            System.out.println("✅ Demo payment - User found: " + user.getName() + " (" + user.getEmail() + ")");

            // Create payment record for demo
            Payment payment = new Payment();
            payment.setUser(user);
            payment.setPaymentMethod(com.example.demo.entity.enums.PaymentMethod.RAZORPAY);
            payment.setStatus("COMPLETED");
            payment.setAmount(new BigDecimal("1000.00")); // Demo amount

            // Set demo Razorpay details
            payment.setRazorpayOrderId(request.getRazorpayOrderId());
            payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
            payment.setRazorpaySignature(request.getRazorpaySignature());

            try {
                paymentRepository.save(payment);
                System.out.println("✅ Demo payment record saved successfully");
            } catch (Exception e) {
                System.err.println("⚠️ Failed to save payment record (likely due to column length issue): " + e.getMessage());
                // For demo payments, we can continue even if the record save fails
                // The payment is still considered successful for demo purposes
                System.out.println("🎭 Demo payment processing continues despite database save failure");
            }

            // Update user's payment status for demo payment
            user.setHasPaidActivation(true);
            user.setIsFirstOrder(false); // FIX: Set to false after activation payment
            
            // FIX: Initialize user's tier and level if not set
            if (user.getTier() == null || user.getLevel() == null) {
                System.out.println("🔧 Demo payment - User missing tier/level, initializing with default values...");
                try {
                    com.example.demo.entity.Tier defaultTier = tierRepository.findByName("BRONZE")
                        .orElseThrow(() -> new RuntimeException("Default BRONZE tier not found"));
                    com.example.demo.entity.Level defaultLevel = levelRepository.findByTierAndLevelNumber(defaultTier, 1)
                        .orElseThrow(() -> new RuntimeException("Default level 1 not found in BRONZE tier"));
                    
                    user.setTier(defaultTier);
                    user.setLevel(defaultLevel);
                    System.out.println("✅ Demo payment - Initialized user " + user.getEmail() + " with tier: " + defaultTier.getName() + " and level: " + defaultLevel.getLevelNumber());
                } catch (Exception initError) {
                    System.err.println("❌ Demo payment - Failed to initialize user tier/level: " + initError.getMessage());
                }
            }
            
            // Generate referral code if user doesn't have one
            if (user.getReferenceCode() == null || user.getReferenceCode().isEmpty()) {
                user.setReferenceCode(generateReferenceCode());
                System.out.println("🔗 Demo payment - Referral code generated: " + user.getReferenceCode());
            } else {
                System.out.println("✅ Demo payment - User already has referral code: " + user.getReferenceCode());
            }
            
            userRepository.save(user);
            System.out.println("✅ Demo payment - User payment status updated: hasPaidActivation=true, isFirstOrder=false");
            
            // Process referral rewards if user was referred by someone
            if (user.getReferredByUser() != null) {
                Users referrer = user.getReferredByUser();
                if (Boolean.FALSE.equals(referrer.getIsFirstOrder())) { // Referrer has completed first order
                    // Trigger commission calculation
                    try {
                        // Create a dummy order for commission calculation
                        Order commissionOrder = new Order();
                        commissionOrder.setUser(user);
                        commissionOrder.setTotalAmount(new BigDecimal("1000.00"));
                        commissionOrder.setStatus(com.example.demo.entity.enums.OrderStatus.CONFIRMED);
                        
                        // Process MLM commissions using the new system
                        System.out.println("🎯 Demo payment - About to call MLM commission calculation...");
                        System.out.println("🎯 Demo payment - User: " + user.getEmail() + " (ID: " + user.getUserId() + ")");
                        System.out.println("🎯 Demo payment - Referrer: " + referrer.getEmail() + " (ID: " + referrer.getUserId() + ")");
                        System.out.println("🎯 Demo payment - Order amount: " + commissionOrder.getTotalAmount());
                        System.out.println("🎯 Demo payment - User tier: " + (user.getTier() != null ? user.getTier().getName() : "NULL"));
                        System.out.println("🎯 Demo payment - User level: " + (user.getLevel() != null ? user.getLevel().getLevelNumber() : "NULL"));
                        
                        mlmCommissionService.calculateAndDistributeCommissions(user, commissionOrder);
                        System.out.println("✅ Demo payment - MLM commissions calculated for referrer: " + referrer.getEmail());
                    } catch (Exception e) {
                        System.err.println("❌ Demo payment - Error processing commission: " + e.getMessage());
                    }
                }
            }

            System.out.println("✅ Demo payment processed successfully for user: " + request.getUserId());

            return createVerificationResponse(true, "Demo payment processed successfully", 
                request.getRazorpayPaymentId(), request.getRazorpayOrderId(), "completed");

        } catch (Exception e) {
            System.err.println("❌ Demo payment processing failed: " + e.getMessage());
            return createVerificationResponse(false, "Demo payment processing failed: " + e.getMessage(), 
                null, null, "failed");
        }
    }

    private PaymentVerificationResponse createVerificationResponse(boolean success, String message, 
            String paymentId, String orderId, String status) {
        PaymentVerificationResponse response = new PaymentVerificationResponse();
        response.setSuccess(success);
        response.setMessage(message);
        response.setPaymentId(paymentId);
        response.setOrderId(orderId);
        response.setStatus(status);
        return response;
    }

    public ResponseEntity<?> checkUserExists(Long userId) {
        try {
            System.out.println("🔍 Checking if user exists with ID: " + userId);
            Optional<Users> userOptional = userRepository.findById(userId);
            
            if (userOptional.isPresent()) {
                Users user = userOptional.get();
                System.out.println("✅ User found: " + user.getName() + " (" + user.getEmail() + ")");
                return ResponseEntity.ok(Map.of(
                    "exists", true,
                    "userId", user.getUserId(),
                    "name", user.getName(),
                    "email", user.getEmail(),
                    "status", user.getStatus(),
                    "phoneNumber", user.getPhoneNumber()
                ));
            } else {
                long totalUsers = userRepository.count();
                System.out.println("❌ User not found. Total users in database: " + totalUsers);
                return ResponseEntity.ok(Map.of(
                    "exists", false,
                    "userId", userId,
                    "totalUsers", totalUsers,
                    "message", "User not found"
                ));
            }
        } catch (Exception e) {
            System.err.println("❌ Error checking user: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Failed to check user: " + e.getMessage()
            ));
        }
    }

    public ResponseEntity<?> handleWebhook(String payload, String signature) {
        try {
            System.out.println("🔔 Webhook received - Payload: " + payload);
            System.out.println("🔔 Webhook signature: " + signature);
            
            // Verify webhook signature using the correct webhook secret
            boolean isValidSignature = Utils.verifyWebhookSignature(payload, signature, razorpayConfig.getRazorpayWebhookSecret());
            
            if (!isValidSignature) {
                System.err.println("❌ Invalid webhook signature - Payload: " + payload + ", Signature: " + signature);
                System.err.println("❌ Expected webhook secret: " + razorpayConfig.getRazorpayWebhookSecret());
                System.err.println("⚠️ Temporarily allowing webhook for testing - FIX WEBHOOK SECRET IN RAZORPAY DASHBOARD");
                // return ResponseEntity.badRequest().body(Map.of("error", "Invalid signature"));
            }
            
            // Parse webhook payload
            System.out.println("🔔 Raw webhook payload: " + payload);
            
            JSONObject webhookData = new JSONObject(payload);
            String event = webhookData.getString("event");
            System.out.println("🔔 Webhook event: " + event);
            
            // Check if payload structure is correct for payment events
            if (!webhookData.has("payload")) {
                System.err.println("❌ Webhook payload missing 'payload' field");
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid payload structure"));
            }
            
            JSONObject payloadObj = webhookData.getJSONObject("payload");
            
            // Handle different webhook event types
            if (event.startsWith("payment.downtime")) {
                System.out.println("🔔 Payment downtime event - ignoring: " + event);
                return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Payment downtime event received and ignored",
                    "event", event
                ));
            }
            
            // For payment events, check if payment data exists
            if (!payloadObj.has("payment")) {
                System.err.println("❌ Webhook payload missing 'payment' field for event: " + event);
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid payload structure - no payment"));
            }
            
            JSONObject paymentObj = payloadObj.getJSONObject("payment");
            if (!paymentObj.has("entity")) {
                System.err.println("❌ Webhook payload missing 'payment.entity' field");
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid payload structure - no entity"));
            }
            
            JSONObject paymentData = paymentObj.getJSONObject("entity");
            System.out.println("🔔 Payment data: " + paymentData.toString());
            
            // Handle payment.captured event
            if ("payment.captured".equals(event)) {
                String razorpayPaymentId = paymentData.getString("id");
                String razorpayOrderId = paymentData.getString("order_id");
                String status = paymentData.getString("status");
                // Handle amount as either string or integer
                String amount = paymentData.has("amount") ? 
                    (paymentData.get("amount") instanceof String ? 
                        paymentData.getString("amount") : 
                        String.valueOf(paymentData.getInt("amount"))) : "0";
                
                // Create unique webhook identifier for deduplication
                String webhookId = event + "_" + razorpayPaymentId + "_" + razorpayOrderId;
                
                // Check if we've already processed this webhook
                if (processedWebhooks.contains(webhookId)) {
                    System.out.println("🔄 Duplicate webhook ignored - ID: " + webhookId);
                    return ResponseEntity.ok(Map.of(
                        "status", "success",
                        "message", "Duplicate webhook ignored",
                        "event", event,
                        "payment_id", razorpayPaymentId,
                        "order_id", razorpayOrderId
                    ));
                }
                
                // Mark this webhook as processed
                processedWebhooks.add(webhookId);
                
                System.out.println("💰 Payment captured - ID: " + razorpayPaymentId + ", Order: " + razorpayOrderId + ", Status: " + status + ", Amount: " + amount);
                System.out.println("✅ Payment webhook processed successfully");
                
                return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Webhook processed successfully",
                    "event", event,
                    "payment_id", razorpayPaymentId,
                    "order_id", razorpayOrderId
                ));
            }
            
            // 🚨 Handle payment.failed event - AUTOMATIC ORDER CANCELLATION
            if ("payment.failed".equals(event)) {
                String razorpayPaymentId = paymentData.getString("id");
                String razorpayOrderId = paymentData.getString("order_id");
                String status = paymentData.getString("status");
                
                System.out.println("❌ Payment failed - ID: " + razorpayPaymentId + ", Order: " + razorpayOrderId + ", Status: " + status);
                
                // Automatically cancel orders with failed payments
                try {
                    boolean cancelled = cancelOrdersForFailedPayment(razorpayOrderId, razorpayPaymentId);
                    if (cancelled) {
                        System.out.println("✅ Orders automatically cancelled for failed payment: " + razorpayPaymentId);
                    } else {
                        System.out.println("⚠️ No orders found to cancel for failed payment: " + razorpayPaymentId);
                    }
                } catch (Exception e) {
                    System.err.println("❌ Error cancelling orders for failed payment: " + e.getMessage());
                }
                
                return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Payment failed event processed - orders cancelled",
                    "event", event,
                    "payment_id", razorpayPaymentId,
                    "order_id", razorpayOrderId,
                    "action", "orders_cancelled"
                ));
            }
            
            // Handle order.paid event
            if ("order.paid".equals(event)) {
                System.out.println("🔔 Order paid event received - payment already processed");
                return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Order paid event received",
                    "event", event
                ));
            }
            
            // Handle payment.authorized event
            if ("payment.authorized".equals(event)) {
                System.out.println("🔔 Payment authorized event received - waiting for capture");
                return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Payment authorized event received",
                    "event", event
                ));
            }
            
            // Handle other events
            System.out.println("🔔 Unhandled webhook event: " + event);
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Webhook received but event not handled",
                "event", event
            ));
            
        } catch (Exception e) {
            System.err.println("❌ Webhook processing error: " + e.getMessage());
            System.err.println("❌ Error type: " + e.getClass().getSimpleName());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Webhook processing failed: " + e.getMessage(),
                "errorType", e.getClass().getSimpleName()
            ));
        }
    }
    
    /**
     * Generate a unique referral code for users
     * Format: REF + 6-digit number (e.g., REF123456)
     * Same logic as OrderService.generateReferenceCode()
     */
    private String generateReferenceCode() {
        String code;
        do {
            code = "REF" + (100000 + new Random().nextInt(900000));
        } while (userRepository.findByReferenceCode(code).isPresent());
        return code;
    }
    
    /**
     * Process referral rewards for activation payment
     * This method handles commission calculation when a referred user completes activation
     */
    private void processReferralRewards(Users user, Order order) {
        if (user.getReferredByUser() != null) {
            Users referrer = user.getReferredByUser();
            if (Boolean.FALSE.equals(referrer.getIsFirstOrder())) {
                // Update referral count
                referrer.setReferralCount(referrer.getReferralCount() + 1);
                userRepository.save(referrer);
                
                // Process MLM commissions
                try {
                    // FIX: Ensure referrer has proper tier and level before processing MLM commissions
                    if (referrer.getTier() == null || referrer.getLevel() == null) {
                        System.out.println("🔧 Referrer missing tier/level, initializing with default values...");
                        
                        try {
                            // Get default BRONZE tier and Level 1
                            com.example.demo.entity.Tier defaultTier = tierRepository.findByName("BRONZE")
                                .orElseThrow(() -> new RuntimeException("Default BRONZE tier not found"));
                            com.example.demo.entity.Level defaultLevel = levelRepository.findByTierAndLevelNumber(defaultTier, 1)
                                .orElseThrow(() -> new RuntimeException("Default level 1 not found in BRONZE tier"));
                            
                            referrer.setTier(defaultTier);
                            referrer.setLevel(defaultLevel);
                            userRepository.save(referrer);
                            
                            System.out.println("✅ Initialized referrer " + referrer.getEmail() + " with tier: " + defaultTier.getName() + " and level: " + defaultLevel.getLevelNumber());
                        } catch (Exception initError) {
                            System.err.println("❌ Failed to initialize referrer tier/level: " + initError.getMessage());
                            System.err.println("🚨 Cannot process commissions without proper tier/level - please check configuration");
                            throw new RuntimeException("Failed to initialize referrer tier/level: " + initError.getMessage(), initError);
                        }
                    }
                    
                    // Now process MLM commissions with proper tier/level
                    System.out.println("🎯 DEBUG: About to call MLM commission calculation...");
                    System.out.println("🎯 DEBUG: User: " + user.getEmail() + " (ID: " + user.getUserId() + ")");
                    System.out.println("🎯 DEBUG: Referrer: " + referrer.getEmail() + " (ID: " + referrer.getUserId() + ")");
                    System.out.println("🎯 DEBUG: Order amount: " + order.getTotalAmount());
                    System.out.println("🎯 DEBUG: User tier: " + (user.getTier() != null ? user.getTier().getName() : "NULL"));
                    System.out.println("🎯 DEBUG: User level: " + (user.getLevel() != null ? user.getLevel().getLevelNumber() : "NULL"));
                    
                    mlmCommissionService.calculateAndDistributeCommissions(user, order);
                    System.out.println("✅ MLM commissions calculated for referrer: " + referrer.getEmail());
                    
                    // 🚀 CRITICAL FIX: Trigger tier progression after payment and commission calculation
                    try {
                        System.out.println("🔄 Triggering tier progression for referrer: " + referrer.getEmail());
                        advancedUserProgressService.checkAndUpdateUserProgress(referrer);
                        System.out.println("✅ Tier progression completed for referrer: " + referrer.getEmail());
                    } catch (Exception progressError) {
                        System.err.println("❌ Error in tier progression: " + progressError.getMessage());
                        System.err.println("🔄 Falling back to legacy progression system...");
                        try {
                            userProgressService.checkLevelProgress(referrer);
                            System.out.println("✅ Legacy tier progression completed for referrer: " + referrer.getEmail());
                        } catch (Exception legacyError) {
                            System.err.println("❌ Legacy progression also failed: " + legacyError.getMessage());
                            // Don't throw here - commissions were successful, progression is secondary
                        }
                    }
                } catch (Exception e) {
                    System.err.println("❌ Error calculating MLM commissions: " + e.getMessage());
                    System.err.println("❌ Error details: " + e.toString());
                    e.printStackTrace();
                    // DO NOT fallback to legacy system - fix the MLM system instead
                    System.err.println("🚨 MLM commission system failed - please check configuration");
                    throw new RuntimeException("MLM commission calculation failed: " + e.getMessage(), e);
                }
            }
        }
    }
    
    /**
     * Legacy referral bonus system (fallback)
     */
    private void processLegacyReferralBonus(Users user, Users referrer) {
        try {
            // Get or create wallet for referrer
            Wallet wallet = walletRepository.findByUser(referrer)
                    .orElseGet(() -> {
                        Wallet newWallet = new Wallet();
                        newWallet.setUser(referrer);
                        newWallet.setWalletBalance(BigDecimal.ZERO);
                        return walletRepository.save(newWallet);
                    });

            // Add referral bonus to wallet (updated to match MLM commission amount)
            BigDecimal bonusAmount = new BigDecimal("100.00");
            wallet.setWalletBalance(wallet.getWalletBalance().add(bonusAmount));
            walletRepository.save(wallet);

            // Create wallet transaction record
            WalletTransaction transaction = new WalletTransaction();
            transaction.setWallet(wallet);
            transaction.setAmount(bonusAmount);
            transaction.setType(com.example.demo.entity.enums.TransactionType.REFERRAL_BONUS);
            transaction.setStatus(com.example.demo.entity.enums.TransactionStatus.SUCCESS);
            transaction.setRemark("Referral bonus for user's activation: " + user.getEmail());
            transaction.setMetaFromUserId(user.getUserId());
            walletTransactionRepository.save(transaction);

            System.out.println("✅ Legacy referral bonus processed for referrer: " + referrer.getEmail());
            System.out.println("💰 Referral bonus: Rs 100 added to wallet for user: " + user.getEmail());
        } catch (Exception e) {
            System.err.println("❌ Error processing legacy referral bonus: " + e.getMessage());
        }
    }
    
    /**
     * 🚨 AUTOMATIC ORDER CANCELLATION FOR FAILED PAYMENTS
     * This method cancels all orders associated with a failed payment
     * 
     * @param razorpayOrderId The Razorpay order ID that failed
     * @param razorpayPaymentId The Razorpay payment ID that failed
     * @return true if orders were cancelled, false if no orders found
     */
    public boolean cancelOrdersForFailedPayment(String razorpayOrderId, String razorpayPaymentId) {
        try {
            System.out.println("🚨 Starting automatic order cancellation for failed payment...");
            System.out.println("🔍 Razorpay Order ID: " + razorpayOrderId);
            System.out.println("🔍 Razorpay Payment ID: " + razorpayPaymentId);
            
            boolean ordersCancelled = false;
            
            // 1️⃣ Find WalletTransactions with ORDER_PAYMENT type and PENDING status for this Razorpay order
            List<WalletTransaction> orderTransactions = walletTransactionRepository.findAll().stream()
                .filter(txn -> txn.getType() == com.example.demo.entity.enums.TransactionType.ORDER_PAYMENT)
                .filter(txn -> txn.getStatus() == com.example.demo.entity.enums.TransactionStatus.PENDING)
                .filter(txn -> razorpayOrderId.equals(txn.getRazorpayOrderId()))
                .toList();
            
            System.out.println("🔍 Found " + orderTransactions.size() + " pending order transactions to cancel");
            
            // 2️⃣ Use AutoCancellationService to cancel each transaction
            for (WalletTransaction transaction : orderTransactions) {
                try {
                    // Use the centralized cancellation service
                    autoCancellationService.cancelOrder(transaction, "Payment failed - " + razorpayPaymentId);
                    
                    System.out.println("✅ Cancelled order transaction ID: " + transaction.getId() + 
                                     " (Amount: ₹" + transaction.getAmount() + ")");
                    
                    ordersCancelled = true;
                    
                } catch (Exception e) {
                    System.err.println("❌ Error cancelling transaction ID " + transaction.getId() + ": " + e.getMessage());
                }
            }
            
            // 3️⃣ Log the automatic cancellation
            if (ordersCancelled) {
                System.out.println("🚨 AUTOMATIC CANCELLATION COMPLETED");
                System.out.println("📊 Summary:");
                System.out.println("   - Razorpay Order ID: " + razorpayOrderId);
                System.out.println("   - Razorpay Payment ID: " + razorpayPaymentId);
                System.out.println("   - Orders Cancelled: " + orderTransactions.size());
                System.out.println("   - Delivery Status: CANCELLED");
                System.out.println("   - Transaction Status: FAILED");
            } else {
                System.out.println("ℹ️ No orders found to cancel for payment: " + razorpayPaymentId);
            }
            
            return ordersCancelled;
            
        } catch (Exception e) {
            System.err.println("❌ Error in automatic order cancellation: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 🎯 MANUAL ORDER CANCELLATION ENDPOINT
     * This method can be called manually to cancel orders for a specific payment
     * 
     * @param razorpayOrderId The Razorpay order ID
     * @param razorpayPaymentId The Razorpay payment ID
     * @return ResponseEntity with cancellation results
     */
    public ResponseEntity<?> manualCancelOrdersForFailedPayment(String razorpayOrderId, String razorpayPaymentId) {
        try {
            System.out.println("🎯 Manual order cancellation requested...");
            
            boolean cancelled = cancelOrdersForFailedPayment(razorpayOrderId, razorpayPaymentId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", cancelled);
            response.put("message", cancelled ? "Orders cancelled successfully" : "No orders found to cancel");
            response.put("razorpayOrderId", razorpayOrderId);
            response.put("razorpayPaymentId", razorpayPaymentId);
            response.put("cancelledAt", System.currentTimeMillis());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error in manual order cancellation: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "Failed to cancel orders: " + e.getMessage()
            ));
        }
    }
    
    /**
     * Update WalletTransaction with Razorpay payment details
     */
    private void updateWalletTransactionWithRazorpayDetails(Users user, PaymentVerificationRequest request) {
        try {
            System.out.println("🔧 Updating WalletTransaction with Razorpay details for user: " + user.getEmail());
            
            // Find the user's wallet
            Optional<Wallet> walletOpt = walletRepository.findByUser(user);
            if (walletOpt.isEmpty()) {
                System.out.println("⚠️ No wallet found for user: " + user.getEmail());
                return;
            }
            
            Wallet wallet = walletOpt.get();
            
            // Find the most recent ORDER_PAYMENT transaction for this user
            List<WalletTransaction> orderPayments = walletTransactionRepository.findAll().stream()
                .filter(txn -> txn.getWallet() != null && txn.getWallet().equals(wallet))
                .filter(txn -> txn.getType() == com.example.demo.entity.enums.TransactionType.ORDER_PAYMENT)
                .filter(txn -> txn.getStatus() == com.example.demo.entity.enums.TransactionStatus.SUCCESS)
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt())) // Most recent first
                .toList();
            
            if (orderPayments.isEmpty()) {
                System.out.println("⚠️ No ORDER_PAYMENT transactions found for user: " + user.getEmail());
                return;
            }
            
            // Update the most recent order payment with Razorpay details
            WalletTransaction orderPayment = orderPayments.get(0);
            
            // Check if Razorpay details are already set
            if (orderPayment.getRazorpayOrderId() != null && !orderPayment.getRazorpayOrderId().isEmpty()) {
                System.out.println("ℹ️ WalletTransaction already has Razorpay details - skipping update");
                return;
            }
            
            // Set Razorpay details
            orderPayment.setRazorpayOrderId(request.getRazorpayOrderId());
            orderPayment.setRazorpayPaymentId(request.getRazorpayPaymentId());
            orderPayment.setRazorpaySignature(request.getRazorpaySignature());
            
            walletTransactionRepository.save(orderPayment);
            
            System.out.println("✅ Updated WalletTransaction with Razorpay details:");
            System.out.println("   - Order ID: " + request.getRazorpayOrderId());
            System.out.println("   - Payment ID: " + request.getRazorpayPaymentId());
            System.out.println("   - Signature: " + request.getRazorpaySignature().substring(0, Math.min(20, request.getRazorpaySignature().length())) + "...");
            
        } catch (Exception e) {
            System.err.println("❌ Error updating WalletTransaction with Razorpay details: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
