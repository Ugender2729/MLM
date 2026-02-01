package com.example.demo.service;

import com.example.demo.entity.Users;
import com.example.demo.entity.Wallet;
import com.example.demo.entity.WalletTransaction;
import com.example.demo.entity.WithdrawalRequest;
import com.example.demo.entity.Product;
import com.example.demo.entity.MLMCommissionConfig;
import com.example.demo.entity.UserReward;
import com.example.demo.entity.enums.Role;
import com.example.demo.entity.enums.TransactionStatus;
import com.example.demo.entity.enums.TransactionType;
import com.example.demo.entity.enums.WithdrawalStatus;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WalletRepository;
import com.example.demo.repository.WalletTransactionRepository;
import com.example.demo.repository.WithdrawalRequestRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.MLMCommissionConfigRepository;
import com.example.demo.repository.UserRewardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class AdminService {

	private final UserRepository userRepository;
	private final WalletTransactionRepository walletTransactionRepository;
	private final WalletRepository walletRepository;
	private final WithdrawalRequestRepository withdrawalRequestRepository;
	private final ProductRepository productRepository;
	private final MLMCommissionConfigRepository mlmCommissionConfigRepository;
	private final UserRewardRepository userRewardRepository;

	public List<WalletTransaction> getPendingReferralBonuses() {
		return walletTransactionRepository.findByTypeAndStatus(TransactionType.REFERRAL_BONUS,
				TransactionStatus.PENDING);
	}

	@Transactional
	public String approveReferralBonus(Long transactionId, Long adminId) {
		// ✅ Ensure the approver is actually an admin
		Users admin = userRepository.findById(adminId).orElseThrow(() -> new RuntimeException("Admin not found"));

		if (admin.getRole() != Role.ADMIN) {
			throw new RuntimeException("User is not an admin");
		}

		// ✅ Fetch the referral bonus transaction
		WalletTransaction transaction = walletTransactionRepository.findById(transactionId)
				.orElseThrow(() -> new RuntimeException("Transaction not found"));

		if (transaction.getType() != TransactionType.REFERRAL_BONUS) {
			throw new RuntimeException("Transaction is not a referral bonus");
		}

		if (transaction.getStatus() != TransactionStatus.PENDING) {
			throw new RuntimeException("Transaction is not pending approval");
		}

		// ✅ Get target user's wallet (referral bonus receiver)
		Wallet userWallet = transaction.getWallet();
		if (userWallet == null) {
			throw new RuntimeException("Wallet not found for transaction");
		}

		// ✅ Get admin wallet (funds source)
		Wallet adminWallet = walletRepository.findAdminWallet()
				.orElseThrow(() -> new RuntimeException("Admin wallet not found"));

		// Check if admin wallet has enough balance
		if (adminWallet.getWalletBalance().compareTo(transaction.getAmount()) < 0) {
			throw new RuntimeException("Admin wallet does not have enough balance");
		}

		// 1️⃣ Deduct from Admin Wallet
		adminWallet.setWalletBalance(adminWallet.getWalletBalance().subtract(transaction.getAmount()));
		walletRepository.save(adminWallet);

		// Record admin debit transaction
		WalletTransaction adminTxn = new WalletTransaction();
		adminTxn.setWallet(adminWallet);
		adminTxn.setAmount(transaction.getAmount().negate()); // negative for debit
		adminTxn.setType(TransactionType.REFERRAL_BONUS);
		adminTxn.setStatus(TransactionStatus.SUCCESS);
		adminTxn.setRemark("Referral bonus paid to user wallet ID: " + userWallet.getId());
		walletTransactionRepository.save(adminTxn);

		// 2️⃣ Credit to User Wallet
		userWallet.setWalletBalance(userWallet.getWalletBalance().add(transaction.getAmount()));
		walletRepository.save(userWallet);

		// Update original transaction as approved
		transaction.setStatus(TransactionStatus.SUCCESS);
		transaction.setRemark(transaction.getRemark().replace("(Awaiting admin approval)",
				"(Approved by admin: " + admin.getName() + ")"));
		walletTransactionRepository.save(transaction);

		return "Referral bonus approved and credited to user's wallet";
	}

	@Transactional
	public String rejectReferralBonus(Long transactionId, Long adminId, String reason) {
		Users admin = userRepository.findById(adminId).orElseThrow(() -> new RuntimeException("Admin not found"));

		if (admin.getRole() != Role.ADMIN) {
			throw new RuntimeException("User is not an admin");
		}

		WalletTransaction transaction = walletTransactionRepository.findById(transactionId)
				.orElseThrow(() -> new RuntimeException("Transaction not found"));

		if (transaction.getType() != TransactionType.REFERRAL_BONUS) {
			throw new RuntimeException("Transaction is not a referral bonus");
		}

		if (transaction.getStatus() != TransactionStatus.PENDING) {
			throw new RuntimeException("Transaction is not pending approval");
		}

		transaction.setStatus(TransactionStatus.FAILED);
		transaction.setRemark("Referral bonus rejected by admin: " + admin.getName() + ". Reason: " + reason);
		walletTransactionRepository.save(transaction);

		return "Referral bonus rejected";
	}

	public Optional<Users> getAdminById(Long adminId) {
		return userRepository.findById(adminId).filter(user -> user.getRole() == Role.ADMIN);
	}

	public List<Users> getAllAdmins() {
		return userRepository.findByRole(Role.ADMIN);
	}

	public String initializeMLMCommissionConfig() {
		try {
			// Check if configurations already exist
			if (mlmCommissionConfigRepository.count() > 0) {
				return "MLM Commission configurations already exist. Count: " + mlmCommissionConfigRepository.count();
			}

			// Initialize commission configurations
			createCommissionConfig("BRONZE", 1, 1, new BigDecimal("10.00"), 3); // 10% direct, 3 levels deep
			createCommissionConfig("BRONZE", 1, 2, new BigDecimal("5.00"), 3);  // 5% indirect
			createCommissionConfig("BRONZE", 1, 3, new BigDecimal("2.00"), 3);  // 2% third level

			createCommissionConfig("BRONZE", 2, 1, new BigDecimal("12.00"), 3); // Level 2: 12% direct
			createCommissionConfig("BRONZE", 2, 2, new BigDecimal("6.00"), 3);  // 6% indirect
			createCommissionConfig("BRONZE", 2, 3, new BigDecimal("3.00"), 3);  // 3% third level

			createCommissionConfig("BRONZE", 3, 1, new BigDecimal("15.00"), 3); // Level 3: 15% direct
			createCommissionConfig("BRONZE", 3, 2, new BigDecimal("8.00"), 3);  // 8% indirect
			createCommissionConfig("BRONZE", 3, 3, new BigDecimal("4.00"), 3);  // 4% third level

			createCommissionConfig("BRONZE", 4, 1, new BigDecimal("18.00"), 3); // Level 4: 18% direct
			createCommissionConfig("BRONZE", 4, 2, new BigDecimal("10.00"), 3);
			createCommissionConfig("BRONZE", 4, 3, new BigDecimal("5.00"), 3);  // 5% third level

			// SILVER Tier Commission Structure
			createCommissionConfig("SILVER", 1, 1, new BigDecimal("15.00"), 4); // 15% direct, 4 levels deep
			createCommissionConfig("SILVER", 1, 2, new BigDecimal("8.00"), 4);  // 8% indirect
			createCommissionConfig("SILVER", 1, 3, new BigDecimal("4.00"), 4);  // 4% third level
			createCommissionConfig("SILVER", 1, 4, new BigDecimal("2.00"), 4);  // 2% fourth level

			createCommissionConfig("SILVER", 2, 1, new BigDecimal("18.00"), 4); // Level 2: 18% direct
			createCommissionConfig("SILVER", 2, 2, new BigDecimal("10.00"), 4); // 10% indirect
			createCommissionConfig("SILVER", 2, 3, new BigDecimal("5.00"), 4);  // 5% third level
			createCommissionConfig("SILVER", 2, 4, new BigDecimal("3.00"), 4);  // 3% fourth level

			createCommissionConfig("SILVER", 3, 1, new BigDecimal("22.00"), 4); // Level 3: 22% direct
			createCommissionConfig("SILVER", 3, 2, new BigDecimal("12.00"), 4); // 12% indirect
			createCommissionConfig("SILVER", 3, 3, new BigDecimal("6.00"), 4);  // 6% third level
			createCommissionConfig("SILVER", 3, 4, new BigDecimal("4.00"), 4);  // 4% fourth level

			// GOLD Tier Commission Structure
			createCommissionConfig("GOLD", 1, 1, new BigDecimal("20.00"), 5); // 20% direct, 5 levels deep
			createCommissionConfig("GOLD", 1, 2, new BigDecimal("12.00"), 5); // 12% indirect
			createCommissionConfig("GOLD", 1, 3, new BigDecimal("6.00"), 5);  // 6% third level
			createCommissionConfig("GOLD", 1, 4, new BigDecimal("3.00"), 5);  // 3% fourth level
			createCommissionConfig("GOLD", 1, 5, new BigDecimal("1.00"), 5);  // 1% fifth level

			createCommissionConfig("GOLD", 2, 1, new BigDecimal("25.00"), 5); // Level 2: 25% direct
			createCommissionConfig("GOLD", 2, 2, new BigDecimal("15.00"), 5); // 15% indirect
			createCommissionConfig("GOLD", 2, 3, new BigDecimal("8.00"), 5);  // 8% third level
			createCommissionConfig("GOLD", 2, 4, new BigDecimal("4.00"), 5);  // 4% fourth level
			createCommissionConfig("GOLD", 2, 5, new BigDecimal("2.00"), 5);  // 2% fifth level

			return "✅ MLM Commission configurations initialized successfully! Total configurations: " + mlmCommissionConfigRepository.count();
		} catch (Exception e) {
			return "❌ Failed to initialize MLM commission config: " + e.getMessage();
		}
	}

	private void createCommissionConfig(String tierName, Integer levelNumber, Integer commissionLevel, 
									  BigDecimal percentage, Integer maxLevels) {
		MLMCommissionConfig config = MLMCommissionConfig.builder()
				.tierName(tierName)
				.levelNumber(levelNumber)
				.commissionLevel(commissionLevel)
				.commissionPercentage(percentage)
				.maxCommissionLevels(maxLevels)
				.isActive(true)
				.build();
		
		mlmCommissionConfigRepository.save(config);
	}

	public Map<String, Object> getConsolidatedDashboardStatistics() {
		Map<String, Object> statistics = new HashMap<>();
		
		try {
			// ===== USER STATISTICS =====
			Map<String, Object> userStats = new HashMap<>();
			List<Users> allUsers = userRepository.findAll();
			long totalUsers = allUsers.size();
			long activeUsers = allUsers.stream().filter(Users::getHasPaidActivation).count();
			long inactiveUsers = totalUsers - activeUsers;
			
			// Users registered in last 30 days
			LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
			long newUsersLast30Days = allUsers.stream()
				.filter(u -> u.getCreatedAt() != null && 
					u.getCreatedAt().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime().isAfter(thirtyDaysAgo))
				.count();
			
			userStats.put("total", totalUsers);
			userStats.put("active", activeUsers);
			userStats.put("inactive", inactiveUsers);
			userStats.put("newLast30Days", newUsersLast30Days);
			userStats.put("activationRate", totalUsers > 0 ? (activeUsers * 100.0 / totalUsers) : 0);
			statistics.put("users", userStats);
			
			// ===== PRODUCT STATISTICS =====
			Map<String, Object> productStats = new HashMap<>();
			List<Product> allProducts = productRepository.findAll();
			long totalProducts = allProducts.size();
			long activeProducts = allProducts.stream().filter(p -> p.getIsActive() != null && p.getIsActive()).count();
			
			productStats.put("total", totalProducts);
			productStats.put("active", activeProducts);
			productStats.put("inactive", totalProducts - activeProducts);
			statistics.put("products", productStats);
			
			// ===== ORDER/PAYMENT STATISTICS =====
			Map<String, Object> orderStats = new HashMap<>();
			List<WalletTransaction> allOrders = walletTransactionRepository.findAll().stream()
				.filter(t -> t.getType() == TransactionType.ORDER_PAYMENT)
				.collect(Collectors.toList());
			long totalOrders = allOrders.size();
			long pendingOrders = allOrders.stream().filter(t -> t.getStatus() == TransactionStatus.PENDING).count();
			long successfulOrders = allOrders.stream().filter(t -> t.getStatus() == TransactionStatus.SUCCESS).count();
			long failedOrders = allOrders.stream().filter(t -> t.getStatus() == TransactionStatus.FAILED).count();
			
			BigDecimal totalOrderAmount = allOrders.stream()
				.filter(t -> t.getStatus() == TransactionStatus.SUCCESS)
				.map(WalletTransaction::getAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
			
			orderStats.put("total", totalOrders);
			orderStats.put("pending", pendingOrders);
			orderStats.put("successful", successfulOrders);
			orderStats.put("failed", failedOrders);
			orderStats.put("totalAmount", totalOrderAmount);
			orderStats.put("successRate", totalOrders > 0 ? (successfulOrders * 100.0 / totalOrders) : 0);
			statistics.put("orders", orderStats);
			
			// ===== WITHDRAWAL STATISTICS =====
			Map<String, Object> withdrawalStats = new HashMap<>();
			List<WithdrawalRequest> allWithdrawals = withdrawalRequestRepository.findAll();
			long totalWithdrawals = allWithdrawals.size();
			long pendingWithdrawals = allWithdrawals.stream().filter(w -> w.getStatus() == WithdrawalStatus.PENDING).count();
			long processingWithdrawals = allWithdrawals.stream().filter(w -> w.getStatus() == WithdrawalStatus.PROCESSING).count();
			long completedWithdrawals = allWithdrawals.stream().filter(w -> w.getStatus() == WithdrawalStatus.COMPLETED).count();
			long rejectedWithdrawals = allWithdrawals.stream().filter(w -> w.getStatus() == WithdrawalStatus.REJECTED).count();
			
			BigDecimal totalWithdrawalAmount = allWithdrawals.stream()
				.map(WithdrawalRequest::getAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
			
			BigDecimal completedWithdrawalAmount = allWithdrawals.stream()
				.filter(w -> w.getStatus() == WithdrawalStatus.COMPLETED)
				.map(WithdrawalRequest::getAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
			
			BigDecimal pendingWithdrawalAmount = allWithdrawals.stream()
				.filter(w -> w.getStatus() == WithdrawalStatus.PENDING || w.getStatus() == WithdrawalStatus.PROCESSING)
				.map(WithdrawalRequest::getAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
			
			withdrawalStats.put("total", totalWithdrawals);
			withdrawalStats.put("pending", pendingWithdrawals);
			withdrawalStats.put("processing", processingWithdrawals);
			withdrawalStats.put("completed", completedWithdrawals);
			withdrawalStats.put("rejected", rejectedWithdrawals);
			withdrawalStats.put("totalAmount", totalWithdrawalAmount);
			withdrawalStats.put("completedAmount", completedWithdrawalAmount);
			withdrawalStats.put("pendingAmount", pendingWithdrawalAmount);
			statistics.put("withdrawals", withdrawalStats);
			
			// ===== WALLET STATISTICS =====
			Map<String, Object> walletStats = new HashMap<>();
			List<Wallet> allWallets = walletRepository.findAll();
			BigDecimal totalBalance = allWallets.stream()
				.map(Wallet::getWalletBalance)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
			
			walletStats.put("totalBalance", totalBalance);
			walletStats.put("totalWallets", allWallets.size());
			statistics.put("wallets", walletStats);
			
			// ===== REWARD STATISTICS =====
			Map<String, Object> rewardStats = new HashMap<>();
			try {
				List<UserReward> allRewards = userRewardRepository.findAll();
				
				long totalRewards = allRewards.size();
				long pendingClaims = allRewards.stream()
						.filter(reward -> "PENDING".equals(reward.getClaimStatus()))
						.count();
				long approvedClaims = allRewards.stream()
						.filter(reward -> "APPROVED".equals(reward.getClaimStatus()))
						.count();
				long rejectedClaims = allRewards.stream()
						.filter(reward -> "REJECTED".equals(reward.getClaimStatus()))
						.count();
				long unclaimedRewards = allRewards.stream()
						.filter(reward -> "UNCLAIMED".equals(reward.getClaimStatus()))
						.count();
				
				rewardStats.put("totalRewards", totalRewards);
				rewardStats.put("pendingClaims", pendingClaims);
				rewardStats.put("approvedClaims", approvedClaims);
				rewardStats.put("rejectedClaims", rejectedClaims);
				rewardStats.put("unclaimedRewards", unclaimedRewards);
				rewardStats.put("approvalRate", totalRewards > 0 ? (double) approvedClaims / totalRewards * 100 : 0.0);
			} catch (Exception e) {
				System.err.println("❌ Error calculating reward statistics: " + e.getMessage());
				rewardStats.put("totalRewards", 0);
				rewardStats.put("pendingClaims", 0);
				rewardStats.put("approvedClaims", 0);
				rewardStats.put("rejectedClaims", 0);
				rewardStats.put("unclaimedRewards", 0);
				rewardStats.put("approvalRate", 0.0);
			}
			statistics.put("rewardClaims", rewardStats);
			
			// ===== SYSTEM HEALTH =====
			Map<String, Object> systemHealth = new HashMap<>();
			systemHealth.put("status", "healthy");
			systemHealth.put("timestamp", LocalDateTime.now());
			systemHealth.put("activeConnections", 1); // This would be actual connection pool stats in production
			
			// Calculate system alerts
			Map<String, Boolean> alertFlags = new HashMap<>();
			alertFlags.put("pendingOrders", pendingOrders > 10);
			alertFlags.put("pendingWithdrawals", pendingWithdrawals > 5);
			alertFlags.put("lowProducts", activeProducts < 3);
			
			List<String> alerts = alertFlags.entrySet().stream()
				.filter(entry -> Boolean.TRUE.equals(entry.getValue()))
				.map(e -> {
					switch(e.getKey()) {
						case "pendingOrders": return "High number of pending orders (" + pendingOrders + ")";
						case "pendingWithdrawals": return "Multiple withdrawals awaiting approval (" + pendingWithdrawals + ")";
						case "lowProducts": return "Low active product count (" + activeProducts + ")";
						default: return "";
					}
				})
				.filter(s -> !s.isEmpty())
				.collect(Collectors.toList());
			
			systemHealth.put("alerts", alerts);
			systemHealth.put("alertCount", alerts.size());
			statistics.put("systemHealth", systemHealth);
			
			// ===== QUICK STATS (for dashboard cards) =====
			Map<String, Object> quickStats = new HashMap<>();
			quickStats.put("totalRevenue", totalOrderAmount);
			quickStats.put("totalUsers", totalUsers);
			quickStats.put("activeUsers", activeUsers);
			quickStats.put("pendingActions", pendingOrders + pendingWithdrawals);
			quickStats.put("totalProducts", totalProducts);
			statistics.put("quickStats", quickStats);
			
		} catch (Exception e) {
			System.err.println("❌ Error calculating dashboard statistics: " + e.getMessage());
			e.printStackTrace();
			throw new RuntimeException("Failed to calculate dashboard statistics: " + e.getMessage());
		}
		
		return statistics;
	}
}
