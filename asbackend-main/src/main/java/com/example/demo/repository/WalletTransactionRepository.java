package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Wallet;
import com.example.demo.entity.WalletTransaction;
import com.example.demo.entity.enums.TransactionStatus;
import com.example.demo.entity.enums.TransactionType;

import java.util.List;

public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {
	boolean existsByWalletAndRemark(Wallet wallet, String remark);

	List<WalletTransaction> findByTypeAndStatus(TransactionType type, TransactionStatus status);
	
	List<WalletTransaction> findByWallet_User_UserIdAndType(Long userId, TransactionType type);

	// Fetch all transactions for a given user (any type/status)
	List<WalletTransaction> findByWallet_User_UserId(Long userId);
	
}
