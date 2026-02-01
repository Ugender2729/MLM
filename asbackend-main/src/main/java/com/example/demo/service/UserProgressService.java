package com.example.demo.service;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.dto.UserProgressDTO;
import com.example.demo.entity.Level;
import com.example.demo.entity.Tier;
import com.example.demo.entity.UserReward;
import com.example.demo.entity.Users;
import com.example.demo.repository.LevelRepository;
import com.example.demo.repository.TierRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.UserRewardRepository;

import jakarta.transaction.Transactional;

@Service
public class UserProgressService {
	@Autowired
	LevelRepository levelRepo;
	@Autowired
	UserRewardRepository userRewardRepo;
	@Autowired
	UserRepository userRepo;
	@Autowired
	TierRepository tierRepo;

	@Autowired
	AdvancedUserProgressService advancedUserProgressService;
	
	@Transactional
	public void checkLevelProgress(Users user) {
	    // Handle null tier/level for new users
	    if (user.getTier() == null || user.getLevel() == null) {
	        // Initialize user with default tier and level
	        Tier defaultTier = tierRepo.findByName("BRONZE")
	                .orElseThrow(() -> new RuntimeException("Default BRONZE tier not found"));
	        Level defaultLevel = levelRepo.findByTierAndLevelNumber(defaultTier, 1)
	                .orElseThrow(() -> new RuntimeException("Default level 1 not found in BRONZE tier"));
	        
	        user.setTier(defaultTier);
	        user.setLevel(defaultLevel);
	        userRepo.save(user);
	        
	        System.out.println("✅ Initialized user " + user.getEmail() + " with default tier: " + defaultTier.getName() + " and level: " + defaultLevel.getLevelNumber());
	        return; // Exit early after initialization
	    }
	    
	    Level currentLevel = user.getLevel();
	    Tier currentTier = user.getTier();

	    // find next level in current tier
	    Optional<Level> nextLevelOpt = levelRepo.findByTierAndLevelNumber(
	            currentTier,
	            currentLevel.getLevelNumber() + 1
	    );

	    if (nextLevelOpt.isPresent()) {
	        Level nextLevel = nextLevelOpt.get();

	        // Count only PAID referrals (those who have paid for activation)
	        int paidReferralCount = countPaidReferrals(user);
	        
	        if (paidReferralCount >= nextLevel.getRequiredReferrals()) {
	            // ✅ upgrade to next level
	            user.setLevel(nextLevel);

	            // ✅ give reward
	            if (nextLevel.getReward() != null) {
	                UserReward reward = UserReward.builder()
	                        .user(user)
	                        .level(nextLevel)
	                        .reward(nextLevel.getReward())
	                        .isClaimed(false)
	                        .build();
	                userRewardRepo.save(reward);
	            }

	            userRepo.save(user);

	            // 🔄 recursively check again if user already qualifies for further levels
	            checkLevelProgress(user);
	        }
	    } else {
	        // 🚀 All levels in tier completed → move to next tier
	        Optional<Tier> nextTierOpt = tierRepo.findById(currentTier.getTierId() + 1); // assuming sequential IDs
	        if (nextTierOpt.isPresent()) {
	            Tier nextTier = nextTierOpt.get();

	            // fetch first level of next tier
	            Level firstLevel = levelRepo.findByTierAndLevelNumber(nextTier, 1)
	                    .orElseThrow(() -> new RuntimeException("No level 1 in tier " + nextTier.getName()));

	            user.setTier(nextTier);
	            user.setLevel(firstLevel);

	            // ✅ assign reward for first level immediately if already qualified
	            // Count only PAID referrals
	            int paidReferralCount = countPaidReferrals(user);
	            if (firstLevel.getReward() != null && paidReferralCount >= firstLevel.getRequiredReferrals()) {
	                UserReward reward = UserReward.builder()
	                        .user(user)
	                        .level(firstLevel)
	                        .reward(firstLevel.getReward())
	                        .isClaimed(false)
	                        .build();
	                userRewardRepo.save(reward);
	            }

	            userRepo.save(user);

	            // 🔄 keep checking progress in case referral count is very high
	            // Use robust checker to evaluate across all tiers/levels
	            try {
	            	advancedUserProgressService.checkAndUpdateUserProgress(user);
	            } catch (Exception ex) {
	            	checkLevelProgress(user);
	            }
	        }
	    }
	}

	
	// Example: fill in real logic from your existing service
    public UserProgressDTO getUserProgress(Users user) {
        UserProgressDTO dto = new UserProgressDTO();

        // Handle null tier/level gracefully
        if (user.getTier() != null) {
            dto.setTierName(user.getTier().getName());
        } else {
            dto.setTierName("BRONZE"); // Default tier name
        }

        if (user.getLevel() != null) {
            dto.setLevelNumber(user.getLevel().getLevelNumber());
        } else {
            dto.setLevelNumber(1); // Default level
        }

        if (user.getWallet() != null) {
            dto.setWalletBalance(user.getWallet().getWalletBalance());
        } else {
            dto.setWalletBalance(BigDecimal.ZERO); // Default wallet balance
        }

        // Count only PAID referrals (those who have paid for activation)
        int paidReferralCount = countPaidReferrals(user);
        dto.setReferralCount(paidReferralCount);
        dto.setFirstOrder(user.getIsFirstOrder());

        return dto;
    }
	
    /**
     * Count only PAID referrals (users who have completed their first purchase/activation)
     */
    private int countPaidReferrals(Users user) {
        if (user.getReferredUsers() == null || user.getReferredUsers().isEmpty()) {
            return 0;
        }
        
        return (int) user.getReferredUsers().stream()
            .filter(ref -> Boolean.TRUE.equals(ref.getHasPaidActivation()))
            .count();
    }

}
