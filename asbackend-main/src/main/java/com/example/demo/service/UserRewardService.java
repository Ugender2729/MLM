package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.UserRewardDTO;
import com.example.demo.entity.UserReward;
import com.example.demo.entity.Users;
import com.example.demo.entity.Level;
import com.example.demo.entity.Reward;
import com.example.demo.repository.UserRewardRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.LevelRepository;
import com.example.demo.repository.RewardRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserRewardService {

    private final UserRewardRepository userRewardRepo;
    private final UserRepository userRepository;
    private final LevelRepository levelRepository;
    private final RewardRepository rewardRepository;

    @Transactional
    public UserRewardDTO claimReward(Long userRewardId, Users user) {
        UserReward ur = userRewardRepo.findById(userRewardId)
                .orElseThrow(() -> new RuntimeException("UserReward not found"));

        // Check ownership
        if (!ur.getUser().getUserId().equals(user.getUserId())) {
            throw new RuntimeException("This reward does not belong to the user");
        }

        // Check if already claimed or pending
        if ("PENDING".equals(ur.getClaimStatus())) {
            throw new RuntimeException("Reward claim is already pending approval");
        }
        
        if ("APPROVED".equals(ur.getClaimStatus()) || ur.getIsClaimed()) {
            throw new RuntimeException("Reward already claimed");
        }
        
        if ("REJECTED".equals(ur.getClaimStatus())) {
            throw new RuntimeException("This reward claim was rejected. Please contact admin for more information.");
        }

        // Check referral count vs level requirement using PAID referral count only
        int paidReferralCount = countPaidReferrals(user);
        if (paidReferralCount < ur.getLevel().getRequiredReferrals()) {
            throw new RuntimeException("User has not yet reached the required PAID referrals for this reward");
        }

        // Set status to PENDING - awaiting admin approval
        ur.setClaimStatus("PENDING");
        ur.setClaimedAt(LocalDateTime.now()); // Time when user requested the claim
        UserReward savedReward = userRewardRepo.save(ur);

        log.info("🎁 User {} requested to claim reward {} - Status: PENDING", 
                user.getEmail(), ur.getReward().getRewardName());

        return toDTO(savedReward);
    }
    
    @Transactional
    public UserRewardDTO approveRewardClaim(Long userRewardId, String adminNotes) {
        UserReward ur = userRewardRepo.findById(userRewardId)
                .orElseThrow(() -> new RuntimeException("UserReward not found"));

        if (!"PENDING".equals(ur.getClaimStatus())) {
            throw new RuntimeException("Only pending claims can be approved");
        }

        // Update claim status - NO automatic wallet credit
        // Admin/Manager will contact user and manually provide the reward
        ur.setClaimStatus("APPROVED");
        ur.setIsClaimed(true);
        ur.setApprovedAt(LocalDateTime.now());
        ur.setAdminNotes(adminNotes);

        UserReward savedReward = userRewardRepo.save(ur);
        log.info("✅ Admin approved reward claim {} for user {} - Admin will contact user to provide reward", 
                ur.getReward().getRewardName(), ur.getUser().getEmail());

        return toDTO(savedReward);
    }
    
    @Transactional
    public UserRewardDTO rejectRewardClaim(Long userRewardId, String adminNotes) {
        UserReward ur = userRewardRepo.findById(userRewardId)
                .orElseThrow(() -> new RuntimeException("UserReward not found"));

        if (!"PENDING".equals(ur.getClaimStatus())) {
            throw new RuntimeException("Only pending claims can be rejected");
        }

        ur.setClaimStatus("REJECTED");
        ur.setRejectedAt(LocalDateTime.now());
        ur.setAdminNotes(adminNotes);
        UserReward savedReward = userRewardRepo.save(ur);

        log.info("❌ Admin rejected reward claim {} for user {}. Reason: {}", 
                ur.getReward().getRewardName(), ur.getUser().getEmail(), adminNotes);

        return toDTO(savedReward);
    }

    public List<UserRewardDTO> getUserRewards(Long userId) {
        Optional<Users> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        Users user = userOpt.get();
        List<UserReward> userRewards = userRewardRepo.findByUser(user);
        
        return userRewards.stream()
                .map(this::toDTO)
                .toList();
    }

    public List<UserRewardDTO> getAvailableRewards(Long userId) {
        Optional<Users> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        Users user = userOpt.get();
        List<UserReward> userRewards = userRewardRepo.findByUser(user);
        
        // Use PAID referral count only (not all referrals)
        int paidReferralCount = countPaidReferrals(user);
        
        return userRewards.stream()
                .filter(reward -> !reward.getIsClaimed())
                .filter(reward -> paidReferralCount >= reward.getLevel().getRequiredReferrals())
                .map(this::toDTO)
                .toList();
    }

    public List<UserRewardDTO> getAllUserRewards() {
        List<UserReward> allRewards = userRewardRepo.findAll();
        return allRewards.stream()
                .map(this::toDTO)
                .toList();
    }
    
    public List<UserRewardDTO> getPendingRewardClaims() {
        List<UserReward> pendingRewards = userRewardRepo.findAll().stream()
                .filter(reward -> "PENDING".equals(reward.getClaimStatus()))
                .toList();
        return pendingRewards.stream()
                .map(this::toDTO)
                .toList();
    }
    
    public List<UserRewardDTO> getRewardClaimsByStatus(String status) {
        List<UserReward> rewards = userRewardRepo.findAll().stream()
                .filter(reward -> status.equals(reward.getClaimStatus()))
                .toList();
        return rewards.stream()
                .map(this::toDTO)
                .toList();
    }

    public Map<String, Object> getRewardStats() {
        List<UserReward> allRewards = userRewardRepo.findAll();
        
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
        
        // Group by reward type
        Map<String, Long> rewardsByType = new HashMap<>();
        Map<String, Long> approvedByType = new HashMap<>();
        
        for (UserReward reward : allRewards) {
            String rewardType = reward.getReward().getRewardType().toString();
            rewardsByType.merge(rewardType, 1L, Long::sum);
            if ("APPROVED".equals(reward.getClaimStatus())) {
                approvedByType.merge(rewardType, 1L, Long::sum);
            }
        }
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRewards", totalRewards);
        stats.put("pendingClaims", pendingClaims);
        stats.put("approvedClaims", approvedClaims);
        stats.put("rejectedClaims", rejectedClaims);
        stats.put("unclaimedRewards", unclaimedRewards);
        stats.put("approvalRate", totalRewards > 0 ? (double) approvedClaims / totalRewards * 100 : 0.0);
        stats.put("rewardsByType", rewardsByType);
        stats.put("approvedByType", approvedByType);
        
        return stats;
    }

    public Map<String, Object> assignMissingRewardsToExistingUsers() {
        List<Users> allUsers = userRepository.findAll();
        int totalUsers = allUsers.size();
        int usersProcessed = 0;
        int rewardsAssigned = 0;
        
        for (Users user : allUsers) {
            try {
                // Get user's current level
                Level currentLevel = user.getLevel();
                if (currentLevel == null) continue;
                
                // Check if user qualifies for their current level
                if (user.getReferralCount() >= currentLevel.getRequiredReferrals()) {
                    // Check if user already has a reward for this level
                    boolean hasReward = userRewardRepo.existsByUserAndLevel(user, currentLevel);
                    
                    if (!hasReward && currentLevel.getReward() != null) {
                        // Create missing reward
                        UserReward reward = UserReward.builder()
                                .user(user)
                                .level(currentLevel)
                                .reward(currentLevel.getReward())
                                .isClaimed(false)
                                .build();
                        userRewardRepo.save(reward);
                        rewardsAssigned++;
                        
                        log.info("🎁 Assigned missing reward {} to user {} for level {} {}", 
                                currentLevel.getReward().getRewardName(), user.getEmail(), 
                                currentLevel.getTier().getName(), currentLevel.getLevelNumber());
                    }
                }
                
                usersProcessed++;
            } catch (Exception ex) {
                log.error("Error processing user {}: {}", user.getEmail(), ex.getMessage());
            }
        }
        
        Map<String, Object> result = Map.of(
            "message", "Missing rewards assignment completed",
            "totalUsers", totalUsers,
            "usersProcessed", usersProcessed,
            "rewardsAssigned", rewardsAssigned,
            "timestamp", LocalDateTime.now()
        );
        
        log.info("✅ Missing rewards assignment completed: {} users processed, {} rewards assigned", 
                usersProcessed, rewardsAssigned);
        
        return result;
    }

    private UserRewardDTO toDTO(UserReward userReward) {
        // Safely get user, level, and reward, handling potential nulls
        Users user = userReward.getUser();
        Level level = userReward.getLevel();
        Reward reward = userReward.getReward();
        
        // Default values if associations are null
        Long userId = (user != null) ? user.getUserId() : null;
        String userName = (user != null) ? user.getName() : "N/A";
        String userEmail = (user != null) ? user.getEmail() : "N/A";
        // Use PAID referral count only (not all referrals)
        Integer userCurrentReferrals = (user != null) ? countPaidReferrals(user) : 0;

        Long levelId = (level != null) ? level.getLevelId() : null;
        Integer levelNumber = (level != null) ? level.getLevelNumber() : 0;
        Integer requiredReferrals = (level != null) ? level.getRequiredReferrals() : 0;
        String levelDescription = (level != null) ? ("Level " + level.getLevelNumber()) : "N/A";

        Long rewardId = (reward != null) ? reward.getRewardId() : null;
        String rewardName = (reward != null) ? reward.getRewardName() : "N/A";
        String rewardType = (reward != null && reward.getRewardType() != null) ? reward.getRewardType().toString() : "N/A";
        Double rewardValue = (reward != null) ? reward.getRewardValue() : 0.0;
        String rewardDescription = (reward != null) ? reward.getDescription() : "N/A";
        
        // Calculate eligibility safely using PAID referral count only
        boolean isEligible = (user != null && level != null) ? (userCurrentReferrals >= level.getRequiredReferrals()) : false;
        String eligibilityStatus = "N/A";
        if (user != null && level != null) {
            if (isEligible) {
                eligibilityStatus = "Eligible";
            } else {
                eligibilityStatus = "Need " + (level.getRequiredReferrals() - userCurrentReferrals) + " more PAID referrals";
            }
        }

        return UserRewardDTO.builder()
                .userRewardId(userReward.getUserRewardId())
                .userId(userId)
                .userName(userName)
                .userEmail(userEmail)
                .levelId(levelId)
                .levelNumber(levelNumber)
                .requiredReferrals(requiredReferrals)
                .levelDescription(levelDescription)
                .rewardId(rewardId)
                .rewardName(rewardName)
                .rewardType(rewardType)
                .rewardValue(rewardValue)
                .rewardDescription(rewardDescription)
                .isClaimed(userReward.getIsClaimed())
                .claimedAt(userReward.getClaimedAt())
                .createdAt(userReward.getUserRewardId() != null ? LocalDateTime.now() : null) // Simplified
                .claimStatus(userReward.getClaimStatus())
                .approvedAt(userReward.getApprovedAt())
                .rejectedAt(userReward.getRejectedAt())
                .adminNotes(userReward.getAdminNotes())
                .userCurrentReferrals(userCurrentReferrals)
                .isEligible(isEligible)
                .eligibilityStatus(eligibilityStatus)
                .build();
    }

    /**
     * Count only PAID referrals (users who have completed their first purchase/activation)
     * Using repository query to avoid lazy loading issues
     */
    private int countPaidReferrals(Users user) {
        return userRepository.countPaidReferralsByUserId(user.getUserId());
    }
}
