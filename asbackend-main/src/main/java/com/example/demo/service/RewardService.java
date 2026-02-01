package com.example.demo.service;

import com.example.demo.dto.RewardDTO;
import com.example.demo.entity.Reward;
import com.example.demo.repository.RewardRepository;
import com.example.demo.repository.UserRewardRepository;
import com.example.demo.repository.LevelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RewardService {

    private final RewardRepository rewardRepository;
    private final UserRewardRepository userRewardRepository;
    private final LevelRepository levelRepository;

    public RewardDTO createReward(RewardDTO dto) {
        // Debug logging
        System.out.println("🔍 RewardService.createReward called with DTO: " + dto);
        System.out.println("🔍 Reward name from DTO: '" + dto.getRewardName() + "'");
        System.out.println("🔍 Is reward name null? " + (dto.getRewardName() == null));
        
        // Validate reward name
        if (dto.getRewardName() == null || dto.getRewardName().trim().isEmpty()) {
            System.err.println("❌ Validation failed: Reward name is null or empty");
            throw new RuntimeException("Reward name cannot be null or empty");
        }
        
        String rewardName = dto.getRewardName().trim();
        System.out.println("🔍 Trimmed reward name: '" + rewardName + "'");
        
        // Additional validation
        if (rewardName.length() == 0) {
            System.err.println("❌ Trimmed reward name is empty");
            throw new RuntimeException("Reward name cannot be empty after trimming");
        }
        
        // Check if reward with same name already exists (case-insensitive)
        if (rewardRepository.findByRewardNameIgnoreCase(rewardName).isPresent()) {
            throw new RuntimeException("Reward with name '" + rewardName + "' already exists (case-insensitive check)");
        }
        
        try {
            // Additional validation before building entity
            if (rewardName == null || rewardName.trim().isEmpty()) {
                System.err.println("❌ Final validation failed: reward name is null or empty");
                throw new RuntimeException("Reward name validation failed");
            }
            
            Reward reward = Reward.builder()
                    .rewardName(rewardName)
                    .name(rewardName) // Set both name and rewardName to the same value
                    .rewardType(dto.getRewardType())
                    .rewardValue(dto.getRewardValue())
                    .description(dto.getDescription())
                    .requiredReferrals(dto.getRequiredReferrals())
                    .build();
            
            System.out.println("🔍 Built reward entity: " + reward);
            System.out.println("🔍 Reward entity name: '" + reward.getRewardName() + "'");
            
            return toDTO(rewardRepository.save(reward));
        } catch (Exception e) {
            // Log the actual error for debugging
            System.err.println("Error creating reward: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to create reward: " + e.getMessage());
        }
    }

    public List<RewardDTO> getAllRewards() {
        return rewardRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public RewardDTO getReward(Long id) {
        return rewardRepository.findById(id).map(this::toDTO)
                .orElseThrow(() -> new RuntimeException("Reward not found"));
    }

    public RewardDTO updateReward(Long id, RewardDTO dto) {
        Reward reward = rewardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reward not found"));
        
        // Update both name fields to keep them in sync
        String newName = dto.getRewardName() != null ? dto.getRewardName() : dto.getName();
        reward.setRewardName(newName);
        reward.setName(newName);
        
        reward.setRewardType(dto.getRewardType());
        reward.setRewardValue(dto.getRewardValue());
        reward.setDescription(dto.getDescription());
        reward.setRequiredReferrals(dto.getRequiredReferrals());
        return toDTO(rewardRepository.save(reward));
    }

    public void deleteReward(Long id) {
        try {
            System.out.println("🔍 Checking if reward exists with ID: " + id);
            
            // Check if reward exists first
            if (!rewardRepository.existsById(id)) {
                throw new RuntimeException("Reward not found with ID: " + id);
            }
            
            System.out.println("✅ Reward exists, proceeding with deletion");
            
            // Try to delete the reward
            rewardRepository.deleteById(id);
            
            System.out.println("✅ Reward deleted successfully from database");
            
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            System.err.println("❌ Cannot delete reward due to foreign key constraints: " + e.getMessage());
            throw new RuntimeException("Cannot delete reward because it is referenced by other records. Please remove references first.");
        } catch (Exception e) {
            System.err.println("❌ Error deleting reward: " + e.getMessage());
            throw new RuntimeException("Failed to delete reward: " + e.getMessage());
        }
    }

    public List<RewardDTO> getRewardsByRequiredReferrals(Integer referrals) {
        return rewardRepository.findByRequiredReferrals(referrals)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public Map<String, Object> getRewardsTierMapping() {
        Map<String, Object> tierMapping = new java.util.HashMap<>();
        
        // Get all rewards and group them by required referrals
        List<Reward> allRewards = rewardRepository.findAll();
        
        // Group by required referrals
        Map<Integer, List<RewardDTO>> rewardsByReferrals = allRewards.stream()
                .filter(reward -> reward.getRequiredReferrals() != null)
                .collect(Collectors.groupingBy(
                    Reward::getRequiredReferrals,
                    Collectors.mapping(this::toDTO, Collectors.toList())
                ));
        
        // Create tier mapping
        tierMapping.put("bronze", rewardsByReferrals.entrySet().stream()
                .filter(entry -> entry.getKey() >= 1 && entry.getKey() <= 4)
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    Map.Entry::getValue
                )));
        
        tierMapping.put("silver", rewardsByReferrals.entrySet().stream()
                .filter(entry -> entry.getKey() >= 5 && entry.getKey() <= 7)
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    Map.Entry::getValue
                )));
        
        tierMapping.put("gold", rewardsByReferrals.entrySet().stream()
                .filter(entry -> entry.getKey() >= 8)
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    Map.Entry::getValue
                )));
        
        tierMapping.put("allRewards", rewardsByReferrals);
        
        return tierMapping;
    }

    @Transactional
    public Map<String, Object> forceDeleteReward(Long id) {
        try {
            System.out.println("🔍 Force deleting reward with ID: " + id);
            
            // Check if reward exists first
            Optional<Reward> rewardOpt = rewardRepository.findById(id);
            if (rewardOpt.isEmpty()) {
                throw new RuntimeException("Reward not found with ID: " + id);
            }
            
            Reward reward = rewardOpt.get();
            String rewardName = reward.getRewardName();
            
            // Count references before cleanup
            long userRewardCount = userRewardRepository.countByRewardId(id);
            long levelCount = levelRepository.countByRewardId(id);
            
            System.out.println("📊 References found - User Rewards: " + userRewardCount + ", Levels: " + levelCount);
            
            // Step 1: Remove user_rewards references
            if (userRewardCount > 0) {
                userRewardRepository.deleteByRewardId(id);
                System.out.println("✅ Removed " + userRewardCount + " user reward references");
            }
            
            // Step 2: Remove levels references (set reward_id to NULL)
            if (levelCount > 0) {
                levelRepository.updateRewardIdToNull(id);
                System.out.println("✅ Removed " + levelCount + " level references");
            }
            
            // Step 3: Delete the reward
            rewardRepository.deleteById(id);
            System.out.println("✅ Reward '" + rewardName + "' deleted successfully");
            
            Map<String, Object> result = new java.util.HashMap<>();
            result.put("message", "Reward deleted successfully with all references cleaned up");
            result.put("rewardId", id);
            result.put("rewardName", rewardName);
            result.put("removedUserRewards", userRewardCount);
            result.put("removedLevelReferences", levelCount);
            
            return result;
            
        } catch (Exception e) {
            System.err.println("❌ Error force deleting reward: " + e.getMessage());
            throw new RuntimeException("Failed to force delete reward: " + e.getMessage());
        }
    }

    public Map<String, Object> getRewardReferences(Long id) {
        try {
            System.out.println("🔍 Checking references for reward ID: " + id);
            
            // Check if reward exists
            Optional<Reward> rewardOpt = rewardRepository.findById(id);
            if (rewardOpt.isEmpty()) {
                throw new RuntimeException("Reward not found with ID: " + id);
            }
            
            Reward reward = rewardOpt.get();
            
            // Count references
            long userRewardCount = userRewardRepository.countByRewardId(id);
            long levelCount = levelRepository.countByRewardId(id);
            
            // Get detailed reference information
            List<Map<String, Object>> userRewards = userRewardRepository.findByRewardId(id)
                .stream()
                .map(ur -> {
                    Map<String, Object> urInfo = new java.util.HashMap<>();
                    urInfo.put("userRewardId", ur.getUserRewardId());
                    urInfo.put("userId", ur.getUser() != null ? ur.getUser().getUserId() : null);
                    urInfo.put("userName", ur.getUser() != null ? ur.getUser().getName() : null);
                    urInfo.put("isClaimed", ur.getIsClaimed());
                    urInfo.put("claimedAt", ur.getClaimedAt());
                    return urInfo;
                })
                .collect(java.util.stream.Collectors.toList());
            
            List<Map<String, Object>> levels = levelRepository.findByRewardId(id)
                .stream()
                .map(l -> {
                    Map<String, Object> levelInfo = new java.util.HashMap<>();
                    levelInfo.put("levelId", l.getLevelId());
                    levelInfo.put("levelNumber", l.getLevelNumber());
                    levelInfo.put("requiredReferrals", l.getRequiredReferrals());
                    levelInfo.put("tierName", l.getTier() != null ? l.getTier().getName() : null);
                    return levelInfo;
                })
                .collect(java.util.stream.Collectors.toList());
            
            Map<String, Object> result = new java.util.HashMap<>();
            result.put("rewardId", id);
            result.put("rewardName", reward.getRewardName());
            result.put("userRewardCount", userRewardCount);
            result.put("levelCount", levelCount);
            result.put("userRewards", userRewards);
            result.put("levels", levels);
            result.put("canDelete", userRewardCount == 0 && levelCount == 0);
            
            return result;
            
        } catch (Exception e) {
            System.err.println("❌ Error checking reward references: " + e.getMessage());
            throw new RuntimeException("Failed to check reward references: " + e.getMessage());
        }
    }

    private RewardDTO toDTO(Reward reward) {
        return RewardDTO.builder()
                .id(reward.getRewardId())
                .rewardName(reward.getRewardName())
                .name(reward.getName())
                .rewardType(reward.getRewardType())
                .rewardValue(reward.getRewardValue())
                .description(reward.getDescription())
                .requiredReferrals(reward.getRequiredReferrals())
                .build();
    }
}
