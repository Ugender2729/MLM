package com.example.demo.service;

import com.example.demo.entity.*;
import com.example.demo.entity.enums.TransactionType;
import com.example.demo.entity.enums.TransactionStatus;
import com.example.demo.entity.enums.WithdrawalStatus;
import com.example.demo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WithdrawalService {
    
    private final WithdrawalRequestRepository withdrawalRequestRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public WithdrawalRequest createWithdrawalRequest(Long userId, BigDecimal amount, String paymentMethod, 
                                                   String upiId, String accountNumber, String ifscCode, 
                                                   String accountHolderName, String bankName) {
        
        // Validate user exists
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Get user's wallet
        Wallet userWallet = walletRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("User wallet not found"));
        
        // Check sufficient balance
        if (userWallet.getWalletBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient wallet balance");
        }
        
        // Check minimum withdrawal amount
        BigDecimal minWithdrawal = new BigDecimal("100");
        if (amount.compareTo(minWithdrawal) < 0) {
            throw new RuntimeException("Minimum withdrawal amount is ₹" + minWithdrawal);
        }
        
        // Deduct amount from wallet balance immediately
        userWallet.setWalletBalance(userWallet.getWalletBalance().subtract(amount));
        walletRepository.save(userWallet);
        
        // Create withdrawal request
        WithdrawalRequest withdrawalRequest = new WithdrawalRequest();
        withdrawalRequest.setUser(user);
        withdrawalRequest.setAmount(amount);
        withdrawalRequest.setPaymentMethod(paymentMethod);
        withdrawalRequest.setUpiId(upiId);
        withdrawalRequest.setAccountNumber(accountNumber);
        withdrawalRequest.setIfscCode(ifscCode);
        withdrawalRequest.setAccountHolderName(accountHolderName);
        withdrawalRequest.setBankName(bankName);
        withdrawalRequest.setStatus(WithdrawalStatus.PENDING);
        
        WithdrawalRequest savedWithdrawalRequest = withdrawalRequestRepository.save(withdrawalRequest);
        
        // Create wallet transaction for tracking
        WalletTransaction transaction = new WalletTransaction();
        transaction.setWallet(userWallet);
        transaction.setAmount(amount);
        transaction.setType(TransactionType.WITHDRAW);
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setRemark("Withdrawal request created - Request ID: " + savedWithdrawalRequest.getId());
        walletTransactionRepository.save(transaction);
        
        return savedWithdrawalRequest;
    }
    
    @Transactional
    public WithdrawalRequest approveWithdrawal(Long withdrawalId, Long adminId, String adminNotes) {
        WithdrawalRequest withdrawalRequest = withdrawalRequestRepository.findById(withdrawalId)
                .orElseThrow(() -> new RuntimeException("Withdrawal request not found"));
        
        if (withdrawalRequest.getStatus() != WithdrawalStatus.PENDING) {
            throw new RuntimeException("Withdrawal request is not in pending status");
        }
        
        withdrawalRequest.setStatus(WithdrawalStatus.PROCESSING);
        withdrawalRequest.setProcessedBy(adminId);
        withdrawalRequest.setProcessedAt(new Timestamp(System.currentTimeMillis()));
        withdrawalRequest.setAdminNotes(adminNotes);
        
        return withdrawalRequestRepository.save(withdrawalRequest);
    }
    
    @Transactional
    public WithdrawalRequest rejectWithdrawal(Long withdrawalId, Long adminId, String adminNotes) {
        WithdrawalRequest withdrawalRequest = withdrawalRequestRepository.findById(withdrawalId)
                .orElseThrow(() -> new RuntimeException("Withdrawal request not found"));
        
        if (withdrawalRequest.getStatus() != WithdrawalStatus.PENDING) {
            throw new RuntimeException("Withdrawal request is not in pending status");
        }
        
        // Get user's wallet and refund the amount
        Wallet userWallet = walletRepository.findByUser(withdrawalRequest.getUser())
                .orElseThrow(() -> new RuntimeException("User wallet not found"));
        
        // Refund the amount to user's wallet
        userWallet.setWalletBalance(userWallet.getWalletBalance().add(withdrawalRequest.getAmount()));
        walletRepository.save(userWallet);
        
        // Update existing wallet transaction status to FAILED
        List<WalletTransaction> existingTransactions = walletTransactionRepository.findAll().stream()
                .filter(t -> t.getWallet().equals(userWallet) && 
                           t.getType() == TransactionType.WITHDRAW && 
                           t.getStatus() == TransactionStatus.PENDING &&
                           t.getRemark().contains("Request ID: " + withdrawalId))
                .toList();
        
        for (WalletTransaction transaction : existingTransactions) {
            transaction.setStatus(TransactionStatus.FAILED);
            transaction.setRemark("Withdrawal rejected - Request ID: " + withdrawalId + ". Reason: " + adminNotes);
            walletTransactionRepository.save(transaction);
        }
        
        withdrawalRequest.setStatus(WithdrawalStatus.REJECTED);
        withdrawalRequest.setProcessedBy(adminId);
        withdrawalRequest.setProcessedAt(new Timestamp(System.currentTimeMillis()));
        withdrawalRequest.setAdminNotes(adminNotes);
        
        return withdrawalRequestRepository.save(withdrawalRequest);
    }
    
    @Transactional
    public WithdrawalRequest processWithdrawal(Long withdrawalId, Long adminId) {
        WithdrawalRequest withdrawalRequest = withdrawalRequestRepository.findById(withdrawalId)
                .orElseThrow(() -> new RuntimeException("Withdrawal request not found"));
        
        if (withdrawalRequest.getStatus() != WithdrawalStatus.PROCESSING) {
            throw new RuntimeException("Withdrawal request is not in processing status");
        }
        
        // Get user's wallet
        Wallet userWallet = walletRepository.findByUser(withdrawalRequest.getUser())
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
        }
        
        // Update withdrawal status
        withdrawalRequest.setStatus(WithdrawalStatus.COMPLETED);
        withdrawalRequest.setProcessedBy(adminId);
        withdrawalRequest.setProcessedAt(new Timestamp(System.currentTimeMillis()));
        
        return withdrawalRequestRepository.save(withdrawalRequest);
    }
    
    public List<WithdrawalRequest> getUserWithdrawals(Long userId) {
        return withdrawalRequestRepository.findByUser_UserIdOrderByCreatedAtDesc(userId);
    }
    
    public List<WithdrawalRequest> getPendingWithdrawals() {
        return withdrawalRequestRepository.findPendingWithdrawals();
    }
    
    public List<WithdrawalRequest> getWithdrawalsByStatus(WithdrawalStatus status) {
        return withdrawalRequestRepository.findByStatusOrderByCreatedAtDesc(status);
    }
    
    public Map<String, Object> getWithdrawalStatistics() {
        List<Object[]> stats = withdrawalRequestRepository.getWithdrawalStatistics();
        Map<String, Object> result = new HashMap<>();
        
        for (Object[] stat : stats) {
            WithdrawalStatus status = (WithdrawalStatus) stat[0];
            Long count = (Long) stat[1];
            Double totalAmount = (Double) stat[2];
            
            result.put(status.toString().toLowerCase() + "Count", count);
            result.put(status.toString().toLowerCase() + "Amount", totalAmount);
        }
        
        return result;
    }
    
    public Optional<WithdrawalRequest> getWithdrawalById(Long withdrawalId) {
        return withdrawalRequestRepository.findById(withdrawalId);
    }
}
