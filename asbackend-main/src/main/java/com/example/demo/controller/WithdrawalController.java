package com.example.demo.controller;

import com.example.demo.entity.Users;
import com.example.demo.entity.Wallet;
import com.example.demo.entity.WalletTransaction;
import com.example.demo.entity.WithdrawalRequest;
import com.example.demo.entity.enums.TransactionType;
import com.example.demo.entity.enums.TransactionStatus;
import com.example.demo.entity.enums.WithdrawalStatus;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WalletRepository;
import com.example.demo.repository.WalletTransactionRepository;
import com.example.demo.repository.WithdrawalRequestRepository;
import com.example.demo.service.ActivityLogService;
import com.example.demo.service.WithdrawalService;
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
import java.util.*;

@RestController
@RequestMapping("/api/withdrawals")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173", "https://admin-mlm-production.up.railway.app", "https://asmlmbackend-production.up.railway.app", "https://admin-mlm.netlify.app", "https://asmlm-production.up.railway.app", "https://cqwealth.up.railway.app", "capacitor://localhost", "ionic://localhost"})
@RequiredArgsConstructor
@Tag(name = "Withdrawal Management", description = "Handle withdrawal requests and processing")
public class WithdrawalController {
    
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final WithdrawalRequestRepository withdrawalRequestRepository;
    private final WithdrawalService withdrawalService;
    private final ActivityLogService activityLogService;
    private final JwtService jwtService;
    
