package com.example.demo.service;

import com.example.demo.entity.*;
import com.example.demo.entity.ReferralNetwork.CommissionStatus;
import com.example.demo.entity.enums.TransactionType;
import com.example.demo.entity.enums.TransactionStatus;
import com.example.demo.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.time.LocalDateTime;
import java.time.YearMonth;

@Service
@RequiredArgsConstructor
@Slf4j
public class MLMCommissionService {
    
    private final ReferralNetworkRepository referralNetworkRepository;
    private final MLMCommissionConfigRepository commissionConfigRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final UserRepository userRepository;
    
    /**
     * Calculate and distribute MLM commissions when a user makes a purchase
     */
    public void calculateAndDistributeCommissions(Users purchaser, Order order) {
        // Input validation
        if (purchaser == null) {
            log.error("❌ Cannot calculate commissions: purchaser is null");
            return;
        }
        
        if (order == null) {
            log.error("❌ Cannot calculate commissions: order is null for user: {}", purchaser.getEmail());
            return;
        }
        
        if (order.getTotalAmount() == null || order.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            log.error("❌ Cannot calculate commissions: invalid order amount {} for user: {}", 
                    order.getTotalAmount(), purchaser.getEmail());
            return;
        }
        
        // 🚨 DUPLICATE PREVENTION: Check if commissions already exist for this order
        List<ReferralNetwork> existingCommissions = referralNetworkRepository.findByOrderId(order.getId());
        if (!existingCommissions.isEmpty()) {
            log.warn("⚠️ Commissions already exist for order {} - skipping duplicate calculation. Found {} existing commissions.", 
                    order.getId(), existingCommissions.size());
            System.out.println("⚠️ DUPLICATE PREVENTION: Commissions already exist for order " + order.getId() + 
                             " - Found " + existingCommissions.size() + " existing commissions. Skipping calculation.");
            return;
        }
        
        log.info("🎯 Starting MLM commission calculation for user: {} (Order: {})", 
                purchaser.getEmail(), order.getId());
        
        System.out.println("🎯 MLM DEBUG: Starting commission calculation...");
        System.out.println("🎯 MLM DEBUG: Purchaser: " + purchaser.getEmail() + " (ID: " + purchaser.getUserId() + ")");
        System.out.println("🎯 MLM DEBUG: Order ID: " + order.getId() + ", Amount: " + order.getTotalAmount());
        
        // Get the referrer to start the upline calculation
        Users referrer = purchaser.getReferredByUser();
        if (referrer == null) {
            log.warn("⚠️ No referrer found for user: {}", purchaser.getEmail());
            System.out.println("❌ MLM DEBUG: No referrer found - EXITING");
            return;
        }
        
        System.out.println("🎯 MLM DEBUG: Referrer: " + referrer.getEmail() + " (ID: " + referrer.getUserId() + ")");
        
        // Calculate commissions for each level in the upline
        // Each person in the upline gets commission based on THEIR OWN tier/level
        calculateUplineCommissions(purchaser, order, 1);
        
        log.info("✅ MLM commission calculation completed for user: {}", purchaser.getEmail());
    }
    
