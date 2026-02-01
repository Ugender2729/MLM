package com.example.demo.controller;

import com.example.demo.entity.ReferralNetwork;
import com.example.demo.entity.ReferralNetwork.CommissionStatus;
import com.example.demo.entity.WalletTransaction;
import com.example.demo.entity.Users;
import com.example.demo.entity.MLMCommissionConfig;
import com.example.demo.entity.enums.TransactionType;
import com.example.demo.service.MLMCommissionService;
import com.example.demo.service.ActivityLogService;
import com.example.demo.repository.WalletTransactionRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.MLMCommissionConfigRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/commissions")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173", "https://admin-mlm-production.up.railway.app", "https://asmlmbackend-production.up.railway.app", "https://admin-mlm.netlify.app", "https://asmlm-production.up.railway.app", "https://cqwealth.up.railway.app", "capacitor://localhost", "ionic://localhost"})
@RequiredArgsConstructor
@Tag(name = "Commission Management", description = "MLM Commission tracking and management")
public class CommissionController {
    
    private final MLMCommissionService mlmCommissionService;
    private final WalletTransactionRepository walletTransactionRepository;
    private final ActivityLogService activityLogService;
    private final UserRepository userRepository;
    private final MLMCommissionConfigRepository commissionConfigRepository;
    
