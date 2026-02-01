package com.example.demo.repository;

import com.example.demo.entity.WithdrawalRequest;
import com.example.demo.entity.enums.WithdrawalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WithdrawalRequestRepository extends JpaRepository<WithdrawalRequest, Long> {
    
    List<WithdrawalRequest> findByUser_UserIdOrderByCreatedAtDesc(Long userId);
    
    List<WithdrawalRequest> findByStatusOrderByCreatedAtDesc(WithdrawalStatus status);
    
    @Query("SELECT w FROM WithdrawalRequest w WHERE w.status = 'PENDING' ORDER BY w.createdAt ASC")
    List<WithdrawalRequest> findPendingWithdrawals();
    
    @Query("SELECT w.status, COUNT(w), COALESCE(SUM(w.amount), 0) FROM WithdrawalRequest w GROUP BY w.status")
    List<Object[]> getWithdrawalStatistics();
}