    /**
     * Recursively calculate commissions for upline network
     * Each person in the upline gets commission based on THEIR OWN tier/level
     */
    private void calculateUplineCommissions(Users currentUser, Order order, int currentLevel) {
        
        // Safety check to prevent infinite recursion
        if (currentLevel > 10) {
            log.warn("⚠️ Stopping commission calculation at level {} to prevent infinite recursion", currentLevel);
            return;
        }
        
        // Find the referrer (upline)
        Users referrer = currentUser.getReferredByUser();
        if (referrer == null) {
            log.debug("🔚 No referrer found for level {}", currentLevel);
            return;
        }
        
        // Get the referrer's tier and level to determine THEIR commission rates
        String tierName = referrer.getTier() != null ? referrer.getTier().getName() : "BRONZE";
        Integer levelNumber = referrer.getLevel() != null ? referrer.getLevel().getLevelNumber() : 1;
        
        System.out.println("🎯 MLM DEBUG: Level " + currentLevel + " - Referrer: " + referrer.getEmail() + 
                          " (ID: " + referrer.getUserId() + ") Tier: " + tierName + ", Level: " + levelNumber);
        
        // Find commission configuration for THIS referrer's tier/level
        List<MLMCommissionConfig> commissionConfigs = commissionConfigRepository
                .findByTierNameAndLevelNumberAndIsActiveTrue(tierName, levelNumber);
        
        if (commissionConfigs.isEmpty()) {
            log.debug("⚠️ No commission config found for referrer {} (tier: {}, level: {})", 
                    referrer.getEmail(), tierName, levelNumber);
            // Continue to next level even if no config for this referrer
            calculateUplineCommissions(referrer, order, currentLevel + 1);
            return;
        }
        
        // Find commission config for this specific level (1=direct, 2=indirect, etc.)
        Optional<MLMCommissionConfig> configOpt = commissionConfigs.stream()
                .filter(config -> config.getCommissionLevel().equals(currentLevel))
                .findFirst();
        
        if (configOpt.isEmpty()) {
            log.debug("⚠️ No commission config for level {} for referrer {} (tier: {}, level: {})", 
                    currentLevel, referrer.getEmail(), tierName, levelNumber);
            // Continue to next level even if no config for this level
            calculateUplineCommissions(referrer, order, currentLevel + 1);
            return;
        }
        
        MLMCommissionConfig config = configOpt.get();
        
        // Calculate commission amount
        BigDecimal commissionAmount = order.getTotalAmount()
                .multiply(config.getCommissionPercentage())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        
        log.info("💰 Level {} commission: {}% = ₹{} for referrer: {} (tier: {}, level: {})", 
                currentLevel, config.getCommissionPercentage(), commissionAmount, 
                referrer.getEmail(), tierName, levelNumber);
        
        // Create referral network record
        ReferralNetwork referralNetwork = ReferralNetwork.builder()
                .referrerUserId(referrer.getUserId())
                .referredUserId(currentUser.getUserId())
                .referralLevel(currentLevel)
                .commissionPercentage(config.getCommissionPercentage())
                .commissionAmount(commissionAmount)
                .orderId(order.getId())
                .orderAmount(order.getTotalAmount())
                .commissionStatus(CommissionStatus.PENDING)
                .build();
        
        referralNetworkRepository.save(referralNetwork);
        
        // Do NOT credit wallet here. Commission will be credited only after admin approval.
        
        // Recursively process next level
        calculateUplineCommissions(referrer, order, currentLevel + 1);
    }
    
    /**
     * Add commission to user's wallet
     */
    @Transactional
    private void addCommissionToWallet(Users user, BigDecimal amount, int level, Long orderId) {
        try {
            // Get or create wallet with proper synchronization
            Wallet wallet = walletRepository.findByUser(user)
                    .orElseGet(() -> {
                        // Double-check pattern to avoid race conditions
                        return walletRepository.findByUser(user)
                                .orElseGet(() -> {
                                    Wallet newWallet = new Wallet();
                                    newWallet.setUser(user);
                                    newWallet.setWalletBalance(BigDecimal.ZERO);
                                    return walletRepository.save(newWallet);
                                });
                    });
            
            // Add commission to wallet balance
            wallet.setWalletBalance(wallet.getWalletBalance().add(amount));
            walletRepository.save(wallet);
            
            // Create wallet transaction record
            WalletTransaction transaction = new WalletTransaction();
            transaction.setWallet(wallet);
            transaction.setAmount(amount);
            transaction.setType(TransactionType.COMMISSION);
            transaction.setStatus(TransactionStatus.SUCCESS);
            transaction.setRemark(String.format("MLM Commission Level %d for Order #%d", level, orderId));
            transaction.setMetaFromUserId(user.getUserId());
            
            walletTransactionRepository.save(transaction);
            
            log.info("✅ Added ₹{} commission to wallet for user: {} (Level {})", 
                    amount, user.getEmail(), level);
            
        } catch (Exception e) {
            log.error("❌ Error adding commission to wallet for user: {} - {}", 
                    user.getEmail(), e.getMessage());
        }
    }
    
    /**
     * Get user's commission history
     */
    public List<ReferralNetwork> getUserCommissionHistory(Long userId) {
        return referralNetworkRepository.findByReferrerUserIdOrderByCreatedAtDesc(userId);
    }
    
    /**
     * Get user's total commission earnings
     */
    public BigDecimal getUserTotalCommissions(Long userId) {
        return referralNetworkRepository.getTotalPaidCommissions(userId);
    }
    
