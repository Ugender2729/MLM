package com.example.demo.controller;

import com.example.demo.entity.Tier;
import com.example.demo.entity.Level;
import com.example.demo.entity.Reward;
import com.example.demo.repository.TierRepository;
import com.example.demo.repository.LevelRepository;
import com.example.demo.repository.RewardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/test/tier")
@RequiredArgsConstructor
public class TierTestController {

    private final TierRepository tierRepository;
    private final LevelRepository levelRepository;
    private final RewardRepository rewardRepository;

    @GetMapping("/data")
    public ResponseEntity<Map<String, Object>> getTierData() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Get all tiers
            List<Tier> tiers = tierRepository.findAll();
            response.put("tiers_count", tiers.size());
            response.put("tiers", tiers);
            
            // Get all levels
            List<Level> levels = levelRepository.findAll();
            response.put("levels_count", levels.size());
            response.put("levels", levels);
            
            // Get all rewards
            List<Reward> rewards = rewardRepository.findAll();
            response.put("rewards_count", rewards.size());
            response.put("rewards", rewards);
            
            // Get detailed tier structure
            Map<String, Object> tierStructure = new HashMap<>();
            for (Tier tier : tiers) {
                List<Level> tierLevels = levelRepository.findByTierOrderByLevelNumberAsc(tier);
                tierStructure.put(tier.getName(), tierLevels);
            }
            response.put("tier_structure", tierStructure);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/structure-formatted")
    public ResponseEntity<Map<String, Object>> getFormattedTierStructure() {
        try {
            Map<String, Object> structure = new HashMap<>();
            List<Tier> tiers = tierRepository.findAll();
            
            for (Tier tier : tiers) {
                String tierName = tier.getName().toLowerCase();
                List<Level> levels = levelRepository.findByTierOrderByLevelNumberAsc(tier);
                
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
                    .toList();
                
                structure.put(tierName, levelList);
            }
            
            return ResponseEntity.ok(structure);
            
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
