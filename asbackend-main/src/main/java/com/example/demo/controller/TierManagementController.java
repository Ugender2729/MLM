package com.example.demo.controller;

import com.example.demo.dto.TierDTO;
import com.example.demo.dto.LevelDTO;
import com.example.demo.dto.RewardDTO;
import com.example.demo.service.TierService;
import com.example.demo.service.AdvancedUserProgressService;
import com.example.demo.service.LevelService;
import com.example.demo.service.RewardService;
import com.example.demo.entity.Tier;
import com.example.demo.entity.Level;
import com.example.demo.entity.Reward;
import com.example.demo.entity.enums.RewardType;
import com.example.demo.repository.TierRepository;
import com.example.demo.repository.LevelRepository;
import com.example.demo.repository.RewardRepository;
import com.example.demo.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/tier-management")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class TierManagementController {

    private final TierService tierService;
    private final LevelService levelService;
    private final RewardService rewardService;
    private final TierRepository tierRepository;
    private final LevelRepository levelRepository;
    private final RewardRepository rewardRepository;
    private final UserRepository userRepository;
    private final AdvancedUserProgressService advancedUserProgressService;

    @Operation(summary = "Get Current Tier Structure", description = "Get the current tier level structure for editing")
    @GetMapping("/structure")
    public ResponseEntity<Map<String, Object>> getTierStructure() {
        try {
            System.out.println("🔍 Fetching current tier structure from database...");
            
            // Get all tiers
            List<TierDTO> tiers = tierService.getAllTiers();
            Map<String, Object> structure = new HashMap<>();
            
            for (TierDTO tier : tiers) {
                String tierName = tier.getName().toLowerCase();
                
                // Get all levels for this tier
                Tier tierEntity = tierRepository.findById(tier.getId())
                    .orElseThrow(() -> new RuntimeException("Tier not found: " + tier.getId()));
                
                List<Level> levels = levelRepository.findByTierOrderByLevelNumberAsc(tierEntity);
                
                List<Map<String, Object>> levelList = levels.stream()
                    .map(level -> {
                        Map<String, Object> levelMap = new HashMap<>();
                        levelMap.put("level", level.getLevelNumber());
                        levelMap.put("referrals", level.getRequiredReferrals());
                        levelMap.put("reward", level.getReward() != null ? level.getReward().getRewardName() : "No Reward");
                        levelMap.put("levelId", level.getLevelId());
                        levelMap.put("rewardId", level.getReward() != null ? level.getReward().getRewardId() : null);
                        return levelMap;
                    })
                    .collect(Collectors.toList());
                
                structure.put(tierName, levelList);
            }
            
            System.out.println("✅ Tier structure retrieved successfully from database");
            return ResponseEntity.ok(structure);
        } catch (Exception e) {
            System.err.println("❌ Error fetching tier structure: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch tier structure: " + e.getMessage()));
        }
    }

    @Operation(summary = "Update Tier Structure", description = "Update the tier level structure with new requirements and rewards")
    @PutMapping("/structure")
    public ResponseEntity<Map<String, Object>> updateTierStructure(@RequestBody Map<String, Object> tierStructure) {
        try {
            System.out.println("🔧 Updating tier structure in database...");
            
            for (Map.Entry<String, Object> entry : tierStructure.entrySet()) {
                String tierName = entry.getKey();
                Object tierData = entry.getValue();
                
                if (tierData instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> levels = (List<Map<String, Object>>) tierData;
                    
                    // Find the tier entity
                    Tier tier = tierRepository.findByName(tierName.toUpperCase())
                        .orElseThrow(() -> new RuntimeException("Tier not found: " + tierName));
                    
                    for (Map<String, Object> levelData : levels) {
                        Integer levelNumber = (Integer) levelData.get("level");
                        Integer requiredReferrals = (Integer) levelData.get("referrals");
                        String rewardName = (String) levelData.get("reward");
                        
                        // Find or create the level
                        Level level = levelRepository.findByTierAndLevelNumber(tier, levelNumber)
                            .orElse(new Level());
                        
                        level.setTier(tier);
                        level.setLevelNumber(levelNumber);
                        level.setRequiredReferrals(requiredReferrals);
                        
                        // Find or create the reward
                        if (rewardName != null && !rewardName.trim().isEmpty() && !rewardName.equals("No Reward")) {
                            Optional<Reward> rewardOpt = rewardRepository.findByRewardName(rewardName);
                            Reward reward;
                            if (rewardOpt.isPresent()) {
                                reward = rewardOpt.get();
                            } else {
                                // Create new reward
                                reward = rewardRepository.save(Reward.builder()
                                    .rewardName(rewardName.trim())
                                    .rewardType(RewardType.GIFT)
                                    .description("Reward for " + tierName + " tier level " + levelNumber)
                                    .build());
                            }
                            level.setReward(reward);
                        } else {
                            level.setReward(null);
                        }
                        
                        levelRepository.save(level);
                    }
                }
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Tier structure updated successfully");
            response.put("structure", getTierStructure().getBody());

            // 🔄 Trigger non-blocking recomputation of all users' tier/level based on new thresholds
            try {
                new Thread(() -> {
                    System.out.println("🚀 Async recompute: updating all users' tier/level after structure change...");
                    userRepository.findAll().forEach(user -> {
                        try {
                            advancedUserProgressService.checkAndUpdateUserProgress(user);
                        } catch (Exception ex) {
                            System.err.println("❌ Recompute failed for user " + user.getEmail() + ": " + ex.getMessage());
                        }
                    });
                    System.out.println("✅ Async recompute completed for all users");
                }).start();
            } catch (Exception asyncErr) {
                System.err.println("⚠️ Failed to launch async recompute: " + asyncErr.getMessage());
            }

            System.out.println("✅ Tier structure updated successfully in database");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("❌ Error updating tier structure: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to update tier structure: " + e.getMessage()));
        }
    }

    @Operation(summary = "Reset to Default Structure", description = "Reset tier structure to default values")
    @PostMapping("/reset")
    public ResponseEntity<Map<String, Object>> resetToDefault() {
        try {
            System.out.println("🔄 Resetting tier structure to default in database...");
            
            // Clear existing levels
            levelRepository.deleteAll();
            
            // Create default structure
            Map<String, Object> defaultStructure = getDefaultTierStructure();
            updateTierStructure(defaultStructure);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Tier structure reset to default successfully");
            response.put("structure", getTierStructure().getBody());
            
            System.out.println("✅ Tier structure reset to default successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("❌ Error resetting tier structure: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to reset tier structure: " + e.getMessage()));
        }
    }

    @Operation(summary = "Get Tier Statistics", description = "Get statistics about users in each tier level")
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getTierStatistics() {
        try {
            System.out.println("📊 Fetching tier statistics from database...");
            
            Map<String, Object> statistics = new HashMap<>();
            List<TierDTO> tiers = tierService.getAllTiers();
            
            for (TierDTO tier : tiers) {
                String tierName = tier.getName().toLowerCase();
                Tier tierEntity = tierRepository.findById(tier.getId())
                    .orElseThrow(() -> new RuntimeException("Tier not found: " + tier.getId()));
                
                List<Level> levels = levelRepository.findByTierOrderByLevelNumberAsc(tierEntity);
                
                // Count total users in this tier
                int totalUsersInTier = userRepository.countByTier(tierEntity);
                
                Map<String, Object> tierStats = new HashMap<>();
                tierStats.put("totalUsers", totalUsersInTier);
                
                List<Map<String, Object>> levelStats = levels.stream()
                    .map(level -> {
                        // Count users in this specific level
                        int userCountInLevel = userRepository.countByLevel(level);
                        
                        Map<String, Object> levelStat = new HashMap<>();
                        levelStat.put("level", level.getLevelNumber());
                        levelStat.put("userCount", userCountInLevel);
                        return levelStat;
                    })
                    .collect(Collectors.toList());
                
                tierStats.put("levels", levelStats);
                statistics.put(tierName, tierStats);
            }
            
            System.out.println("✅ Tier statistics retrieved successfully from database");
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            System.err.println("❌ Error fetching tier statistics: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch tier statistics: " + e.getMessage()));
        }
    }

    private Map<String, Object> getDefaultTierStructure() {
        return Map.of(
            "bronze", List.of(
                Map.of("level", 1, "referrals", 50, "reward", "Earbuds"),
                Map.of("level", 2, "referrals", 100, "reward", "Watch"),
                Map.of("level", 3, "referrals", 250, "reward", "Tab"),
                Map.of("level", 4, "referrals", 600, "reward", "Smart Watch")
            ),
            "silver", List.of(
                Map.of("level", 1, "referrals", 1300, "reward", "Camera"),
                Map.of("level", 2, "referrals", 4000, "reward", "Royal Enfield"),
                Map.of("level", 3, "referrals", 10000, "reward", "Mac Book")
            ),
            "gold", List.of(
                Map.of("level", 1, "referrals", 80000, "reward", "2 BHK Flat"),
                Map.of("level", 2, "referrals", 300000, "reward", "1.5 Crore")
            )
        );
    }
}