    /**
     * Get user's pending commissions
     */
    public BigDecimal getUserPendingCommissions(Long userId) {
        return referralNetworkRepository.getTotalPendingCommissions(userId);
    }
    
    /**
     * Update commission status (for admin approval/rejection)
     */
    @Transactional
    public boolean updateCommissionStatus(Long commissionId, CommissionStatus newStatus, String reason) {
        try {
            Optional<ReferralNetwork> commissionOpt = referralNetworkRepository.findById(commissionId);
            if (commissionOpt.isEmpty()) {
                log.warn("⚠️ Commission not found with ID: {}", commissionId);
                return false;
            }
            
            ReferralNetwork commission = commissionOpt.get();
            CommissionStatus oldStatus = commission.getCommissionStatus();
            
            // Validate status transition
            if (!isValidStatusTransition(oldStatus, newStatus)) {
                log.warn("⚠️ Invalid status transition from {} to {} for commission ID: {}", 
                        oldStatus, newStatus, commissionId);
                return false;
            }
            
            commission.setCommissionStatus(newStatus);
            referralNetworkRepository.save(commission);
            
            // On approval, credit the commission to the referrer's wallet
            if (newStatus == CommissionStatus.PAID) {
                try {
                    Users referrer = userRepository.findById(commission.getReferrerUserId())
                            .orElseThrow(() -> new RuntimeException("Referrer user not found: " + commission.getReferrerUserId()));
                    addCommissionToWallet(referrer, commission.getCommissionAmount(), commission.getReferralLevel(), commission.getOrderId());
                } catch (Exception creditEx) {
                    log.error("❌ Failed to credit wallet on commission approval (ID {}): {}", commissionId, creditEx.getMessage());
                    return false;
                }
            }
            
            log.info("✅ Commission status updated: ID {} from {} to {} (Reason: {})", 
                    commissionId, oldStatus, newStatus, reason);
            
            return true;
        } catch (Exception e) {
            log.error("❌ Error updating commission status for ID {}: {}", commissionId, e.getMessage());
            return false;
        }
    }
    
    /**
     * Bulk update commission statuses
     */
    public Map<String, Object> bulkUpdateCommissionStatuses(List<Long> commissionIds, 
                                                           CommissionStatus newStatus, 
                                                           String reason) {
        Map<String, Object> result = new HashMap<>();
        List<Long> successful = new ArrayList<>();
        List<Long> failed = new ArrayList<>();
        
        for (Long commissionId : commissionIds) {
            if (updateCommissionStatus(commissionId, newStatus, reason)) {
                successful.add(commissionId);
            } else {
                failed.add(commissionId);
            }
        }
        
        result.put("successful", successful);
        result.put("failed", failed);
        result.put("totalProcessed", commissionIds.size());
        result.put("successCount", successful.size());
        result.put("failureCount", failed.size());
        
        log.info("📊 Bulk commission update completed: {}/{} successful", 
                successful.size(), commissionIds.size());
        
        return result;
    }
    
    /**
     * Get all pending commissions (for admin review)
     */
    public List<ReferralNetwork> getAllPendingCommissions() {
        return referralNetworkRepository.findByCommissionStatus(CommissionStatus.PENDING);
    }
    
    /**
     * Get commissions by status
     */
    public List<ReferralNetwork> getCommissionsByStatus(CommissionStatus status) {
        return referralNetworkRepository.findByCommissionStatus(status);
    }
    
    /**
     * Get commission by ID
     */
    public Optional<ReferralNetwork> getCommissionById(Long commissionId) {
        return referralNetworkRepository.findById(commissionId);
    }
    
    /**
     * Get total pending commission amount across all users
     */
    public BigDecimal getTotalPendingCommissionsAmount() {
        return referralNetworkRepository.getGlobalTotalPendingCommissions();
    }
    
    /**
     * Get total paid commission amount across all users
     */
    public BigDecimal getTotalPaidCommissionsAmount() {
        return referralNetworkRepository.getGlobalTotalPaidCommissions();
    }
    
    /**
     * Validate status transition
     */
    private boolean isValidStatusTransition(CommissionStatus from, CommissionStatus to) {
        // Define valid transitions
        switch (from) {
            case PENDING:
                return to == CommissionStatus.PAID || to == CommissionStatus.CANCELLED;
            case PAID:
                return false; // Cannot change from PAID
            case CANCELLED:
                return false; // Cannot change from CANCELLED
            default:
                return false;
        }
    }

