package com.example.demo.service;

import com.example.demo.entity.Users;
import com.example.demo.entity.Tier;
import com.example.demo.entity.Level;
import com.example.demo.entity.UserReward;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.TierRepository;
import com.example.demo.repository.LevelRepository;
import com.example.demo.repository.UserRewardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdvancedUserProgressService {

    private final UserRepository userRepo;
    private final TierRepository tierRepo;
    private final LevelRepository levelRepo;
    private final UserRewardRepository userRewardRepo;

    @Transactional
    public void checkAndUpdateUserProgress(Users user) {
        // Count only PAID referrals (those who have paid for activation)
        int paidReferralCount = countPaidReferrals(user);
        log.info("🔍 Checking tier progression for user: {} with {} PAID referrals", 
                user.getEmail(), paidReferralCount);
        
        // Handle null tier/level for new users
        if (user.getTier() == null || user.getLevel() == null) {
            initializeUserWithDefaultTier(user);
            return;
        }
        
        // Find the highest tier and level the user qualifies for
        TierAndLevel bestQualification = findHighestQualifiedTierAndLevel(paidReferralCount);
        
        if (bestQualification != null) {
            Tier currentTier = user.getTier();
            Level currentLevel = user.getLevel();
            
            // Check if user needs to be upgraded
            boolean needsUpgrade = !currentTier.equals(bestQualification.tier) || 
                                 !currentLevel.equals(bestQualification.level);
            
            if (needsUpgrade) {
                log.info("🚀 Upgrading user {} from {} {} to {} {}", 
                        user.getEmail(),
                        currentTier.getName(), currentLevel.getLevelNumber(),
                        bestQualification.tier.getName(), bestQualification.level.getLevelNumber());
                
                // Update user's tier and level
                user.setTier(bestQualification.tier);
                user.setLevel(bestQualification.level);
                userRepo.save(user);
                
                // Assign reward for the new level
                assignRewardForLevel(user, bestQualification.level);
                
                log.info("✅ User {} successfully upgraded to {} {}", 
                        user.getEmail(), bestQualification.tier.getName(), bestQualification.level.getLevelNumber());
            } else {
                log.info("➖ User {} already at correct tier/level: {} {}", 
                        user.getEmail(), currentTier.getName(), currentLevel.getLevelNumber());
            }
        } else {
            log.warn("❌ No tier/level found for user {} with {} PAID referrals", 
                    user.getEmail(), paidReferralCount);
        }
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
    
    private TierAndLevel findHighestQualifiedTierAndLevel(int referralCount) {
        List<Tier> allTiers = tierRepo.findAll();
        TierAndLevel bestQualification = null;
        
        // Check all tiers and levels to find the highest qualification
        for (Tier tier : allTiers) {
            List<Level> levels = levelRepo.findByTierOrderByLevelNumberAsc(tier);
            
            for (Level level : levels) {
                if (referralCount >= level.getRequiredReferrals()) {
                    // User qualifies for this level
                    if (bestQualification == null || 
                        isHigherTierLevel(tier, level, bestQualification.tier, bestQualification.level)) {
                        bestQualification = new TierAndLevel(tier, level);
                    }
                }
            }
        }
        
        return bestQualification;
    }
    
    private boolean isHigherTierLevel(Tier tier1, Level level1, Tier tier2, Level level2) {
        // First compare tiers (Gold > Silver > Bronze)
        int tier1Priority = getTierPriority(tier1);
        int tier2Priority = getTierPriority(tier2);
        
        if (tier1Priority != tier2Priority) {
            return tier1Priority > tier2Priority;
        }
        
        // If same tier, compare level numbers
        return level1.getLevelNumber() > level2.getLevelNumber();
    }
    
    private int getTierPriority(Tier tier) {
        switch (tier.getName().toUpperCase()) {
            case "BRONZE": return 1;
            case "SILVER": return 2;
            case "GOLD": return 3;
            default: return 0;
        }
    }
    
    private void initializeUserWithDefaultTier(Users user) {
        Tier defaultTier = tierRepo.findByName("BRONZE")
                .orElseThrow(() -> new RuntimeException("Default BRONZE tier not found"));
        Level defaultLevel = levelRepo.findByTierAndLevelNumber(defaultTier, 1)
                .orElseThrow(() -> new RuntimeException("Default level 1 not found in BRONZE tier"));
        
        user.setTier(defaultTier);
        user.setLevel(defaultLevel);
        userRepo.save(user);
        
        log.info("✅ Initialized user {} with default tier: {} and level: {}", 
                user.getEmail(), defaultTier.getName(), defaultLevel.getLevelNumber());
    }
    
    private void assignRewardForLevel(Users user, Level level) {
        if (level.getReward() != null) {
            // Check if user already has this reward
            boolean alreadyHasReward = userRewardRepo.existsByUserAndLevel(user, level);
            
            if (!alreadyHasReward) {
                UserReward reward = UserReward.builder()
                        .user(user)
                        .level(level)
                        .reward(level.getReward())
                        .isClaimed(false)
                        .build();
                userRewardRepo.save(reward);
                
                log.info("🎁 Assigned reward {} to user {} for level {} {}", 
                        level.getReward().getRewardName(), user.getEmail(), 
                        level.getTier().getName(), level.getLevelNumber());
            }
        }
    }
    
    // Helper class to hold tier and level together
    private static class TierAndLevel {
        final Tier tier;
        final Level level;
        
        TierAndLevel(Tier tier, Level level) {
            this.tier = tier;
            this.level = level;
        }
    }
}