    @Operation(summary = "Get all withdrawals", description = "Get all withdrawal requests with filtering")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAllWithdrawals(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            System.out.println("🔍 Fetching withdrawals with filters...");
            
            List<WithdrawalRequest> withdrawals = withdrawalRequestRepository.findAll();
            
            // Apply filters
            if (status != null) {
                withdrawals = withdrawals.stream()
                    .filter(w -> w.getStatus() != null && w.getStatus().toString().equalsIgnoreCase(status))
                    .toList();
            }
            
            if (userId != null) {
                withdrawals = withdrawals.stream()
                    .filter(w -> w.getUser() != null && w.getUser().getUserId().equals(userId))
                    .toList();
            }
            
            // Convert to response format
            List<Map<String, Object>> withdrawalList = new ArrayList<>();
            for (WithdrawalRequest withdrawal : withdrawals) {
                Map<String, Object> withdrawalData = new HashMap<>();
                withdrawalData.put("id", withdrawal.getId());
                withdrawalData.put("amount", withdrawal.getAmount());
                withdrawalData.put("status", withdrawal.getStatus());
                withdrawalData.put("paymentMethod", withdrawal.getPaymentMethod());
                withdrawalData.put("upiId", withdrawal.getUpiId());
                withdrawalData.put("accountNumber", withdrawal.getAccountNumber());
                withdrawalData.put("ifscCode", withdrawal.getIfscCode());
                withdrawalData.put("accountHolderName", withdrawal.getAccountHolderName());
                withdrawalData.put("bankName", withdrawal.getBankName());
                withdrawalData.put("adminNotes", withdrawal.getAdminNotes());
                withdrawalData.put("createdAt", withdrawal.getCreatedAt());
                withdrawalData.put("processedAt", withdrawal.getProcessedAt());
                
                if (withdrawal.getUser() != null) {
                    Users user = withdrawal.getUser();
                    withdrawalData.put("userId", user.getUserId());
                    withdrawalData.put("userName", user.getName());
                    withdrawalData.put("userEmail", user.getEmail());
                    withdrawalData.put("phoneNumber", user.getPhoneNumber());
                }
                
                withdrawalList.add(withdrawalData);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("withdrawals", withdrawalList);
            response.put("total", withdrawalList.size());
            
            System.out.println("✅ Found " + withdrawalList.size() + " withdrawals");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching withdrawals: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch withdrawals: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get specific withdrawal details", description = "Get detailed information for a specific withdrawal request")
    @GetMapping("/user/{userId}/{withdrawalId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, Object>> getWithdrawalDetails(
            @PathVariable Long userId,
            @PathVariable Long withdrawalId,
            @AuthenticationPrincipal Users currentUser,
            HttpServletRequest httpRequest) {
        try {
            System.out.println("🔍 Fetching withdrawal details for user: " + userId + ", withdrawal ID: " + withdrawalId);
            
            // Manual user extraction from JWT token as fallback
            Users user = currentUser;
            if (user == null) {
                System.err.println("❌ Authentication failed: currentUser is null");
                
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
                                user = userOpt.get();
                                System.out.println("✅ Manually extracted user from JWT: " + user.getEmail());
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("❌ Failed to extract user from JWT: " + e.getMessage());
                    }
                }
                
                if (user == null) {
                    return ResponseEntity.status(401).body(Map.of("error", "Authentication failed: User not authenticated"));
                }
            }
            
            // Verify user can only access their own withdrawal details
            if (!user.getUserId().equals(userId)) {
                return ResponseEntity.status(403).body(Map.of("error", "Access denied: Cannot view other users' withdrawal details"));
            }
            
            // Find the specific withdrawal request
            Optional<WithdrawalRequest> withdrawalOpt = withdrawalRequestRepository.findById(withdrawalId);
            if (withdrawalOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            WithdrawalRequest withdrawal = withdrawalOpt.get();
            
            // Verify the withdrawal belongs to the user
            if (!withdrawal.getUser().getUserId().equals(userId)) {
                return ResponseEntity.status(403).body(Map.of("error", "Access denied: Withdrawal does not belong to user"));
            }
            
            // Build detailed response
            Map<String, Object> withdrawalDetails = new HashMap<>();
            withdrawalDetails.put("id", withdrawal.getId());
            withdrawalDetails.put("amount", withdrawal.getAmount());
            withdrawalDetails.put("status", withdrawal.getStatus());
            withdrawalDetails.put("paymentMethod", withdrawal.getPaymentMethod());
            withdrawalDetails.put("upiId", withdrawal.getUpiId());
            withdrawalDetails.put("accountNumber", withdrawal.getAccountNumber());
            withdrawalDetails.put("ifscCode", withdrawal.getIfscCode());
            withdrawalDetails.put("accountHolderName", withdrawal.getAccountHolderName());
            withdrawalDetails.put("bankName", withdrawal.getBankName());
            withdrawalDetails.put("adminNotes", withdrawal.getAdminNotes());
            withdrawalDetails.put("createdAt", withdrawal.getCreatedAt());
            withdrawalDetails.put("updatedAt", withdrawal.getUpdatedAt());
            withdrawalDetails.put("processedAt", withdrawal.getProcessedAt());
            withdrawalDetails.put("processedBy", withdrawal.getProcessedBy());
            
            // Generate transaction ID if not exists
            String transactionId = withdrawal.getTransactionId();
            if (transactionId == null || transactionId.isEmpty()) {
                transactionId = "WD" + withdrawal.getId() + "-" + System.currentTimeMillis();
                withdrawal.setTransactionId(transactionId);
                withdrawalRequestRepository.save(withdrawal);
                System.out.println("✅ Generated transaction ID: " + transactionId);
            }
            withdrawalDetails.put("transactionId", transactionId);
            
            // Add user-friendly status mapping
            String statusDisplay = "Pending";
            String statusColor = "#FFA500"; // Orange for pending
            
            if (withdrawal.getStatus() == WithdrawalStatus.PROCESSING) {
                statusDisplay = "Processing";
                statusColor = "#2196F3"; // Blue for processing
            } else if (withdrawal.getStatus() == WithdrawalStatus.COMPLETED) {
                statusDisplay = "Completed";
                statusColor = "#00C851"; // Green for completed
            } else if (withdrawal.getStatus() == WithdrawalStatus.REJECTED) {
                statusDisplay = "Rejected";
                statusColor = "#FF4444"; // Red for rejected
            }
            
            withdrawalDetails.put("statusDisplay", statusDisplay);
            withdrawalDetails.put("statusColor", statusColor);
            
            // Add account details object
            Map<String, Object> accountDetails = new HashMap<>();
            accountDetails.put("upiId", withdrawal.getUpiId());
            accountDetails.put("accountNumber", withdrawal.getAccountNumber());
            accountDetails.put("ifscCode", withdrawal.getIfscCode());
            accountDetails.put("accountHolderName", withdrawal.getAccountHolderName());
            accountDetails.put("bankName", withdrawal.getBankName());
            withdrawalDetails.put("accountDetails", accountDetails);
            
            // Add processing time calculation
            if (withdrawal.getProcessedAt() != null && withdrawal.getCreatedAt() != null) {
                long processingTimeMs = withdrawal.getProcessedAt().getTime() - withdrawal.getCreatedAt().getTime();
                long processingTimeHours = processingTimeMs / (1000 * 60 * 60);
                long processingTimeMinutes = (processingTimeMs % (1000 * 60 * 60)) / (1000 * 60);
                
                String processingTime = "";
                if (processingTimeHours > 0) {
                    processingTime = processingTimeHours + "h " + processingTimeMinutes + "m";
                } else {
                    processingTime = processingTimeMinutes + " minutes";
                }
                withdrawalDetails.put("processingTime", processingTime);
            }
            
            // Add notes (admin notes)
            withdrawalDetails.put("notes", withdrawal.getAdminNotes());
            
            System.out.println("✅ Withdrawal details retrieved successfully for withdrawal ID: " + withdrawalId);
            return ResponseEntity.ok(withdrawalDetails);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching withdrawal details: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch withdrawal details: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get withdrawal details for admin", description = "Get comprehensive withdrawal details by ID (Admin only)")
    @GetMapping("/{withdrawalId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getWithdrawalDetailsForAdmin(@PathVariable Long withdrawalId) {
        try {
            System.out.println("🔍 Admin fetching withdrawal details for ID: " + withdrawalId);
            
            // Find the withdrawal request
            Optional<WithdrawalRequest> withdrawalOpt = withdrawalRequestRepository.findById(withdrawalId);
            if (withdrawalOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            WithdrawalRequest withdrawal = withdrawalOpt.get();
            
            // Build comprehensive admin response
            Map<String, Object> withdrawalDetails = new HashMap<>();
            
            // Basic withdrawal information
            withdrawalDetails.put("id", withdrawal.getId());
            withdrawalDetails.put("amount", withdrawal.getAmount());
            withdrawalDetails.put("status", withdrawal.getStatus());
            withdrawalDetails.put("paymentMethod", withdrawal.getPaymentMethod());
            withdrawalDetails.put("upiId", withdrawal.getUpiId());
            withdrawalDetails.put("accountNumber", withdrawal.getAccountNumber());
            withdrawalDetails.put("ifscCode", withdrawal.getIfscCode());
            withdrawalDetails.put("accountHolderName", withdrawal.getAccountHolderName());
            withdrawalDetails.put("bankName", withdrawal.getBankName());
            withdrawalDetails.put("adminNotes", withdrawal.getAdminNotes());
            withdrawalDetails.put("createdAt", withdrawal.getCreatedAt());
            withdrawalDetails.put("updatedAt", withdrawal.getUpdatedAt());
            withdrawalDetails.put("processedAt", withdrawal.getProcessedAt());
            withdrawalDetails.put("processedBy", withdrawal.getProcessedBy());
            
            // Generate transaction ID if not exists
            String transactionId = withdrawal.getTransactionId();
            if (transactionId == null || transactionId.isEmpty()) {
                transactionId = "WD" + withdrawal.getId() + "-" + System.currentTimeMillis();
                withdrawal.setTransactionId(transactionId);
                withdrawalRequestRepository.save(withdrawal);
                System.out.println("✅ Generated transaction ID: " + transactionId);
            }
            withdrawalDetails.put("transactionId", transactionId);
            
            // User information
            if (withdrawal.getUser() != null) {
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("userId", withdrawal.getUser().getUserId());
                userInfo.put("name", withdrawal.getUser().getName());
                userInfo.put("email", withdrawal.getUser().getEmail());
                userInfo.put("phoneNumber", withdrawal.getUser().getPhoneNumber());
                userInfo.put("referenceCode", withdrawal.getUser().getReferenceCode());
                userInfo.put("hasPaidActivation", withdrawal.getUser().getHasPaidActivation());
                userInfo.put("isFirstOrder", withdrawal.getUser().getIsFirstOrder());
                userInfo.put("createdAt", withdrawal.getUser().getCreatedAt());
                withdrawalDetails.put("user", userInfo);
            }
            
            // Status information with processing time
            String statusDisplay = "Pending";
            String statusColor = "#FFA500"; // Orange for pending
            
            if (withdrawal.getStatus() == WithdrawalStatus.PROCESSING) {
                statusDisplay = "Processing";
                statusColor = "#2196F3"; // Blue for processing
            } else if (withdrawal.getStatus() == WithdrawalStatus.COMPLETED) {
                statusDisplay = "Completed";
                statusColor = "#00C851"; // Green for completed
            } else if (withdrawal.getStatus() == WithdrawalStatus.REJECTED) {
                statusDisplay = "Rejected";
                statusColor = "#FF4444"; // Red for rejected
            }
            
            withdrawalDetails.put("statusDisplay", statusDisplay);
            withdrawalDetails.put("statusColor", statusColor);
            
            // Processing time calculation
            if (withdrawal.getProcessedAt() != null && withdrawal.getCreatedAt() != null) {
                long processingTimeMs = withdrawal.getProcessedAt().getTime() - withdrawal.getCreatedAt().getTime();
                long processingTimeHours = processingTimeMs / (1000 * 60 * 60);
                long processingTimeMinutes = (processingTimeMs % (1000 * 60 * 60)) / (1000 * 60);
                
                String processingTime = "";
                if (processingTimeHours > 0) {
                    processingTime = processingTimeHours + "h " + processingTimeMinutes + "m";
                } else {
                    processingTime = processingTimeMinutes + " minutes";
                }
                withdrawalDetails.put("processingTime", processingTime);
            }
            
            // Payment details
            Map<String, Object> paymentDetails = new HashMap<>();
            paymentDetails.put("method", withdrawal.getPaymentMethod());
            paymentDetails.put("upiId", withdrawal.getUpiId());
            paymentDetails.put("accountNumber", withdrawal.getAccountNumber());
            paymentDetails.put("ifscCode", withdrawal.getIfscCode());
            paymentDetails.put("accountHolderName", withdrawal.getAccountHolderName());
            paymentDetails.put("bankName", withdrawal.getBankName());
            withdrawalDetails.put("paymentDetails", paymentDetails);
            
            // System information
            Map<String, Object> systemInfo = new HashMap<>();
            systemInfo.put("withdrawalRequestId", withdrawal.getId());
            systemInfo.put("transactionId", transactionId);
            systemInfo.put("processedBy", withdrawal.getProcessedBy());
            systemInfo.put("lastUpdated", System.currentTimeMillis());
            withdrawalDetails.put("system", systemInfo);
            
            System.out.println("✅ Admin withdrawal details retrieved successfully for withdrawal ID: " + withdrawalId);
            return ResponseEntity.ok(withdrawalDetails);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching admin withdrawal details: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch withdrawal details: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Create withdrawal request", description = "Create a new withdrawal request")
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, Object>> createWithdrawal(
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal Users currentUser,
            HttpServletRequest httpRequest) {
        try {
            // Manual user extraction from JWT token as fallback
            Users user = currentUser;
            if (user == null) {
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
                                user = userOpt.get();
                                System.out.println("✅ Manually extracted user from JWT: " + user.getEmail());
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("❌ Failed to extract user from JWT: " + e.getMessage());
                    }
                }
                
                if (user == null) {
                    return ResponseEntity.status(401).body(Map.of("error", "Authentication failed: User not authenticated"));
                }
            }
            
            System.out.println("💰 Creating withdrawal request for user: " + user.getEmail());
            System.out.println("💰 User ID: " + user.getUserId());
            
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String paymentMethod = (String) request.getOrDefault("paymentMethod", "UPI Transfer");
            String upiId = (String) request.getOrDefault("upiId", "");
            String accountNumber = (String) request.getOrDefault("accountNumber", "");
            String ifscCode = (String) request.getOrDefault("ifscCode", "");
            String accountHolderName = (String) request.getOrDefault("accountHolderName", user.getName());
            String bankName = (String) request.getOrDefault("bankName", "");
            
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "Withdrawal amount must be greater than 0"));
            }
            
            // Use WithdrawalService to create the withdrawal request
            WithdrawalRequest withdrawalRequest = withdrawalService.createWithdrawalRequest(
                user.getUserId(),
                amount,
                paymentMethod,
                upiId,
                accountNumber,
                ifscCode,
                accountHolderName,
                bankName
            );
            
            // Log activity
            activityLogService.logUserAction(
                user.getUserId(),
                "WITHDRAWAL_REQUESTED",
                "WITHDRAWAL",
                withdrawalRequest.getId(),
                String.format("Withdrawal request of ₹%s created", amount),
                httpRequest
            );
            
            System.out.println("✅ Withdrawal request created successfully");
            return ResponseEntity.ok(Map.of(
                "message", "Withdrawal request created successfully",
                "withdrawalId", withdrawalRequest.getId(),
                "amount", amount,
                "status", "PENDING",
                "paymentMethod", paymentMethod
            ));
            
        } catch (Exception e) {
            System.err.println("❌ Error creating withdrawal: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to create withdrawal: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Update withdrawal status", description = "Update withdrawal status to pending, processing, completed, or rejected")
    @PutMapping("/{withdrawalId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateWithdrawalStatus(
            @PathVariable Long withdrawalId,
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal Users currentUser,
            HttpServletRequest httpRequest) {
        try {
            System.out.println("🔄 Updating withdrawal status for ID: " + withdrawalId);
            
            String status = request.get("status");
            String reason = request.getOrDefault("reason", "No reason provided");
            
            // Validate status
            if (status == null || (!status.equals("PENDING") && !status.equals("PROCESSING") && 
                !status.equals("COMPLETED") && !status.equals("REJECTED"))) {
                return ResponseEntity.badRequest().body(Map.of("error", 
                    "Status must be PENDING, PROCESSING, COMPLETED, or REJECTED"));
            }
            
            Optional<WithdrawalRequest> withdrawalOpt = withdrawalRequestRepository.findById(withdrawalId);
            if (withdrawalOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            WithdrawalRequest withdrawal = withdrawalOpt.get();
            
            // Get current status for logging
            String currentStatus = withdrawal.getStatus().toString();
            
            // Update status based on new status
            WithdrawalStatus newStatus;
            switch (status.toUpperCase()) {
                case "PENDING":
                    newStatus = WithdrawalStatus.PENDING;
                    break;
                case "PROCESSING":
                    newStatus = WithdrawalStatus.PROCESSING;
                    break;
                case "COMPLETED":
                    newStatus = WithdrawalStatus.COMPLETED;
                    break;
                case "REJECTED":
                    newStatus = WithdrawalStatus.REJECTED;
                    break;
                default:
                    return ResponseEntity.badRequest().body(Map.of("error", "Invalid status"));
            }
            
            withdrawal.setStatus(newStatus);
            withdrawal.setAdminNotes(reason);
            withdrawal.setProcessedBy(currentUser != null ? currentUser.getUserId() : 1L);
            withdrawal.setProcessedAt(new java.sql.Timestamp(System.currentTimeMillis()));
            
            // Balance handling:
            // - Amount was already deducted when the withdrawal was created (PENDING)
            // - On COMPLETED: no wallet change (amount stays deducted) but update wallet transaction status
            // - On REJECTED: refund the amount to the user's wallet
            
            // Update wallet transaction status when marking as COMPLETED
            if ("COMPLETED".equals(status)) {
                Wallet userWallet = walletRepository.findByUser(withdrawal.getUser())
                    .orElseThrow(() -> new RuntimeException("User wallet not found"));
                
                // Update existing wallet transaction status to SUCCESS
                List<WalletTransaction> existingTransactions = walletTransactionRepository.findAll().stream()
                    .filter(t -> t.getWallet().equals(userWallet) && 
                               t.getType() == TransactionType.WITHDRAW && 
                               t.getStatus() == TransactionStatus.PENDING &&
                               t.getRemark().contains("Request ID: " + withdrawalId))
                    .toList();
                
                for (WalletTransaction transaction : existingTransactions) {
                    transaction.setStatus(TransactionStatus.SUCCESS);
                    transaction.setRemark("Withdrawal completed - Request ID: " + withdrawalId);
                    walletTransactionRepository.save(transaction);
                    System.out.println("✅ Updated wallet transaction status to SUCCESS for withdrawal: " + withdrawalId);
                }
            } else if ("REJECTED".equals(status)) {
                Wallet wallet = walletRepository.findByUser(withdrawal.getUser())
                    .orElseThrow(() -> new RuntimeException("User wallet not found"));
                wallet.setWalletBalance(wallet.getWalletBalance().add(withdrawal.getAmount()));
                walletRepository.save(wallet);
                
                // Update wallet transaction status to FAILED
                List<WalletTransaction> existingTransactions = walletTransactionRepository.findAll().stream()
                    .filter(t -> t.getWallet().equals(wallet) && 
                               t.getType() == TransactionType.WITHDRAW && 
                               t.getStatus() == TransactionStatus.PENDING &&
                               t.getRemark().contains("Request ID: " + withdrawalId))
                    .toList();
                
                for (WalletTransaction transaction : existingTransactions) {
                    transaction.setStatus(TransactionStatus.FAILED);
                    transaction.setRemark("Withdrawal rejected - Request ID: " + withdrawalId + ". Reason: " + reason);
                    walletTransactionRepository.save(transaction);
                }
                
                System.out.println("✅ Refunded ₹" + withdrawal.getAmount() + " to user wallet and updated transaction status to FAILED");
            }
            
            withdrawalRequestRepository.save(withdrawal);
            
            // Log activity
            String actionType = "WITHDRAWAL_STATUS_UPDATED";
            
            Long adminId = currentUser != null ? currentUser.getUserId() : 1L;
            activityLogService.logAdminAction(
                adminId,
                actionType,
                "WITHDRAWAL",
                withdrawalId,
                String.format("Withdrawal status changed from %s to %s. Reason: %s", currentStatus, status, reason),
                currentStatus,
                status,
                httpRequest
            );
            
            System.out.println("✅ Withdrawal status updated from " + currentStatus + " to: " + status);
            return ResponseEntity.ok(Map.of(
                "message", "Withdrawal status updated successfully",
                "withdrawalId", withdrawalId,
                "oldStatus", currentStatus,
                "newStatus", status,
                "reason", reason
            ));
            
        } catch (Exception e) {
            System.err.println("❌ Error updating withdrawal status: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to update withdrawal status: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get user withdrawal history", description = "Get withdrawal history for a specific user")
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, Object>> getUserWithdrawals(
            @PathVariable Long userId,
            @AuthenticationPrincipal Users currentUser,
            HttpServletRequest httpRequest) {
        try {
            System.out.println("🔍 Fetching withdrawal history for user: " + userId);
            
            // Manual user extraction from JWT token as fallback
            Users user = currentUser;
            if (user == null) {
                System.err.println("❌ Authentication failed: currentUser is null");
                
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
                                user = userOpt.get();
                                System.out.println("✅ Manually extracted user from JWT: " + user.getEmail());
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("❌ Failed to extract user from JWT: " + e.getMessage());
                    }
                }
                
                if (user == null) {
                    return ResponseEntity.status(401).body(Map.of("error", "Authentication failed: User not authenticated"));
                }
            }
            
            // Verify user can only access their own withdrawal history
            if (!user.getUserId().equals(userId)) {
                return ResponseEntity.status(403).body(Map.of("error", "Access denied: Cannot view other users' withdrawal history"));
            }
            
            List<WithdrawalRequest> userWithdrawals = withdrawalRequestRepository.findAll().stream()
                .filter(w -> w.getUser() != null && w.getUser().getUserId().equals(userId))
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt())) // Sort by newest first
                .toList();
            
            // Convert to response format
            List<Map<String, Object>> withdrawalList = new ArrayList<>();
            for (WithdrawalRequest withdrawal : userWithdrawals) {
                Map<String, Object> withdrawalData = new HashMap<>();
                withdrawalData.put("id", withdrawal.getId());
                withdrawalData.put("amount", withdrawal.getAmount());
                withdrawalData.put("status", withdrawal.getStatus());
                withdrawalData.put("paymentMethod", withdrawal.getPaymentMethod());
                withdrawalData.put("upiId", withdrawal.getUpiId());
                withdrawalData.put("accountNumber", withdrawal.getAccountNumber());
                withdrawalData.put("ifscCode", withdrawal.getIfscCode());
                withdrawalData.put("accountHolderName", withdrawal.getAccountHolderName());
                withdrawalData.put("bankName", withdrawal.getBankName());
                withdrawalData.put("adminNotes", withdrawal.getAdminNotes());
                withdrawalData.put("createdAt", withdrawal.getCreatedAt());
                withdrawalData.put("processedAt", withdrawal.getProcessedAt());
                
                // Generate transaction ID if not exists
                String transactionId = withdrawal.getTransactionId();
                if (transactionId == null || transactionId.isEmpty()) {
                    transactionId = "WD" + withdrawal.getId() + "-" + System.currentTimeMillis();
                    withdrawal.setTransactionId(transactionId);
                    withdrawalRequestRepository.save(withdrawal);
                }
                withdrawalData.put("transactionId", transactionId);
                
                // Add user-friendly status mapping
                String statusDisplay = "Pending";
                String statusColor = "#FFA500"; // Orange for pending
                
                if (withdrawal.getStatus() == WithdrawalStatus.PROCESSING) {
                    statusDisplay = "Processing";
                    statusColor = "#2196F3"; // Blue for processing
                } else if (withdrawal.getStatus() == WithdrawalStatus.COMPLETED) {
                    statusDisplay = "Completed";
                    statusColor = "#00C851"; // Green for completed
                } else if (withdrawal.getStatus() == WithdrawalStatus.REJECTED) {
                    statusDisplay = "Rejected";
                    statusColor = "#FF4444"; // Red for rejected
                }
                
                withdrawalData.put("statusDisplay", statusDisplay);
                withdrawalData.put("statusColor", statusColor);
                
                withdrawalList.add(withdrawalData);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("withdrawals", withdrawalList);
            response.put("total", withdrawalList.size());
            response.put("userId", userId);
            
            System.out.println("✅ Found " + withdrawalList.size() + " withdrawals for user " + userId);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching user withdrawals: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch withdrawal history: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get withdrawal statistics", description = "Get withdrawal statistics for dashboard")
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getWithdrawalStatistics() {
        try {
            System.out.println("📊 Fetching withdrawal statistics...");
            
            List<WithdrawalRequest> allWithdrawals = withdrawalRequestRepository.findAll();
            
            long totalWithdrawals = allWithdrawals.size();
            long pendingWithdrawals = allWithdrawals.stream()
                .filter(w -> WithdrawalStatus.PENDING.equals(w.getStatus()))
                .count();
            long processingWithdrawals = allWithdrawals.stream()
                .filter(w -> WithdrawalStatus.PROCESSING.equals(w.getStatus()))
                .count();
            long completedWithdrawals = allWithdrawals.stream()
                .filter(w -> WithdrawalStatus.COMPLETED.equals(w.getStatus()))
                .count();
            long rejectedWithdrawals = allWithdrawals.stream()
                .filter(w -> WithdrawalStatus.REJECTED.equals(w.getStatus()))
                .count();
            
            BigDecimal totalPendingAmount = allWithdrawals.stream()
                .filter(w -> WithdrawalStatus.PENDING.equals(w.getStatus()))
                .map(WithdrawalRequest::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal totalProcessingAmount = allWithdrawals.stream()
                .filter(w -> WithdrawalStatus.PROCESSING.equals(w.getStatus()))
                .map(WithdrawalRequest::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal totalCompletedAmount = allWithdrawals.stream()
                .filter(w -> WithdrawalStatus.COMPLETED.equals(w.getStatus()))
                .map(WithdrawalRequest::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalWithdrawals", totalWithdrawals);
            stats.put("pendingWithdrawals", pendingWithdrawals);
            stats.put("processingWithdrawals", processingWithdrawals);
            stats.put("completedWithdrawals", completedWithdrawals);
            stats.put("rejectedWithdrawals", rejectedWithdrawals);
            stats.put("totalPendingAmount", totalPendingAmount);
            stats.put("totalProcessingAmount", totalProcessingAmount);
            stats.put("totalCompletedAmount", totalCompletedAmount);
            
            System.out.println("✅ Withdrawal statistics calculated");
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching withdrawal statistics: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch withdrawal statistics: " + e.getMessage()));
        }
    }
}