package com.example.demo.controller;

import com.example.demo.entity.Users;
import com.example.demo.entity.Wallet;
import com.example.demo.entity.WalletTransaction;
import com.example.demo.entity.enums.TransactionType;
import com.example.demo.entity.enums.TransactionStatus;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WalletRepository;
import com.example.demo.repository.WalletTransactionRepository;
import com.example.demo.repository.PaymentRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.service.ActivityLogService;
import com.example.demo.service.RazorpayService;
import com.example.demo.util.JwtService;
import com.example.demo.dto.CreatePaymentRequest;
import com.example.demo.dto.PaymentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173", "https://admin-mlm-production.up.railway.app", "https://asmlmbackend-production.up.railway.app", "https://admin-mlm.netlify.app", "https://asmlm-production.up.railway.app", "https://cqwealth.up.railway.app", "capacitor://localhost", "ionic://localhost"})
@RequiredArgsConstructor
@Tag(name = "Payment Management", description = "Handle payment processing and tracking")
public class PaymentController {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final ActivityLogService activityLogService;
    private final RazorpayService razorpayService;
    private final JwtService jwtService;
    
    @Operation(summary = "Get all payments", description = "Get all payment transactions with filtering")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAllPayments(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            System.out.println("🔍 Fetching payments with filters...");
            
            List<WalletTransaction> payments = walletTransactionRepository.findAll();
            
            // Apply filters
            if (status != null) {
                payments = payments.stream()
                    .filter(p -> p.getStatus() != null && p.getStatus().toString().equalsIgnoreCase(status))
                    .toList();
            }
            
            if (type != null) {
                try {
                    TransactionType transactionType = TransactionType.valueOf(type.toUpperCase());
                    payments = payments.stream()
                        .filter(p -> p.getType() != null && p.getType().equals(transactionType))
                        .toList();
                } catch (IllegalArgumentException e) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Invalid transaction type: " + type));
                }
            }
            
            if (userId != null) {
                payments = payments.stream()
                    .filter(p -> p.getWallet() != null && p.getWallet().getUser() != null && 
                               p.getWallet().getUser().getUserId().equals(userId))
                    .toList();
            }
            
