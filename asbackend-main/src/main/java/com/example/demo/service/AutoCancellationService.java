package com.example.demo.service;

import com.example.demo.entity.WalletTransaction;
import com.example.demo.entity.enums.TransactionStatus;
import com.example.demo.entity.enums.TransactionType;
import com.example.demo.entity.enums.DeliveryStatus;
import com.example.demo.repository.WalletTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 🚨 AUTOMATIC ORDER CANCELLATION SERVICE
 * 
 * This service automatically cancels orders when:
 * 1. Payment status is FAILED (via webhook or scheduled check)
 * 2. Orders are pending payment for more than 30 minutes (expired)
 * 3. Manual cancellation is requested
 */
@Service
@RequiredArgsConstructor
public class AutoCancellationService {

    private final WalletTransactionRepository walletTransactionRepository;

    /**
     * 🔄 SCHEDULED JOB: Check for expired orders every 5 minutes
     * Cancels orders that have been pending payment for more than 30 minutes
     */
    @Scheduled(fixedRate = 300000) // Every 5 minutes (300,000 ms)
    @Transactional
    public void checkAndCancelExpiredOrders() {
        try {
            System.out.println("🔄 Starting scheduled check for expired orders...");
            
            // Calculate cutoff time (30 minutes ago)
            LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(30);
            Timestamp cutoffTimestamp = Timestamp.valueOf(cutoffTime);
            
            // Find orders that are still PENDING and created more than 30 minutes ago
            List<WalletTransaction> expiredOrders = walletTransactionRepository.findAll().stream()
                .filter(txn -> txn.getType() == TransactionType.ORDER_PAYMENT)
                .filter(txn -> txn.getStatus() == TransactionStatus.PENDING)
                .filter(txn -> txn.getCreatedAt() != null && txn.getCreatedAt().before(cutoffTimestamp))
                .filter(txn -> txn.getDeliveryStatus() == null || 
                           txn.getDeliveryStatus() == DeliveryStatus.PENDING)
                .toList();
            
            System.out.println("🔍 Found " + expiredOrders.size() + " expired orders to cancel");
            
            int cancelledCount = 0;
            for (WalletTransaction transaction : expiredOrders) {
                try {
                    // Cancel the expired order
                    cancelOrder(transaction, "Order expired (payment not completed within 30 minutes)");
                    cancelledCount++;
                    
                    System.out.println("✅ Cancelled expired order ID: " + transaction.getId() + 
                                     " (Amount: ₹" + transaction.getAmount() + 
                                     ", Created: " + transaction.getCreatedAt() + ")");
                    
                } catch (Exception e) {
                    System.err.println("❌ Error cancelling expired order ID " + transaction.getId() + ": " + e.getMessage());
                }
            }
            
            if (cancelledCount > 0) {
                System.out.println("🚨 EXPIRED ORDER CANCELLATION COMPLETED");
                System.out.println("📊 Summary:");
                System.out.println("   - Expired Orders Found: " + expiredOrders.size());
                System.out.println("   - Successfully Cancelled: " + cancelledCount);
                System.out.println("   - Cutoff Time: " + cutoffTime);
                System.out.println("   - Delivery Status: CANCELLED");
                System.out.println("   - Transaction Status: FAILED");
            } else {
                System.out.println("ℹ️ No expired orders found to cancel");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error in scheduled order cancellation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 🚨 SCHEDULED JOB: Check for failed payments every 10 minutes
     * Cancels orders where payment status is FAILED but delivery is still PENDING
     */
    @Scheduled(fixedRate = 600000) // Every 10 minutes (600,000 ms)
    @Transactional
    public void checkAndCancelFailedPaymentOrders() {
        try {
            System.out.println("🔄 Starting scheduled check for failed payment orders...");
            
            // Find orders with FAILED payment status but still PENDING delivery
            List<WalletTransaction> failedPaymentOrders = walletTransactionRepository.findAll().stream()
                .filter(txn -> txn.getType() == TransactionType.ORDER_PAYMENT)
                .filter(txn -> txn.getStatus() == TransactionStatus.FAILED)
                .filter(txn -> txn.getDeliveryStatus() == null || 
                           txn.getDeliveryStatus() == DeliveryStatus.PENDING)
                .toList();
            
            System.out.println("🔍 Found " + failedPaymentOrders.size() + " failed payment orders to cancel");
            
            int cancelledCount = 0;
            for (WalletTransaction transaction : failedPaymentOrders) {
                try {
                    // Cancel the failed payment order
                    cancelOrder(transaction, "Payment failed - automatic cancellation");
                    cancelledCount++;
                    
                    System.out.println("✅ Cancelled failed payment order ID: " + transaction.getId() + 
                                     " (Amount: ₹" + transaction.getAmount() + ")");
                    
                } catch (Exception e) {
                    System.err.println("❌ Error cancelling failed payment order ID " + transaction.getId() + ": " + e.getMessage());
                }
            }
            
            if (cancelledCount > 0) {
                System.out.println("🚨 FAILED PAYMENT CANCELLATION COMPLETED");
                System.out.println("📊 Summary:");
                System.out.println("   - Failed Payment Orders Found: " + failedPaymentOrders.size());
                System.out.println("   - Successfully Cancelled: " + cancelledCount);
                System.out.println("   - Delivery Status: CANCELLED");
                System.out.println("   - Transaction Status: FAILED");
            } else {
                System.out.println("ℹ️ No failed payment orders found to cancel");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error in scheduled failed payment cancellation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 🎯 MANUAL CANCELLATION: Cancel a specific order
     * 
     * @param transaction The wallet transaction to cancel
     * @param reason The reason for cancellation
     */
    @Transactional
    public void cancelOrder(WalletTransaction transaction, String reason) {
        try {
            // Update transaction status to FAILED
            transaction.setStatus(TransactionStatus.FAILED);
            
            // Set delivery status to CANCELLED
            transaction.setDeliveryStatus(DeliveryStatus.CANCELLED);
            
            // Update remark to indicate cancellation
            String originalRemark = transaction.getRemark() != null ? transaction.getRemark() : "";
            String cancellationRemark = originalRemark.isEmpty() ? 
                "[AUTO-CANCELLED: " + reason + "]" : 
                originalRemark + " [AUTO-CANCELLED: " + reason + "]";
            transaction.setRemark(cancellationRemark);
            
            // Save the updated transaction
            walletTransactionRepository.save(transaction);
            
            System.out.println("✅ Order cancelled successfully - ID: " + transaction.getId() + 
                             " - Reason: " + reason);
            
        } catch (Exception e) {
            System.err.println("❌ Error cancelling order ID " + transaction.getId() + ": " + e.getMessage());
            throw e;
        }
    }

    /**
     * 🔍 GET CANCELLATION STATISTICS
     * Returns statistics about cancelled orders
     */
    public java.util.Map<String, Object> getCancellationStatistics() {
        try {
            // Get all cancelled orders
            List<WalletTransaction> cancelledOrders = walletTransactionRepository.findAll().stream()
                .filter(txn -> txn.getType() == TransactionType.ORDER_PAYMENT)
                .filter(txn -> txn.getDeliveryStatus() == DeliveryStatus.CANCELLED)
                .toList();
            
            // Calculate statistics
            long totalCancelled = cancelledOrders.size();
            long autoCancelled = cancelledOrders.stream()
                .filter(txn -> txn.getRemark() != null && txn.getRemark().contains("[AUTO-CANCELLED"))
                .count();
            long manualCancelled = totalCancelled - autoCancelled;
            
            // Calculate total cancelled amount
            java.math.BigDecimal totalCancelledAmount = cancelledOrders.stream()
                .map(WalletTransaction::getAmount)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
            
            java.util.Map<String, Object> stats = new java.util.HashMap<>();
            stats.put("totalCancelledOrders", totalCancelled);
            stats.put("autoCancelledOrders", autoCancelled);
            stats.put("manualCancelledOrders", manualCancelled);
            stats.put("totalCancelledAmount", totalCancelledAmount);
            stats.put("lastChecked", java.time.Instant.now().toString());
            
            return stats;
            
        } catch (Exception e) {
            System.err.println("❌ Error getting cancellation statistics: " + e.getMessage());
            return java.util.Map.of("error", "Failed to get statistics: " + e.getMessage());
        }
    }
}