    @Operation(summary = "Get user's commission history", description = "Get all commission records for a specific user")
    @GetMapping("/history/{userId}")
    public ResponseEntity<List<ReferralNetwork>> getUserCommissionHistory(@PathVariable Long userId) {
        try {
            List<ReferralNetwork> commissions = mlmCommissionService.getUserCommissionHistory(userId);
            return ResponseEntity.ok(commissions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @Operation(summary = "Get user's total commission earnings", description = "Get total amount earned by user from commissions")
    @GetMapping("/total/{userId}")
    public ResponseEntity<Map<String, Object>> getUserTotalCommissions(@PathVariable Long userId) {
        try {
            BigDecimal totalCommissions = mlmCommissionService.getUserTotalCommissions(userId);
            BigDecimal pendingCommissions = mlmCommissionService.getUserPendingCommissions(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("totalCommissions", totalCommissions);
            response.put("pendingCommissions", pendingCommissions);
            response.put("totalEarnings", totalCommissions.add(pendingCommissions));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @Operation(summary = "Get user's pending commissions", description = "Get pending commission amount for a user")
    @GetMapping("/pending/{userId}")
    public ResponseEntity<Map<String, Object>> getUserPendingCommissions(@PathVariable Long userId) {
        try {
            BigDecimal pendingCommissions = mlmCommissionService.getUserPendingCommissions(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("pendingCommissions", pendingCommissions);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @Operation(summary = "Get commission statistics", description = "Get detailed commission statistics for a user")
    @GetMapping("/stats/{userId}")
    public ResponseEntity<Map<String, Object>> getCommissionStats(@PathVariable Long userId) {
        try {
            // Get MLM commission data
            BigDecimal totalCommissions = mlmCommissionService.getUserTotalCommissions(userId);
            BigDecimal pendingCommissions = mlmCommissionService.getUserPendingCommissions(userId);
            List<ReferralNetwork> allCommissions = mlmCommissionService.getUserCommissionHistory(userId);
            
            // Get wallet transaction data for legacy referral bonuses
            List<WalletTransaction> walletTransactions = walletTransactionRepository.findByWallet_User_UserIdAndType(userId, TransactionType.REFERRAL_BONUS);
            BigDecimal walletCommissionTotal = walletTransactions.stream()
                    .map(WalletTransaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            // Calculate statistics
            long directReferrals = allCommissions.stream()
                    .filter(c -> c.getReferralLevel() == 1)
                    .count();
            
            long indirectReferrals = allCommissions.stream()
                    .filter(c -> c.getReferralLevel() > 1)
                    .count();
            
            BigDecimal directCommissionTotal = allCommissions.stream()
                    .filter(c -> c.getReferralLevel() == 1)
                    .map(ReferralNetwork::getCommissionAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal indirectCommissionTotal = allCommissions.stream()
                    .filter(c -> c.getReferralLevel() > 1)
                    .map(ReferralNetwork::getCommissionAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            // Combine MLM commissions and wallet transactions
            BigDecimal totalEarnings = totalCommissions.add(pendingCommissions).add(walletCommissionTotal);
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalCommissions", totalCommissions);
            stats.put("pendingCommissions", pendingCommissions);
            stats.put("walletCommissionTotal", walletCommissionTotal);
            stats.put("totalEarnings", totalEarnings);
            stats.put("directReferrals", directReferrals);
            stats.put("indirectReferrals", indirectReferrals);
            stats.put("directCommissionTotal", directCommissionTotal);
            stats.put("indirectCommissionTotal", indirectCommissionTotal);
            stats.put("totalCommissionRecords", allCommissions.size());
            stats.put("walletTransactionCount", walletTransactions.size());
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @Operation(summary = "Get user's commission rates", description = "Get commission rates for a specific user based on their tier and level")
    @GetMapping("/rates/{userId}")
    public ResponseEntity<Map<String, Object>> getUserCommissionRates(@PathVariable Long userId) {
        try {
            // Get user details
            Users user = userRepository.findById(userId).orElse(null);
            if (user == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "User not found"));
            }
            
            // Get user's tier and level
            String tierName = user.getTier() != null ? user.getTier().getName() : "BRONZE";
            Integer levelNumber = user.getLevel() != null ? user.getLevel().getLevelNumber() : 1;
            
            // Get commission configurations for this user's tier and level
            List<MLMCommissionConfig> configs = commissionConfigRepository
                    .findByTierNameAndLevelNumberAndIsActiveTrue(tierName, levelNumber);
            
            // Organize commission rates by level
            Map<String, Object> commissionRates = new HashMap<>();
            commissionRates.put("tierName", tierName);
            commissionRates.put("levelNumber", levelNumber);
            commissionRates.put("userEmail", user.getEmail());
            
            // Add commission rates for each level
            Map<String, BigDecimal> rates = new HashMap<>();
            for (MLMCommissionConfig config : configs) {
                String levelKey = "level" + config.getCommissionLevel();
                rates.put(levelKey, config.getCommissionPercentage());
            }
            commissionRates.put("rates", rates);
            
            // Get the primary commission rate (Level 1 - direct referral)
            BigDecimal primaryRate = rates.getOrDefault("level1", BigDecimal.ZERO);
            commissionRates.put("primaryCommissionRate", primaryRate);
            
            return ResponseEntity.ok(commissionRates);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    // ==================== ADMIN COMMISSION MANAGEMENT ENDPOINTS ====================
    
    @Operation(summary = "Get commission dashboard data", description = "Get dashboard data for admin commission management")
    @GetMapping("/admin/dashboard")
    public ResponseEntity<?> getCommissionDashboard() {
        try {
            Map<String, Object> dashboard = new HashMap<>();
            
            // Get pending commissions count
            List<ReferralNetwork> pendingCommissions = mlmCommissionService.getAllPendingCommissions();
            dashboard.put("pendingCommissions", pendingCommissions.size());
            
            // Get paid commissions count
            List<ReferralNetwork> paidCommissions = mlmCommissionService.getCommissionsByStatus(CommissionStatus.PAID);
            dashboard.put("paidCommissions", paidCommissions.size());
            
            // Get total pending amount
            BigDecimal totalPendingAmount = pendingCommissions.stream()
                    .map(ReferralNetwork::getCommissionAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            dashboard.put("totalPendingAmount", totalPendingAmount);
            
            // Get total paid amount
            BigDecimal totalPaidAmount = paidCommissions.stream()
                    .map(ReferralNetwork::getCommissionAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            dashboard.put("totalPaidAmount", totalPaidAmount);
            
            // Get recent commissions (last 10)
            List<ReferralNetwork> recentCommissions = mlmCommissionService.getRecentCommissions(10);
            dashboard.put("recentCommissions", recentCommissions);
            
            // Calculate unique active users (users who have received at least one paid commission)
            Set<Long> uniqueActiveUsers = paidCommissions.stream()
                    .map(ReferralNetwork::getReferrerUserId)
                    .collect(Collectors.toSet());
            dashboard.put("activeUsers", uniqueActiveUsers.size());
            
            return ResponseEntity.ok(dashboard);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to retrieve dashboard data: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @Operation(summary = "Get all pending commissions", description = "Get all pending commissions for admin review")
    @GetMapping("/admin/pending")
    public ResponseEntity<?> getAllPendingCommissions() {
        try {
            List<ReferralNetwork> pendingCommissions = mlmCommissionService.getAllPendingCommissions();
            return ResponseEntity.ok(pendingCommissions);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to retrieve pending commissions: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @Operation(summary = "Get commissions by status", description = "Get all commissions with specific status")
    @GetMapping("/admin/status/{status}")
    public ResponseEntity<?> getCommissionsByStatus(@PathVariable String status) {
        try {
            CommissionStatus commissionStatus = CommissionStatus.valueOf(status.toUpperCase());
            List<ReferralNetwork> commissions = mlmCommissionService.getCommissionsByStatus(commissionStatus);
            return ResponseEntity.ok(commissions);
        } catch (IllegalArgumentException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Invalid status: " + status + ". Valid statuses are: PENDING, PAID, CANCELLED");
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to retrieve commissions: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @Operation(summary = "Get commission by ID", description = "Get specific commission details by ID")
    @GetMapping("/admin/{commissionId}")
    public ResponseEntity<?> getCommissionById(@PathVariable Long commissionId) {
        try {
            return mlmCommissionService.getCommissionById(commissionId)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to retrieve commission: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @Operation(summary = "Process retroactive commissions", description = "Manually process commissions for existing users who completed payments before commission fix")
    @PostMapping("/admin/process-retroactive")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> processRetroactiveCommissions(
            @RequestParam(required = false) Long userId,
            @AuthenticationPrincipal com.example.demo.entity.Users currentUser,
            jakarta.servlet.http.HttpServletRequest httpRequest) {
        try {
            System.out.println("🔄 Processing retroactive commissions...");
            
            // Find users who have paid activation but no commission records
            List<com.example.demo.entity.Users> usersToProcess = new ArrayList<>();
            
            if (userId != null) {
                // Process specific user
                Optional<com.example.demo.entity.Users> userOpt = userRepository.findById(userId);
                if (userOpt.isPresent()) {
                    usersToProcess.add(userOpt.get());
                } else {
                    return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "error", "User not found with ID: " + userId
                    ));
                }
            } else {
                // Find all users who have paid activation but might be missing commissions
                List<com.example.demo.entity.Users> allUsers = userRepository.findAll();
                for (com.example.demo.entity.Users user : allUsers) {
                    if (Boolean.TRUE.equals(user.getHasPaidActivation()) && user.getReferredByUser() != null) {
                        // Check if this user has any commission transactions
                        List<WalletTransaction> commissionTransactions = walletTransactionRepository.findAll().stream()
                            .filter(t -> t.getWallet() != null && t.getWallet().getUser() != null)
                            .filter(t -> t.getWallet().getUser().getUserId().equals(user.getUserId()))
                            .filter(t -> t.getType() == com.example.demo.entity.enums.TransactionType.COMMISSION)
                            .toList();
                        
                        if (commissionTransactions.isEmpty()) {
                            usersToProcess.add(user);
                            System.out.println("📋 Found user without commissions: " + user.getEmail() + " (ID: " + user.getUserId() + ")");
                        }
                    }
                }
            }
            
            int processedCount = 0;
            int errorCount = 0;
            List<String> processedUsers = new ArrayList<>();
            List<String> errorUsers = new ArrayList<>();
            
            for (com.example.demo.entity.Users user : usersToProcess) {
                try {
                    System.out.println("🎯 Processing retroactive commission for user: " + user.getEmail() + " (ID: " + user.getUserId() + ")");
                    
                    // Find the user's order payment transaction
                    List<WalletTransaction> orderPayments = walletTransactionRepository.findAll().stream()
                        .filter(t -> t.getWallet() != null && t.getWallet().getUser() != null)
                        .filter(t -> t.getWallet().getUser().getUserId().equals(user.getUserId()))
                        .filter(t -> t.getType() == com.example.demo.entity.enums.TransactionType.ORDER_PAYMENT)
                        .filter(t -> t.getStatus() == com.example.demo.entity.enums.TransactionStatus.SUCCESS)
                        .toList();
                    
                    if (orderPayments.isEmpty()) {
                        System.out.println("⚠️ No successful order payments found for user: " + user.getEmail());
                        errorUsers.add(user.getEmail() + " (No order payments)");
                        errorCount++;
                        continue;
                    }
                    
                    WalletTransaction orderPayment = orderPayments.get(0); // Use the first successful payment
                    
                    // Create commission order for MLM calculation
                    com.example.demo.entity.Order commissionOrder = new com.example.demo.entity.Order();
                    commissionOrder.setId(orderPayment.getId());
                    commissionOrder.setUser(user);
                    commissionOrder.setTotalAmount(orderPayment.getAmount());
                    commissionOrder.setStatus(com.example.demo.entity.enums.OrderStatus.CONFIRMED);
                    
                    // Process MLM commissions
                    mlmCommissionService.calculateAndDistributeCommissions(user, commissionOrder);
                    
                    // Update referrer's referral count
                    if (user.getReferredByUser() != null) {
                        com.example.demo.entity.Users referrer = user.getReferredByUser();
                        referrer.setReferralCount(referrer.getReferralCount() + 1);
                        userRepository.save(referrer);
                        System.out.println("✅ Updated referral count for: " + referrer.getEmail());
                    }
                    
                    processedUsers.add(user.getEmail() + " (₹" + orderPayment.getAmount() + ")");
                    processedCount++;
                    System.out.println("✅ Retroactive commission processed for: " + user.getEmail());
                    
                } catch (Exception e) {
                    System.err.println("❌ Error processing retroactive commission for " + user.getEmail() + ": " + e.getMessage());
                    errorUsers.add(user.getEmail() + " (" + e.getMessage() + ")");
                    errorCount++;
                }
            }
            
            // Log activity
            activityLogService.logAdminAction(
                currentUser != null ? currentUser.getUserId() : 1L,
                "COMMISSION_PROCESSED",
                "COMMISSION",
                null,
                String.format("Retroactive commission processing completed. Processed: %d, Errors: %d", processedCount, errorCount),
                null,
                null,
                httpRequest
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Retroactive commission processing completed");
            response.put("processedCount", processedCount);
            response.put("errorCount", errorCount);
            response.put("processedUsers", processedUsers);
            response.put("errorUsers", errorUsers);
            
            System.out.println("✅ Retroactive commission processing completed. Processed: " + processedCount + ", Errors: " + errorCount);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error in retroactive commission processing: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "Failed to process retroactive commissions: " + e.getMessage()
            ));
        }
    }
    
    @Operation(summary = "Update commission status", description = "Approve or reject a commission")
    @PutMapping("/admin/{commissionId}/status")
    public ResponseEntity<Map<String, Object>> updateCommissionStatus(
            @PathVariable Long commissionId,
            @RequestBody Map<String, String> request,
            jakarta.servlet.http.HttpServletRequest httpRequest,
            @AuthenticationPrincipal com.example.demo.entity.Users currentUser) {
        try {
            System.out.println("👤 Current user from security context: " + (currentUser != null ? currentUser.getUserId() + " (" + currentUser.getName() + ")" : "NULL"));
            String status = request.get("status");
            String reason = request.getOrDefault("reason", "No reason provided");
            
            if (status == null || status.trim().isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Status is required");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            CommissionStatus newStatus = CommissionStatus.valueOf(status.toUpperCase());
            boolean success = mlmCommissionService.updateCommissionStatus(commissionId, newStatus, reason);
            
            // Log the activity if successful
            if (success) {
                String actionType = "PAID".equals(newStatus.toString()) ? 
                    com.example.demo.entity.ActivityLog.ActionType.COMMISSION_APPROVED : 
                    com.example.demo.entity.ActivityLog.ActionType.COMMISSION_REJECTED;
                
                activityLogService.logAdminAction(
                    currentUser != null ? currentUser.getUserId() : 1L, // Admin ID from security context (fallback to admin ID 1)
                    actionType,
                    "COMMISSION",
                    commissionId,
                    String.format("Commission %d status changed to %s. Reason: %s", commissionId, newStatus, reason),
                    "PENDING",
                    newStatus.toString(),
                    httpRequest
                );
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("commissionId", commissionId);
            response.put("newStatus", newStatus);
            response.put("reason", reason);
            
            if (success) {
                return ResponseEntity.ok(response);
            } else {
                response.put("error", "Failed to update commission status");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (IllegalArgumentException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Invalid status: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @Operation(summary = "Bulk update commission statuses", description = "Approve or reject multiple commissions at once")
    @PutMapping("/admin/bulk-status")
    public ResponseEntity<Map<String, Object>> bulkUpdateCommissionStatuses(
            @RequestBody Map<String, Object> request) {
        try {
            Object commissionIdsObj = request.get("commissionIds");
            String status = (String) request.get("status");
            String reason = (String) request.getOrDefault("reason", "Bulk update");
            
            if (status == null || status.trim().isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Status is required");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            if (commissionIdsObj == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Commission IDs list is required");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            if (!(commissionIdsObj instanceof List)) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Commission IDs must be a list");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            @SuppressWarnings("unchecked")
            List<Object> commissionIdsList = (List<Object>) commissionIdsObj;
            
            if (commissionIdsList.isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Commission IDs list cannot be empty");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            // Limit bulk operations to prevent system overload
            if (commissionIdsList.size() > 1000) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Bulk operations are limited to 1000 commissions at a time");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            // Convert to List<Long> with validation
            List<Long> commissionIds = new ArrayList<>();
            for (Object id : commissionIdsList) {
                if (id instanceof Number) {
                    commissionIds.add(((Number) id).longValue());
                } else {
                    Map<String, Object> errorResponse = new HashMap<>();
                    errorResponse.put("success", false);
                    errorResponse.put("error", "All commission IDs must be numbers");
                    return ResponseEntity.badRequest().body(errorResponse);
                }
            }
            
            CommissionStatus newStatus = CommissionStatus.valueOf(status.toUpperCase());
            Map<String, Object> result = mlmCommissionService.bulkUpdateCommissionStatuses(
                    commissionIds, newStatus, reason);
            
            result.put("success", true);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Invalid status: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    

    @Operation(summary = "Create commission manually", description = "Create a commission record manually for admin use")
    @PostMapping("/admin/create")
    public ResponseEntity<Map<String, Object>> createCommissionManually(
            @RequestBody Map<String, Object> request,
            jakarta.servlet.http.HttpServletRequest httpRequest,
            @AuthenticationPrincipal com.example.demo.entity.Users currentUser) {
        try {
            System.out.println("🎯 Creating commission manually...");
            
            // Extract request data
            Long referrerUserId = Long.valueOf(request.get("referrerUserId").toString());
            Long referredUserId = Long.valueOf(request.get("referredUserId").toString());
            Integer commissionLevel = Integer.valueOf(request.get("commissionLevel").toString());
            BigDecimal commissionAmount = new BigDecimal(request.get("commissionAmount").toString());
            BigDecimal orderAmount = new BigDecimal(request.get("orderAmount").toString());
            String description = (String) request.getOrDefault("description", "Manual commission creation");
            
            System.out.println("📋 Commission Details:");
            System.out.println("  Referrer User ID: " + referrerUserId);
            System.out.println("  Referred User ID: " + referredUserId);
            System.out.println("  Commission Level: " + commissionLevel);
            System.out.println("  Commission Amount: " + commissionAmount);
            System.out.println("  Order Amount: " + orderAmount);
            
            // Validate required fields
            if (referrerUserId == null || referredUserId == null || commissionAmount == null || orderAmount == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Missing required fields: referrerUserId, referredUserId, commissionAmount, orderAmount");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            // Create commission via MLM service
            boolean success = mlmCommissionService.createManualCommission(
                referrerUserId, 
                referredUserId, 
                commissionLevel, 
                commissionAmount, 
                orderAmount, 
                description
            );
            
            if (success) {
                // Log the activity
                activityLogService.logAdminAction(
                    currentUser != null ? currentUser.getUserId() : 1L,
                    com.example.demo.entity.ActivityLog.ActionType.COMMISSION_CREATED,
                    "COMMISSION",
                    null,
                    String.format("Manual commission created: User %d → User %d, Amount: ₹%s", 
                        referrerUserId, referredUserId, commissionAmount),
                    "NONE",
                    "PENDING",
                    httpRequest
                );
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Commission created successfully");
                response.put("referrerUserId", referrerUserId);
                response.put("referredUserId", referredUserId);
                response.put("commissionAmount", commissionAmount);
                response.put("orderAmount", orderAmount);
                response.put("commissionLevel", commissionLevel);
                response.put("status", "PENDING");
                
                System.out.println("✅ Commission created successfully!");
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Failed to create commission");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error creating commission: " + e.getMessage());
            e.printStackTrace();
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to create commission: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @Operation(summary = "Get monthly revenue data", description = "Get commission revenue data for the last 6 months")
    @GetMapping("/monthly-revenue")
    public ResponseEntity<?> getMonthlyRevenue() {
        try {
            List<Map<String, Object>> monthlyData = new ArrayList<>();
            
            // Get last 6 months
            LocalDate now = LocalDate.now();
            DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMM");
            
            // Debug: Get all PAID commissions first
            List<ReferralNetwork> allPaidCommissions = mlmCommissionService.getCommissionsByStatus(CommissionStatus.PAID);
            System.out.println("🔍 DEBUG: Total PAID commissions found: " + allPaidCommissions.size());
            for (ReferralNetwork comm : allPaidCommissions) {
                System.out.println("🔍 DEBUG: PAID Commission - Amount: " + comm.getCommissionAmount() + 
                    ", Created: " + comm.getCreatedAt() + 
                    ", Status: " + comm.getCommissionStatus());
            }
            
            // Alternative approach: Distribute PAID commissions across months
            BigDecimal totalPaidAmount = allPaidCommissions.stream()
                .map(ReferralNetwork::getCommissionAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            System.out.println("🔍 DEBUG: Total PAID amount: " + totalPaidAmount);
            
            for (int i = 5; i >= 0; i--) {
                LocalDate month = now.minusMonths(i);
                String monthName = month.format(monthFormatter);
                
                // Get commissions for this month
                List<ReferralNetwork> monthCommissions = mlmCommissionService.getCommissionsByMonth(
                    month.getYear(), month.getMonthValue()
                );
                
                System.out.println("🔍 DEBUG: Month " + monthName + " - Found " + monthCommissions.size() + " commissions");
                
                // Calculate total amount for this month
                BigDecimal monthTotal = monthCommissions.stream()
                    .filter(comm -> comm.getCommissionStatus() == CommissionStatus.PAID)
                    .map(ReferralNetwork::getCommissionAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                System.out.println("🔍 DEBUG: Month " + monthName + " - PAID amount: " + monthTotal);
                
                Map<String, Object> monthData = new HashMap<>();
                monthData.put("month", monthName);
                monthData.put("amount", monthTotal);
                monthlyData.add(monthData);
            }
            
            return ResponseEntity.ok(monthlyData);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to fetch monthly revenue: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}