    /**
     * Get commissions by month for revenue analysis
     */
    public List<ReferralNetwork> getCommissionsByMonth(int year, int month) {
        try {
            YearMonth yearMonth = YearMonth.of(year, month);
            LocalDateTime startOfMonth = yearMonth.atDay(1).atStartOfDay();
            LocalDateTime endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59);
            
            return referralNetworkRepository.findByCreatedAtBetween(startOfMonth, endOfMonth);
        } catch (Exception e) {
            log.error("❌ Error fetching commissions for month {}/{}: {}", year, month, e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Get recent commissions for dashboard
     */
    public List<ReferralNetwork> getRecentCommissions(int limit) {
        try {
            return referralNetworkRepository.findTop10ByOrderByCreatedAtDesc();
        } catch (Exception e) {
            log.error("❌ Error fetching recent commissions: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Create a commission manually for admin use
     */
    @Transactional
    public boolean createManualCommission(Long referrerUserId, Long referredUserId, Integer commissionLevel, 
                                         BigDecimal commissionAmount, BigDecimal orderAmount, String description) {
        try {
            log.info("🎯 Creating manual commission: User {} → User {}, Amount: ₹{}", 
                referrerUserId, referredUserId, commissionAmount);
            
            // Validate input
            if (referrerUserId == null || referredUserId == null || commissionAmount == null || orderAmount == null) {
                log.error("❌ Invalid input parameters for manual commission creation");
                return false;
            }
            
            if (commissionAmount.compareTo(BigDecimal.ZERO) <= 0 || orderAmount.compareTo(BigDecimal.ZERO) <= 0) {
                log.error("❌ Commission amount and order amount must be positive");
                return false;
            }
            
            // Get referrer user
            Optional<Users> referrerOpt = userRepository.findById(referrerUserId);
            if (referrerOpt.isEmpty()) {
                log.error("❌ Referrer user not found with ID: {}", referrerUserId);
                return false;
            }
            Users referrer = referrerOpt.get();
            
            // Get referred user
            Optional<Users> referredOpt = userRepository.findById(referredUserId);
            if (referredOpt.isEmpty()) {
                log.error("❌ Referred user not found with ID: {}", referredUserId);
                return false;
            }
            Users referred = referredOpt.get();
            
            // Check if commission already exists for this referral
            List<ReferralNetwork> existingCommissions = referralNetworkRepository.findByReferrerUserIdAndReferredUserIdAndReferralLevel(
                referrerUserId, referredUserId, commissionLevel);
            
            if (!existingCommissions.isEmpty()) {
                log.warn("⚠️ Commission already exists for User {} → User {} at level {}", 
                    referrerUserId, referredUserId, commissionLevel);
                return false;
            }
            
            // Create commission record
            ReferralNetwork commission = new ReferralNetwork();
            commission.setReferrerUserId(referrerUserId);
            commission.setReferredUserId(referredUserId);
            commission.setReferralLevel(commissionLevel);
            commission.setCommissionAmount(commissionAmount);
            commission.setOrderAmount(orderAmount);
            commission.setCommissionPercentage(commissionAmount.divide(orderAmount, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)));
            commission.setCommissionStatus(CommissionStatus.PENDING);
            commission.setOrderId(0L); // Set a default order ID for manual commissions
            // Note: createdAt and updatedAt are automatically set by @CreationTimestamp and @UpdateTimestamp
            
            // Save commission
            ReferralNetwork savedCommission = referralNetworkRepository.save(commission);
            
            log.info("✅ Manual commission created successfully with ID: {}", savedCommission.getId());
            log.info("📋 Commission Details:");
            log.info("  Referrer: {} ({})", referrer.getName(), referrer.getEmail());
            log.info("  Referred: {} ({})", referred.getName(), referred.getEmail());
            log.info("  Level: {}", commissionLevel);
            log.info("  Amount: ₹{}", commissionAmount);
            log.info("  Order Amount: ₹{}", orderAmount);
            log.info("  Percentage: {}%", commission.getCommissionPercentage());
            log.info("  Status: {}", CommissionStatus.PENDING);
            
            return true;
            
        } catch (Exception e) {
            log.error("❌ Error creating manual commission: {}", e.getMessage(), e);
            return false;
        }
    }
}
