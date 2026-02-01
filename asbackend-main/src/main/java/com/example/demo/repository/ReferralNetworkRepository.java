package com.example.demo.repository;

import com.example.demo.entity.ReferralNetwork;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.time.LocalDateTime;

@Repository
public interface ReferralNetworkRepository extends JpaRepository<ReferralNetwork, Long> {
    
    List<ReferralNetwork> findByReferrerUserIdOrderByCreatedAtDesc(Long referrerUserId);
    
    List<ReferralNetwork> findByReferredUserIdOrderByCreatedAtDesc(Long referredUserId);
    
    List<ReferralNetwork> findByReferrerUserIdAndCommissionStatus(Long referrerUserId, ReferralNetwork.CommissionStatus status);
    
    @Query("SELECT COALESCE(SUM(rn.commissionAmount), 0) FROM ReferralNetwork rn WHERE rn.referrerUserId = :userId AND rn.commissionStatus = 'PAID'")
    BigDecimal getTotalPaidCommissions(@Param("userId") Long userId);
    
    @Query("SELECT COALESCE(SUM(rn.commissionAmount), 0) FROM ReferralNetwork rn WHERE rn.referrerUserId = :userId AND rn.commissionStatus = 'PENDING'")
    BigDecimal getTotalPendingCommissions(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(rn) FROM ReferralNetwork rn WHERE rn.referrerUserId = :userId AND rn.referralLevel = 1")
    Long getDirectReferralCount(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(rn) FROM ReferralNetwork rn WHERE rn.referrerUserId = :userId")
    Long getTotalReferralCount(@Param("userId") Long userId);
    
    List<ReferralNetwork> findByCommissionStatus(ReferralNetwork.CommissionStatus status);
    
    @Query("SELECT COALESCE(SUM(rn.commissionAmount), 0) FROM ReferralNetwork rn WHERE rn.commissionStatus = 'PENDING'")
    BigDecimal getGlobalTotalPendingCommissions();
    
    @Query("SELECT COALESCE(SUM(rn.commissionAmount), 0) FROM ReferralNetwork rn WHERE rn.commissionStatus = 'PAID'")
    BigDecimal getGlobalTotalPaidCommissions();
    
    List<ReferralNetwork> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    
    List<ReferralNetwork> findTop10ByOrderByCreatedAtDesc();
    
    List<ReferralNetwork> findByOrderId(Long orderId);
    
    List<ReferralNetwork> findByReferrerUserIdAndReferredUserIdAndReferralLevel(Long referrerUserId, Long referredUserId, Integer referralLevel);
}


