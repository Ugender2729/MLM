package com.example.demo.controller;

import com.example.demo.dto.RewardDTO;
import com.example.demo.service.RewardService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rewards")
@RequiredArgsConstructor
public class RewardController {

    private final RewardService rewardService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @Operation(summary = "Create Reward")
    public ResponseEntity<?> createReward(@RequestBody RewardDTO dto) {
        try {
            System.out.println("🔍 RewardController.createReward called with DTO: " + dto);
            System.out.println("🔍 Reward name from request: '" + dto.getRewardName() + "'");
            
            RewardDTO result = rewardService.createReward(dto);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage(),
                "timestamp", java.time.LocalDateTime.now().toString(),
                "status", 400,
                "path", "/api/rewards"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "error", "Internal server error: " + e.getMessage(),
                "timestamp", java.time.LocalDateTime.now().toString(),
                "status", 500,
                "path", "/api/rewards"
            ));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    @Operation(summary = "Get All Rewards")
    public ResponseEntity<List<RewardDTO>> getAllRewards() {
        return ResponseEntity.ok(rewardService.getAllRewards());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    @Operation(summary = "Get Reward by ID")
    public ResponseEntity<RewardDTO> getReward(@PathVariable Long id) {
        return ResponseEntity.ok(rewardService.getReward(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    @Operation(summary = "Update Reward")
    public ResponseEntity<RewardDTO> updateReward(@PathVariable Long id, @RequestBody RewardDTO dto) {
        return ResponseEntity.ok(rewardService.updateReward(id, dto));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete Reward")
    public ResponseEntity<?> deleteReward(@PathVariable Long id) {
        try {
            System.out.println("🗑️ Deleting reward with ID: " + id);
            rewardService.deleteReward(id);
            System.out.println("✅ Reward deleted successfully");
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            System.err.println("❌ Error deleting reward: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage(),
                "timestamp", java.time.LocalDateTime.now().toString(),
                "status", 400,
                "path", "/api/rewards/" + id
            ));
        } catch (Exception e) {
            System.err.println("❌ Internal error deleting reward: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                "error", "Internal server error: " + e.getMessage(),
                "timestamp", java.time.LocalDateTime.now().toString(),
                "status", 500,
                "path", "/api/rewards/" + id
            ));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/by-referrals/{referrals}")
    @Operation(summary = "Get Rewards by Required Referrals")
    public ResponseEntity<List<RewardDTO>> getRewardsByRequiredReferrals(@PathVariable Integer referrals) {
        List<RewardDTO> rewards = rewardService.getRewardsByRequiredReferrals(referrals);
        return ResponseEntity.ok(rewards);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/tier-mapping")
    @Operation(summary = "Get Rewards Mapped by Tier Levels")
    public ResponseEntity<Map<String, Object>> getRewardsTierMapping() {
        Map<String, Object> tierMapping = rewardService.getRewardsTierMapping();
        return ResponseEntity.ok(tierMapping);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}/force")
    @Operation(summary = "Force Delete Reward with Reference Cleanup")
    public ResponseEntity<?> forceDeleteReward(@PathVariable Long id) {
        try {
            System.out.println("🗑️ Force deleting reward with ID: " + id);
            Map<String, Object> result = rewardService.forceDeleteReward(id);
            System.out.println("✅ Reward force deleted successfully");
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            System.err.println("❌ Error force deleting reward: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage(),
                "timestamp", java.time.LocalDateTime.now().toString(),
                "status", 400,
                "path", "/api/rewards/" + id + "/force"
            ));
        } catch (Exception e) {
            System.err.println("❌ Internal error force deleting reward: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                "error", "Internal server error: " + e.getMessage(),
                "timestamp", java.time.LocalDateTime.now().toString(),
                "status", 500,
                "path", "/api/rewards/" + id + "/force"
            ));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}/references")
    @Operation(summary = "Check Reward References")
    public ResponseEntity<Map<String, Object>> getRewardReferences(@PathVariable Long id) {
        try {
            Map<String, Object> references = rewardService.getRewardReferences(id);
            return ResponseEntity.ok(references);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage(),
                "timestamp", java.time.LocalDateTime.now().toString(),
                "status", 400,
                "path", "/api/rewards/" + id + "/references"
            ));
        }
    }
}
