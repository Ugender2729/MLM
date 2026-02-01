package com.example.demo.service;

import com.example.demo.entity.WalletTransaction;
import com.example.demo.entity.enums.TransactionStatus;
import com.example.demo.entity.enums.TransactionType;
import com.example.demo.repository.WalletTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service to handle order expiry logic
 * Automatically cancels orders that have been pending for more than 30 minutes
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderExpiryService {

    private final WalletTransactionRepository walletTransactionRepository;
    private final ActivityLogService activityLogService;

    /**
     * Scheduled job that runs every 15 minutes
     * Cancels orders that have been pending for more than 30 minutes
     */
    @Scheduled(cron = "0 */15 * * * *") // Every 15 minutes
    @Transactional
    public void expirePendingOrders() {
        try {
            log.info("🕐 Starting order expiry check...");
            
            // Get all pending order payments
            List<WalletTransaction> pendingOrders = walletTransactionRepository.findAll().stream()
                .filter(t -> t.getType() == TransactionType.ORDER_PAYMENT)
                .filter(t -> t.getStatus() == TransactionStatus.PENDING)
                .filter(t -> t.getCreatedAt() != null)
                .toList();
            
            log.info("📊 Found {} pending orders to check", pendingOrders.size());
            
            int expiredCount = 0;
            LocalDateTime thirtyMinutesAgo = LocalDateTime.now().minusMinutes(30);
            
            for (WalletTransaction order : pendingOrders) {
                LocalDateTime createdAt = order.getCreatedAt() != null ? 
                    order.getCreatedAt().toLocalDateTime() : null;
                if (createdAt != null && createdAt.isBefore(thirtyMinutesAgo)) {
                    // Order has been pending for more than 30 minutes
                    order.setStatus(TransactionStatus.FAILED);
                    order.setRemark(order.getRemark() + " - Order expired (payment not completed within 30 minutes)");
                    walletTransactionRepository.save(order);
                    
                    expiredCount++;
                    
                    log.warn("⏰ Order {} expired - created at {}, now {}", 
                        order.getId(), 
                        order.getCreatedAt(), 
                        LocalDateTime.now());
                    
                    // Log activity for the user
                    if (order.getWallet() != null && order.getWallet().getUser() != null) {
                        try {
                            activityLogService.logUserAction(
                                order.getWallet().getUser().getUserId(),
                                "ORDER_EXPIRED",
                                "ORDER",
                                order.getId(),
                                String.format("Order %d expired - payment not completed within 30 minutes", order.getId()),
                                null // No HTTP request in scheduled job
                            );
                        } catch (Exception e) {
                            log.error("Failed to log order expiry activity: {}", e.getMessage());
                        }
                    }
                }
            }
            
            if (expiredCount > 0) {
                log.warn("⏰ Expired {} orders that were pending for more than 30 minutes", expiredCount);
            } else {
                log.info("✅ No orders expired in this check");
            }
            
        } catch (Exception e) {
            log.error("❌ Error in order expiry check: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Manual method to expire a specific order
     * Can be called from API endpoints
     */
    @Transactional
    public void expireOrder(Long orderId, String reason) {
        try {
            WalletTransaction order = walletTransactionRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
            
            if (order.getStatus() != TransactionStatus.PENDING) {
                log.warn("Order {} is not pending, cannot expire. Current status: {}", 
                    orderId, order.getStatus());
                return;
            }
            
            order.setStatus(TransactionStatus.FAILED);
            order.setRemark(order.getRemark() + " - " + reason);
            walletTransactionRepository.save(order);
            
            log.info("✅ Order {} expired manually: {}", orderId, reason);
            
            // Log activity
            if (order.getWallet() != null && order.getWallet().getUser() != null) {
                activityLogService.logUserAction(
                    order.getWallet().getUser().getUserId(),
                    "ORDER_EXPIRED",
                    "ORDER",
                    order.getId(),
                    String.format("Order %d expired: %s", order.getId(), reason),
                    null
                );
            }
            
        } catch (Exception e) {
            log.error("❌ Error expiring order {}: {}", orderId, e.getMessage(), e);
            throw new RuntimeException("Failed to expire order: " + e.getMessage());
        }
    }
    
    /**
     * Get time remaining for an order before it expires
     * Returns minutes remaining, or 0 if already expired
     */
    public long getTimeRemaining(Long orderId) {
        try {
            WalletTransaction order = walletTransactionRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
            
            if (order.getStatus() != TransactionStatus.PENDING || order.getCreatedAt() == null) {
                return 0;
            }
            
            LocalDateTime createdAt = order.getCreatedAt() != null ? 
                order.getCreatedAt().toLocalDateTime() : null;
            if (createdAt == null) {
                return 0;
            }
            LocalDateTime expiryTime = createdAt.plusMinutes(30);
            long minutesRemaining = java.time.Duration.between(LocalDateTime.now(), expiryTime).toMinutes();
            
            return Math.max(0, minutesRemaining);
            
        } catch (Exception e) {
            log.error("❌ Error calculating time remaining for order {}: {}", orderId, e.getMessage());
            return 0;
        }
    }
}