            // Convert to response format
            List<Map<String, Object>> paymentList = new ArrayList<>();
            for (WalletTransaction payment : payments) {
                Map<String, Object> paymentData = new HashMap<>();
                paymentData.put("id", payment.getId());
                paymentData.put("amount", payment.getAmount());
                paymentData.put("status", payment.getStatus());
                paymentData.put("type", payment.getType());
                paymentData.put("description", payment.getRemark());
                paymentData.put("createdAt", payment.getCreatedAt());
                // processedAt falls back to createdAt since WalletTransaction has no updatedAt
                paymentData.put("processedAt", payment.getCreatedAt());
                // Explicit payment method for admin UI
                paymentData.put("paymentMethod", payment.getRazorpayPaymentId() != null ? "Razorpay" : "Wallet");
                
                // Add Razorpay transaction details
                paymentData.put("razorpayOrderId", payment.getRazorpayOrderId());
                paymentData.put("razorpayPaymentId", payment.getRazorpayPaymentId());
                paymentData.put("razorpaySignature", payment.getRazorpaySignature());
                
                // Add shipping details (if available)
                paymentData.put("shippingName", payment.getShippingName());
                paymentData.put("shippingPhone", payment.getShippingPhone());
                paymentData.put("shippingAddress", payment.getShippingAddress());
                paymentData.put("shippingCity", payment.getShippingCity());
                paymentData.put("shippingState", payment.getShippingState());
                paymentData.put("shippingPincode", payment.getShippingPincode());
                
                // Add delivery status (if available)
                paymentData.put("deliveryStatus", payment.getDeliveryStatus());
                
                if (payment.getWallet() != null && payment.getWallet().getUser() != null) {
                    Users user = payment.getWallet().getUser();
                    paymentData.put("userId", user.getUserId());
                    paymentData.put("userName", user.getName());
                    paymentData.put("userEmail", user.getEmail());
                    paymentData.put("userPhone", user.getPhoneNumber());
                    paymentData.put("referenceCode", user.getReferenceCode());
                    paymentData.put("hasPaidActivation", user.getHasPaidActivation());
                    paymentData.put("isFirstOrder", user.getIsFirstOrder());
                }
                
                // Order-related information (for ORDER_PAYMENT type)
                if (payment.getType() == TransactionType.ORDER_PAYMENT) {
                    paymentData.put("orderNumber", "ORD" + payment.getId());
                    paymentData.put("isOrderPayment", true);
                    // Add product information
                    List<Map<String, Object>> products = new ArrayList<>();
                    Map<String, Object> product = new HashMap<>();
                    product.put("name", "MLM Activation Package");
                    product.put("quantity", 1);
                    product.put("price", payment.getAmount());
                    product.put("description", "Complete MLM activation package with referral system access");
                    products.add(product);
                    paymentData.put("products", products);
                } else {
                    paymentData.put("isOrderPayment", false);
                    paymentData.put("products", new ArrayList<>());
                }
                
                paymentList.add(paymentData);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("payments", paymentList);
            response.put("total", paymentList.size());
            
            System.out.println("✅ Found " + paymentList.size() + " payments");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching payments: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch payments: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get detailed payment information", description = "Get comprehensive payment details by ID")
    @GetMapping("/{paymentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getPaymentDetails(@PathVariable Long paymentId) {
        try {
            System.out.println("🔍 Fetching detailed payment information for ID: " + paymentId);
            
            // Find the payment transaction
            Optional<WalletTransaction> paymentOpt = walletTransactionRepository.findById(paymentId);
            if (paymentOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            WalletTransaction payment = paymentOpt.get();
            
            // Build comprehensive payment details
            Map<String, Object> paymentDetails = new HashMap<>();
            
            // Basic payment information
            paymentDetails.put("id", payment.getId());
            paymentDetails.put("code", "PAY" + payment.getId());
            paymentDetails.put("amount", payment.getAmount());
            paymentDetails.put("status", payment.getStatus());
            paymentDetails.put("type", payment.getType());
            paymentDetails.put("description", payment.getRemark());
            paymentDetails.put("createdAt", payment.getCreatedAt());
            paymentDetails.put("updatedAt", payment.getCreatedAt());
            
            // User information
            if (payment.getWallet() != null && payment.getWallet().getUser() != null) {
                Users user = payment.getWallet().getUser();
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("userId", user.getUserId());
                userInfo.put("userName", user.getName());
                userInfo.put("userEmail", user.getEmail());
                userInfo.put("userPhone", user.getPhoneNumber());
                userInfo.put("referenceCode", user.getReferenceCode());
                userInfo.put("hasPaidActivation", user.getHasPaidActivation());
                userInfo.put("isFirstOrder", user.getIsFirstOrder());
                paymentDetails.put("user", userInfo);
            }
            
            // Shipping details
            Map<String, Object> shippingInfo = new HashMap<>();
            shippingInfo.put("shippingName", payment.getShippingName());
            shippingInfo.put("shippingPhone", payment.getShippingPhone());
            shippingInfo.put("shippingAddress", payment.getShippingAddress());
            shippingInfo.put("shippingCity", payment.getShippingCity());
            shippingInfo.put("shippingState", payment.getShippingState());
            shippingInfo.put("shippingPincode", payment.getShippingPincode());
            shippingInfo.put("deliveryStatus", payment.getDeliveryStatus());
            paymentDetails.put("shipping", shippingInfo);
            
            // Razorpay payment details
            Map<String, Object> paymentInfo = new HashMap<>();
            paymentInfo.put("paymentMethod", "RAZORPAY");
            paymentInfo.put("razorpayOrderId", payment.getRazorpayOrderId());
            paymentInfo.put("razorpayPaymentId", payment.getRazorpayPaymentId());
            paymentInfo.put("razorpaySignature", payment.getRazorpaySignature());
            paymentDetails.put("payment", paymentInfo);
            
            // Order-related information (for ORDER_PAYMENT type)
            if (payment.getType() == TransactionType.ORDER_PAYMENT) {
                paymentDetails.put("orderNumber", "ORD" + payment.getId());
                paymentDetails.put("isOrderPayment", true);
                
                // Product information
                List<Map<String, Object>> products = new ArrayList<>();
                Map<String, Object> product = new HashMap<>();
                product.put("productId", "MLM_ACTIVATION");
                product.put("name", "MLM Activation Package");
                product.put("quantity", 1);
                product.put("unitPrice", payment.getAmount());
                product.put("totalPrice", payment.getAmount());
                product.put("description", "Complete MLM activation package with referral system access");
                product.put("category", "ACTIVATION");
                products.add(product);
                paymentDetails.put("products", products);
                
                // Order timing and expiry
                if (payment.getCreatedAt() != null) {
                    long createdAt = payment.getCreatedAt().getTime();
                    long expiryTime = createdAt + (30 * 60 * 1000); // 30 minutes
                    long currentTime = System.currentTimeMillis();
                    boolean isExpired = currentTime > expiryTime;
                    
                    Map<String, Object> timingInfo = new HashMap<>();
                    timingInfo.put("createdAt", payment.getCreatedAt());
                    timingInfo.put("expiresAt", new java.sql.Timestamp(expiryTime));
                    timingInfo.put("isExpired", isExpired);
                    
                    if (!isExpired && payment.getStatus() == TransactionStatus.PENDING) {
                        long remainingMs = expiryTime - currentTime;
                        long remainingMinutes = remainingMs / (60 * 1000);
                        timingInfo.put("timeRemaining", Math.max(0, remainingMinutes));
                    } else {
                        timingInfo.put("timeRemaining", null);
                    }
                    
                    paymentDetails.put("timing", timingInfo);
                }
            } else {
                paymentDetails.put("isOrderPayment", false);
                paymentDetails.put("products", new ArrayList<>());
            }
            
            // System information
            Map<String, Object> systemInfo = new HashMap<>();
            systemInfo.put("transactionType", payment.getType().toString());
            systemInfo.put("walletTransactionId", payment.getId());
            systemInfo.put("metaFromUserId", payment.getMetaFromUserId());
            systemInfo.put("lastUpdated", System.currentTimeMillis());
            paymentDetails.put("system", systemInfo);
            
            System.out.println("✅ Payment details retrieved successfully for payment: " + paymentDetails.get("code"));
            return ResponseEntity.ok(paymentDetails);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching payment details: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch payment details: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Process payment", description = "Process a payment transaction")
    @PostMapping("/process")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, Object>> processPayment(
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal Users currentUser,
            HttpServletRequest httpRequest) {
        try {
            System.out.println("💳 Processing payment for user: " + currentUser.getEmail());
            
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            // String paymentMethod = (String) request.getOrDefault("paymentMethod", "WALLET"); // Unused variable
            String description = (String) request.getOrDefault("description", "Payment transaction");
            String type = (String) request.getOrDefault("type", "DEPOSIT");
            
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "Payment amount must be greater than 0"));
            }
            
            // Get user's wallet
            Optional<Wallet> walletOpt = walletRepository.findByUser(currentUser);
            if (walletOpt.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "User wallet not found"));
            }
            
            Wallet wallet = walletOpt.get();
            
            // Handle different payment types
            TransactionType transactionType;
            BigDecimal newBalance;
            
            switch (type.toUpperCase()) {
                case "DEPOSIT":
                    transactionType = TransactionType.DEPOSIT;
                    newBalance = wallet.getWalletBalance().add(amount);
                    break;
                case "WITHDRAWAL":
                    transactionType = TransactionType.WITHDRAW;
                    if (wallet.getWalletBalance().compareTo(amount) < 0) {
                        return ResponseEntity.badRequest().body(Map.of("error", "Insufficient wallet balance"));
                    }
                    newBalance = wallet.getWalletBalance().subtract(amount);
                    break;
                case "PURCHASE":
                    transactionType = TransactionType.ORDER_PAYMENT;
                    if (wallet.getWalletBalance().compareTo(amount) < 0) {
                        return ResponseEntity.badRequest().body(Map.of("error", "Insufficient wallet balance"));
                    }
                    newBalance = wallet.getWalletBalance().subtract(amount);
                    break;
                case "REFERRAL_BONUS":
                    transactionType = TransactionType.REFERRAL_BONUS;
                    newBalance = wallet.getWalletBalance().add(amount);
                    break;
                default:
                    return ResponseEntity.badRequest().body(Map.of("error", "Invalid transaction type"));
            }
            
            // Create payment transaction
            WalletTransaction payment = new WalletTransaction();
            payment.setWallet(wallet);
            payment.setAmount(amount);
            payment.setType(transactionType);
            payment.setStatus(TransactionStatus.SUCCESS);
            payment.setRemark(description);
            
            WalletTransaction savedPayment = walletTransactionRepository.save(payment);
            
            // Update wallet balance
            wallet.setWalletBalance(newBalance);
            walletRepository.save(wallet);
            
            // Log activity
            activityLogService.logUserAction(
                currentUser.getUserId(),
                "PAYMENT_PROCESSED",
                "PAYMENT",
                savedPayment.getId(),
                String.format("Payment %s of ₹%s processed", type, amount),
                httpRequest
            );
            
            System.out.println("✅ Payment processed successfully");
            return ResponseEntity.ok(Map.of(
                "message", "Payment processed successfully",
                "paymentId", savedPayment.getId(),
                "amount", amount,
                "type", type,
                "status", "SUCCESS",
                "newBalance", newBalance
            ));
            
        } catch (Exception e) {
            System.err.println("❌ Error processing payment: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to process payment: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get payment statistics", description = "Get payment statistics for dashboard")
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getPaymentStatistics() {
        try {
            System.out.println("📊 Fetching payment statistics...");
            
            List<WalletTransaction> allPayments = walletTransactionRepository.findAll();
            
            long totalPayments = allPayments.size();
            long completedPayments = allPayments.stream()
                .filter(p -> TransactionStatus.SUCCESS.equals(p.getStatus()))
                .count();
            long pendingPayments = allPayments.stream()
                .filter(p -> TransactionStatus.PENDING.equals(p.getStatus()))
                .count();
            long failedPayments = allPayments.stream()
                .filter(p -> TransactionStatus.FAILED.equals(p.getStatus()))
                .count();
            
            // Calculate totals by type
            BigDecimal totalDeposits = allPayments.stream()
                .filter(p -> p.getType() == TransactionType.DEPOSIT && TransactionStatus.SUCCESS.equals(p.getStatus()))
                .map(WalletTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal totalWithdrawals = allPayments.stream()
                .filter(p -> p.getType() == TransactionType.WITHDRAW && TransactionStatus.SUCCESS.equals(p.getStatus()))
                .map(WalletTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal totalPurchases = allPayments.stream()
                .filter(p -> p.getType() == TransactionType.ORDER_PAYMENT && TransactionStatus.SUCCESS.equals(p.getStatus()))
                .map(WalletTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal totalReferralBonuses = allPayments.stream()
                .filter(p -> p.getType() == TransactionType.REFERRAL_BONUS && TransactionStatus.SUCCESS.equals(p.getStatus()))
                .map(WalletTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal totalCommissions = allPayments.stream()
                .filter(p -> p.getType() == TransactionType.COMMISSION && TransactionStatus.SUCCESS.equals(p.getStatus()))
                .map(WalletTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalPayments", totalPayments);
            stats.put("completedPayments", completedPayments);
            stats.put("pendingPayments", pendingPayments);
            stats.put("failedPayments", failedPayments);
            stats.put("totalDeposits", totalDeposits);
            stats.put("totalWithdrawals", totalWithdrawals);
            stats.put("totalPurchases", totalPurchases);
            stats.put("totalReferralBonuses", totalReferralBonuses);
            stats.put("totalCommissions", totalCommissions);
            stats.put("netFlow", totalDeposits.add(totalReferralBonuses).add(totalCommissions).subtract(totalWithdrawals).subtract(totalPurchases));
            
            System.out.println("✅ Payment statistics calculated");
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching payment statistics: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch payment statistics: " + e.getMessage()));
        }
    }

    @Operation(summary = "Get user's wallet balances (admin)", description = "Approved and pending wallet balances for a user")
    @GetMapping("/admin/user/{userId}/balance")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getUserWalletBalanceAdmin(@PathVariable Long userId) {
        try {
            Optional<Users> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("error", "User not found"));
            }

            List<WalletTransaction> txns = walletTransactionRepository.findByWallet_User_UserId(userId);

            java.math.BigDecimal approved = java.math.BigDecimal.ZERO;
            java.math.BigDecimal pending = java.math.BigDecimal.ZERO;

            for (WalletTransaction t : txns) {
                java.math.BigDecimal amt = t.getAmount() != null ? t.getAmount() : java.math.BigDecimal.ZERO;
                boolean creditType = t.getType() == com.example.demo.entity.enums.TransactionType.COMMISSION;
                boolean debitType = t.getType() == com.example.demo.entity.enums.TransactionType.WITHDRAW;

                if (t.getStatus() == com.example.demo.entity.enums.TransactionStatus.SUCCESS) {
                    if (creditType) approved = approved.add(amt);
                    else if (debitType) approved = approved.subtract(amt);
                } else if (t.getStatus() == com.example.demo.entity.enums.TransactionStatus.PENDING) {
                    if (creditType) pending = pending.add(amt);
                    else if (debitType) pending = pending.subtract(amt);
                }
            }

            // Prefer real walletBalance from Wallet table for current balance
            java.util.Optional<com.example.demo.entity.Wallet> walletOpt = walletRepository.findByUser(userOpt.get());
            java.math.BigDecimal currentBalance = walletOpt.map(com.example.demo.entity.Wallet::getWalletBalance).orElse(approved);

            Map<String, Object> response = new java.util.HashMap<>();
            response.put("currentBalance", currentBalance);
            response.put("approvedBalance", approved);
            response.put("pendingBalance", pending);
            response.put("lastUpdated", java.time.Instant.now().toString());
            response.put("userId", userId);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to compute balance: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get user payment history", description = "Get payment history for a specific user")
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, Object>> getUserPaymentHistory(
            @PathVariable Long userId,
            @AuthenticationPrincipal Users currentUser,
            HttpServletRequest httpRequest) {
        try {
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
            
            System.out.println("🔍 Fetching payment history for user: " + userId + " by authenticated user: " + authenticatedUser.getEmail());
            
            // Check if user is accessing their own data or is admin
            if (!authenticatedUser.getUserId().equals(userId) && !authenticatedUser.getRole().toString().equals("ADMIN")) {
                return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
            }
            
            System.out.println("🔍 Fetching payment history for user: " + userId);
            
            Optional<Users> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Users user = userOpt.get();
            Optional<Wallet> walletOpt = walletRepository.findByUser(user);
            if (walletOpt.isEmpty()) {
                return ResponseEntity.ok(Map.of("payments", new ArrayList<>(), "total", 0));
            }
            
            Wallet wallet = walletOpt.get();
            List<WalletTransaction> payments = walletTransactionRepository.findAll().stream()
                .filter(p -> p.getWallet() != null && p.getWallet().equals(wallet))
                .toList();
            
            // Convert to response format
            List<Map<String, Object>> paymentList = new ArrayList<>();
            for (WalletTransaction payment : payments) {
                Map<String, Object> paymentData = new HashMap<>();
                paymentData.put("id", payment.getId());
                paymentData.put("amount", payment.getAmount());
                paymentData.put("status", payment.getStatus());
                paymentData.put("type", payment.getType());
                paymentData.put("description", payment.getRemark());
                paymentData.put("createdAt", payment.getCreatedAt());
                paymentList.add(paymentData);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("payments", paymentList);
            response.put("total", paymentList.size());
            response.put("userId", userId);
            response.put("userName", user.getName());
            response.put("userEmail", user.getEmail());
            
            System.out.println("✅ Found " + paymentList.size() + " payments for user " + userId);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching user payment history: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch payment history: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Create activation payment order", description = "Create a payment order for MLM activation")
    @PostMapping("/create-activation-order")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, Object>> createActivationPaymentOrder(
            @RequestParam Long userId,
            @AuthenticationPrincipal Users currentUser,
            HttpServletRequest httpRequest) {
        try {
            System.out.println("💳 Creating activation payment order for user: " + userId);
            
            // Get user
            Optional<Users> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "User not found"));
            }
            
            Users user = userOpt.get();
            
            // Check if user has already paid activation
            if (user.getHasPaidActivation()) {
                return ResponseEntity.badRequest().body(Map.of("error", "User has already paid activation"));
            }
            
            // Create activation payment order
            BigDecimal activationAmount = new BigDecimal("1000"); // MLM activation fee
            
            // Create payment transaction
            WalletTransaction activationPayment = new WalletTransaction();
            activationPayment.setWallet(user.getWallet());
            activationPayment.setAmount(activationAmount);
            activationPayment.setType(TransactionType.DEPOSIT);
            activationPayment.setStatus(TransactionStatus.SUCCESS);
            activationPayment.setRemark("MLM Activation Payment - ₹1000");
            WalletTransaction savedTransaction = walletTransactionRepository.save(activationPayment);
            
            // Update user activation status
            user.setHasPaidActivation(true);
            userRepository.save(user);
            
            // Log activity
            activityLogService.logUserAction(
                user.getUserId(),
                "ACTIVATION_PAYMENT",
                "PAYMENT",
                savedTransaction.getId(),
                String.format("MLM activation payment completed - ₹%s", activationAmount),
                httpRequest
            );
            
            System.out.println("✅ Activation payment order created successfully");
            return ResponseEntity.ok(Map.of(
                "message", "Activation payment order created successfully",
                "orderId", savedTransaction.getId(),
                "orderNumber", "ACT" + savedTransaction.getId(),
                "amount", activationAmount,
                "status", "COMPLETED",
                "paymentStatus", "SUCCESS"
            ));
            
        } catch (Exception e) {
            System.err.println("❌ Error creating activation payment order: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to create activation payment order: " + e.getMessage()));
        }
    }

    @Operation(summary = "Create Razorpay Order", description = "Create a new Razorpay order for payment")
    @PostMapping("/create-razorpay-order")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, Object>> createRazorpayOrder(
            @RequestBody Map<String, Object> request,
            @RequestParam(required = false) Long userId,
            @AuthenticationPrincipal Users currentUser,
            HttpServletRequest httpRequest) {
        try {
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
            
            System.out.println("💳 Creating Razorpay order for user: " + user.getEmail() + " (ID: " + user.getUserId() + ")");
            
            Integer amount = (Integer) request.get("amount");
            String currency = (String) request.getOrDefault("currency", "INR");
            String receipt = (String) request.getOrDefault("receipt", "receipt_" + System.currentTimeMillis());
            
            if (amount == null || amount <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid amount"));
            }
            
            // Create real Razorpay order via API
            try {
                // Use the real RazorpayService to create actual Razorpay orders
                CreatePaymentRequest paymentRequest = new CreatePaymentRequest();
                paymentRequest.setAmount(new BigDecimal(amount).divide(new BigDecimal("100"))); // Convert paise to rupees
                paymentRequest.setCurrency(currency);
                paymentRequest.setReceipt(receipt);
                paymentRequest.setUserId(user.getUserId());
                paymentRequest.setDescription("MLM Activation Payment");
                
                PaymentResponse paymentResponse = razorpayService.createPaymentOrder(paymentRequest);
                
                Map<String, Object> response = new HashMap<>();
                response.put("id", paymentResponse.getRazorpayOrderId());
                response.put("amount", paymentResponse.getAmount());
                response.put("currency", paymentResponse.getCurrency());
                response.put("receipt", receipt);
                response.put("status", paymentResponse.getStatus());
                response.put("created_at", System.currentTimeMillis());
                
                System.out.println("✅ Real Razorpay order created: " + paymentResponse.getRazorpayOrderId());
                return ResponseEntity.ok(response);
                
            } catch (Exception e) {
                System.err.println("❌ Error creating Razorpay order: " + e.getMessage());
                return ResponseEntity.badRequest().body(Map.of("error", "Failed to create Razorpay order: " + e.getMessage()));
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error creating Razorpay order: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to create Razorpay order: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Handle Razorpay webhook", description = "Process Razorpay webhook events")
    @PostMapping("/webhook")
    public ResponseEntity<?> handleWebhook(
            @RequestBody String payload,
            @RequestHeader("X-Razorpay-Signature") String signature) {
        try {
            System.out.println("🔔 Webhook endpoint called - Payload: " + payload);
            System.out.println("🔔 Webhook signature: " + signature);
            
            return razorpayService.handleWebhook(payload, signature);
            
        } catch (Exception e) {
            System.err.println("❌ Webhook endpoint error: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Webhook processing failed: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Cancel orders for failed payment", description = "Manually cancel orders when payment status is failed")
    @PostMapping("/cancel-orders-for-failed-payment")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> cancelOrdersForFailedPayment(
            @RequestParam String razorpayOrderId,
            @RequestParam String razorpayPaymentId) {
        try {
            System.out.println("🚨 Manual order cancellation requested by admin");
            System.out.println("🔍 Razorpay Order ID: " + razorpayOrderId);
            System.out.println("🔍 Razorpay Payment ID: " + razorpayPaymentId);
            
            return razorpayService.manualCancelOrdersForFailedPayment(razorpayOrderId, razorpayPaymentId);
            
        } catch (Exception e) {
            System.err.println("❌ Manual order cancellation error: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to cancel orders: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get orders with failed payments", description = "Get all orders where payment status is failed and delivery is still pending")
    @GetMapping("/failed-payments")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getFailedPaymentOrders() {
        try {
            System.out.println("🔍 Fetching orders with failed payments...");
            
            // Get all wallet transactions with ORDER_PAYMENT type and FAILED status
            List<WalletTransaction> failedPayments = walletTransactionRepository.findAll().stream()
                .filter(txn -> txn.getType() == com.example.demo.entity.enums.TransactionType.ORDER_PAYMENT)
                .filter(txn -> txn.getStatus() == com.example.demo.entity.enums.TransactionStatus.FAILED)
                .filter(txn -> txn.getDeliveryStatus() == null || 
                           txn.getDeliveryStatus() == com.example.demo.entity.enums.DeliveryStatus.PENDING)
                .toList();
            
            // Convert to response format
            List<Map<String, Object>> failedOrdersList = new ArrayList<>();
            for (WalletTransaction transaction : failedPayments) {
                Map<String, Object> orderData = new HashMap<>();
                orderData.put("transactionId", transaction.getId());
                orderData.put("amount", transaction.getAmount());
                orderData.put("status", transaction.getStatus());
                orderData.put("deliveryStatus", transaction.getDeliveryStatus());
                orderData.put("remark", transaction.getRemark());
                orderData.put("createdAt", transaction.getCreatedAt());
                
                // Add Razorpay details
                orderData.put("razorpayOrderId", transaction.getRazorpayOrderId());
                orderData.put("razorpayPaymentId", transaction.getRazorpayPaymentId());
                
                // Add shipping details
                orderData.put("shippingName", transaction.getShippingName());
                orderData.put("shippingPhone", transaction.getShippingPhone());
                orderData.put("shippingAddress", transaction.getShippingAddress());
                orderData.put("shippingCity", transaction.getShippingCity());
                orderData.put("shippingState", transaction.getShippingState());
                orderData.put("shippingPincode", transaction.getShippingPincode());
                
                // Add user details
                if (transaction.getWallet() != null && transaction.getWallet().getUser() != null) {
                    Users user = transaction.getWallet().getUser();
                    orderData.put("userId", user.getUserId());
                    orderData.put("userName", user.getName());
                    orderData.put("userEmail", user.getEmail());
                }
                
                failedOrdersList.add(orderData);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("failedOrders", failedOrdersList);
            response.put("total", failedOrdersList.size());
            response.put("message", "Found " + failedOrdersList.size() + " orders with failed payments");
            
            System.out.println("✅ Found " + failedOrdersList.size() + " orders with failed payments");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching failed payment orders: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch failed payment orders: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get cancellation statistics", description = "Get statistics about cancelled orders")
    @GetMapping("/cancellation-statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getCancellationStatistics() {
        try {
            System.out.println("📊 Fetching cancellation statistics...");
            
            // Get all cancelled orders
            List<WalletTransaction> cancelledOrders = walletTransactionRepository.findAll().stream()
                .filter(txn -> txn.getType() == com.example.demo.entity.enums.TransactionType.ORDER_PAYMENT)
                .filter(txn -> txn.getDeliveryStatus() == com.example.demo.entity.enums.DeliveryStatus.CANCELLED)
                .toList();
            
            // Calculate statistics
            long totalCancelled = cancelledOrders.size();
            long autoCancelled = cancelledOrders.stream()
                .filter(txn -> txn.getRemark() != null && txn.getRemark().contains("[AUTO-CANCELLED"))
                .count();
            long manualCancelled = totalCancelled - autoCancelled;
            
            // Calculate total cancelled amount
            BigDecimal totalCancelledAmount = cancelledOrders.stream()
                .map(WalletTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            // Get recent cancellations (last 24 hours)
            long recentCancelled = cancelledOrders.stream()
                .filter(txn -> txn.getCreatedAt() != null && 
                           txn.getCreatedAt().after(new java.sql.Timestamp(System.currentTimeMillis() - 86400000)))
                .count();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalCancelledOrders", totalCancelled);
            stats.put("autoCancelledOrders", autoCancelled);
            stats.put("manualCancelledOrders", manualCancelled);
            stats.put("recentCancelledOrders", recentCancelled); // Last 24 hours
            stats.put("totalCancelledAmount", totalCancelledAmount);
            stats.put("lastUpdated", System.currentTimeMillis());
            
            System.out.println("✅ Cancellation statistics calculated");
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching cancellation statistics: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch cancellation statistics: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Update payment with Razorpay details", description = "Manually update a payment record with Razorpay details")
    @PostMapping("/{paymentId}/update-razorpay-details")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updatePaymentWithRazorpayDetails(
            @PathVariable Long paymentId,
            @RequestBody Map<String, Object> razorpayDetails) {
        try {
            System.out.println("🔧 Manually updating payment " + paymentId + " with Razorpay details");
            
            // Find the payment transaction
            Optional<WalletTransaction> paymentOpt = walletTransactionRepository.findById(paymentId);
            if (paymentOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            WalletTransaction payment = paymentOpt.get();
            
            // Extract Razorpay details
            String razorpayOrderId = (String) razorpayDetails.get("razorpay_order_id");
            String razorpayPaymentId = (String) razorpayDetails.get("razorpay_payment_id");
            String razorpaySignature = (String) razorpayDetails.get("razorpay_signature");
            
            // Update Razorpay details
            if (razorpayOrderId != null && !razorpayOrderId.isEmpty()) {
                payment.setRazorpayOrderId(razorpayOrderId);
                System.out.println("✅ Updated Razorpay Order ID: " + razorpayOrderId);
            }
            
            if (razorpayPaymentId != null && !razorpayPaymentId.isEmpty()) {
                payment.setRazorpayPaymentId(razorpayPaymentId);
                System.out.println("✅ Updated Razorpay Payment ID: " + razorpayPaymentId);
            }
            
            if (razorpaySignature != null && !razorpaySignature.isEmpty()) {
                payment.setRazorpaySignature(razorpaySignature);
                System.out.println("✅ Updated Razorpay Signature: " + razorpaySignature.substring(0, Math.min(20, razorpaySignature.length())) + "...");
            }
            
            walletTransactionRepository.save(payment);
            
            System.out.println("✅ Payment " + paymentId + " updated with Razorpay details successfully");
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Payment updated with Razorpay details successfully");
            response.put("paymentId", paymentId);
            response.put("razorpayOrderId", razorpayOrderId);
            response.put("razorpayPaymentId", razorpayPaymentId);
            response.put("updated", true);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error updating payment with Razorpay details: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to update payment: " + e.getMessage()));
        }
    }

    @Operation(summary = "Create missing payment record", description = "Manually create a Payment entity record for existing orders")
    @PostMapping("/create-missing-payment")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> createMissingPaymentRecord(
            @RequestParam Long orderId,
            @RequestParam Long userId,
            @RequestParam String paymentMethod,
            @RequestParam BigDecimal amount,
            @RequestParam String status,
            @RequestParam(required = false) String razorpayOrderId,
            @RequestParam(required = false) String razorpayPaymentId,
            @RequestParam(required = false) String razorpaySignature) {
        
        try {
            // Find the user
            Optional<Users> userOpt = userRepository.findById(userId);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "User not found with ID: " + userId));
            }
            
            Users user = userOpt.get();
            
            // Find the corresponding wallet transaction (this is what the Orders API uses)
            List<WalletTransaction> matchingTransactions = walletTransactionRepository.findAll().stream()
                .filter(t -> t.getId().equals((long) orderId))
                .filter(t -> t.getType() == TransactionType.ORDER_PAYMENT)
                .filter(t -> t.getWallet() != null && t.getWallet().getUser() != null && 
                           t.getWallet().getUser().getUserId().equals(userId))
                .toList();
            
            if (matchingTransactions.isEmpty()) {
                System.err.println("❌ No matching wallet transaction found for order ID: " + orderId);
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "No matching wallet transaction found for order ID: " + orderId,
                    "suggestion", "Please ensure the wallet transaction exists before creating a payment record"
                ));
            }
            
            // Wallet transaction found and validated
            matchingTransactions.get(0);
            
            // Check if a payment already exists for this wallet transaction
            List<com.example.demo.entity.Payment> existingPayments = paymentRepository.findAll().stream()
                .filter(p -> p.getRazorpayOrderId() != null && p.getRazorpayOrderId().equals(razorpayOrderId))
                .toList();
            
            if (!existingPayments.isEmpty()) {
                System.out.println("⚠️ Payment already exists for Razorpay Order ID: " + razorpayOrderId);
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Payment already exists for Razorpay Order ID: " + razorpayOrderId,
                    "existingPaymentId", existingPayments.get(0).getId(),
                    "suggestion", "Use the update endpoint if you need to modify the existing payment"
                ));
            }
            
            // Create the Order entity first (since Payment requires it)
            com.example.demo.entity.Order order = new com.example.demo.entity.Order();
            order.setId((long) orderId);
            order.setUser(user);
            order.setTotalAmount(amount);
            order.setStatus(com.example.demo.entity.enums.OrderStatus.CONFIRMED);
            order.setOrderNumber("ORD" + orderId);
            order = orderRepository.save(order);
            System.out.println("✅ Created Order entity: " + order.getId());
            
            // Create the Payment entity
            com.example.demo.entity.Payment payment = new com.example.demo.entity.Payment();
            payment.setOrder(order);
            payment.setUser(user);
            payment.setPaymentMethod(com.example.demo.entity.enums.PaymentMethod.valueOf(paymentMethod.toUpperCase()));
            payment.setAmount(amount);
            payment.setStatus(status);
            payment.setRazorpayOrderId(razorpayOrderId);
            payment.setRazorpayPaymentId(razorpayPaymentId);
            payment.setRazorpaySignature(razorpaySignature);
            payment.setCreatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
            payment.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
            
            // Save the payment
            com.example.demo.entity.Payment savedPayment = paymentRepository.save(payment);
            
            System.out.println("✅ Missing payment record created successfully with ID: " + savedPayment.getId());
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Missing payment record created successfully");
            response.put("paymentId", savedPayment.getId());
            response.put("orderId", orderId);
            response.put("userId", userId);
            response.put("amount", amount);
            response.put("razorpayOrderId", razorpayOrderId);
            response.put("razorpayPaymentId", razorpayPaymentId);
            response.put("created", true);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error creating missing payment record: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to create payment record: " + e.getMessage()));
        }
    }
}
