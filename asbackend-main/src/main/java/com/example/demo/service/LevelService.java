package com.example.demo.service;

import com.example.demo.dto.LevelDTO;
import com.example.demo.entity.Level;
import com.example.demo.entity.Tier;
import com.example.demo.entity.Reward;
import com.example.demo.repository.LevelRepository;
import com.example.demo.repository.TierRepository;
import com.example.demo.repository.RewardRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LevelService {

    private final LevelRepository levelRepository;
    private final TierRepository tierRepository;
    private final RewardRepository rewardRepository;
    private final UserRepository userRepository;

    public LevelDTO createLevel(LevelDTO dto) {
        // Find the tier by ID
        Tier tier = tierRepository.findById(dto.getTierId())
                .orElseThrow(() -> new RuntimeException("Tier not found with id: " + dto.getTierId()));
        
        // Find the reward by ID if provided
        Reward reward = null;
        if (dto.getRewardId() != null) {
            reward = rewardRepository.findById(dto.getRewardId())
                    .orElseThrow(() -> new RuntimeException("Reward not found with id: " + dto.getRewardId()));
        }
        
        Level level = Level.builder()
                .levelNumber(dto.getLevelNumber())
                .requiredReferrals(dto.getRequiredReferrals())
                .tier(tier)
                .reward(reward)
                .build();
        return toDTO(levelRepository.save(level));
    }

    public List<LevelDTO> getAllLevels() {
        return levelRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public LevelDTO getLevel(Long id) {
        return levelRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new RuntimeException("Level not found"));
    }

    public LevelDTO updateLevel(Long id, LevelDTO dto) {
        Level level = levelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Level not found"));
        
        level.setLevelNumber(dto.getLevelNumber());
        level.setRequiredReferrals(dto.getRequiredReferrals());
        
        // Update tier if provided
        if (dto.getTierId() != null) {
            Tier tier = tierRepository.findById(dto.getTierId())
                    .orElseThrow(() -> new RuntimeException("Tier not found with id: " + dto.getTierId()));
            level.setTier(tier);
        }
        
        // Update reward if provided
        if (dto.getRewardId() != null) {
            Reward reward = rewardRepository.findById(dto.getRewardId())
                    .orElseThrow(() -> new RuntimeException("Reward not found with id: " + dto.getRewardId()));
            level.setReward(reward);
        } else if (dto.getRewardId() == null) {
            level.setReward(null);
        }
        
        return toDTO(levelRepository.save(level));
    }

    public void deleteLevel(Long id) {
        Level level = levelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Level not found"));
        
        // Check if there are users associated with this level
        long userCount = userRepository.countByLevel(level);
        if (userCount > 0) {
            throw new RuntimeException("Cannot delete level: " + userCount + " users are currently associated with this level. Please reassign users to other levels first.");
        }
        
        levelRepository.deleteById(id);
    }

    public LevelDTO updateLevelProperties(Long id, Map<String, Object> updates) {
        Level level = levelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Level not found"));
        
        // Update required referrals if provided
        if (updates.containsKey("requiredReferrals")) {
            Object referralsObj = updates.get("requiredReferrals");
            if (referralsObj instanceof Number) {
                level.setRequiredReferrals(((Number) referralsObj).intValue());
            }
        }
        
        // Update reward if provided
        if (updates.containsKey("rewardId")) {
            Object rewardIdObj = updates.get("rewardId");
            if (rewardIdObj == null || "null".equals(rewardIdObj.toString())) {
                level.setReward(null);
            } else if (rewardIdObj instanceof Number) {
                Long rewardId = ((Number) rewardIdObj).longValue();
                Reward reward = rewardRepository.findById(rewardId)
                        .orElseThrow(() -> new RuntimeException("Reward not found with id: " + rewardId));
                level.setReward(reward);
            }
        }
        
        // Update reward by name if provided (for convenience)
        if (updates.containsKey("rewardName")) {
            Object rewardNameObj = updates.get("rewardName");
            if (rewardNameObj == null || "null".equals(rewardNameObj.toString()) || "No Reward".equals(rewardNameObj.toString())) {
                level.setReward(null);
            } else if (rewardNameObj instanceof String) {
                String rewardName = ((String) rewardNameObj).trim(); // Trim whitespace
                if (rewardName.isEmpty()) {
                    level.setReward(null);
                } else {
                    Optional<Reward> rewardOpt = rewardRepository.findByRewardName(rewardName);
                    if (rewardOpt.isPresent()) {
                        level.setReward(rewardOpt.get());
                    } else {
                        // Create new reward if it doesn't exist
                        Reward newReward = Reward.builder()
                                .rewardName(rewardName)
                                .rewardType(com.example.demo.entity.enums.RewardType.GIFT)
                                .description("Custom reward: " + rewardName)
                                .build();
                        level.setReward(rewardRepository.save(newReward));
                    }
                }
            }
        }
        
        return toDTO(levelRepository.save(level));
    }

    private LevelDTO toDTO(Level level) {
        return LevelDTO.builder()
                .id(level.getLevelId())
                .levelNumber(level.getLevelNumber())
                .requiredReferrals(level.getRequiredReferrals())
                .tierId(level.getTier() != null ? level.getTier().getTierId() : null)
                .rewardId(level.getReward() != null ? level.getReward().getRewardId() : null)
                .build();
    }
}
