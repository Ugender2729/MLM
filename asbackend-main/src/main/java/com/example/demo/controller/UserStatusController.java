package com.example.demo.controller;

import com.example.demo.entity.Users;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/public/user-status")
@RequiredArgsConstructor
public class UserStatusController {

    private final UserRepository userRepository;

    /**
     * Public endpoint to check user status without authentication
     * This can be used to verify user level and referral data
     */
    @GetMapping("/{userId}")
    public ResponseEntity<Map<String, Object>> getUserStatus(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
            
            // Count actual paid referrals
            int actualPaidReferrals = countActualPaidReferrals(user);
            
            // Get current tier and level
            String currentTier = user.getTier() != null ? user.getTier().getName() : "None";
            String currentLevel = user.getLevel() != null ? String.valueOf(user.getLevel().getLevelNumber()) : "None";
            
            // Determine what level user should be at
            String recommendedLevel = determineRecommendedLevel(actualPaidReferrals);
            
            response.put("user_id", userId);
            response.put("user_email", user.getEmail());
            response.put("user_name", user.getName());
            response.put("current_tier", currentTier);
            response.put("current_level", currentLevel);
            response.put("db_referral_count", user.getReferralCount());
            response.put("actual_paid_referrals", actualPaidReferrals);
            response.put("recommended_level", recommendedLevel);
            response.put("has_paid_activation", user.getHasPaidActivation());
            response.put("is_first_order", user.getIsFirstOrder());
            response.put("success", true);
            
            // Check if there's a discrepancy
            boolean hasDiscrepancy = false;
            String discrepancyMessage = "";
            
            if (actualPaidReferrals >= 8 && "1".equals(currentLevel)) {
                hasDiscrepancy = true;
                discrepancyMessage = "User has " + actualPaidReferrals + " paid referrals but is still at Level 1. Should be at Gold Level 1.";
            } else if (actualPaidReferrals >= 7 && "2".equals(currentLevel)) {
                hasDiscrepancy = true;
                discrepancyMessage = "User has " + actualPaidReferrals + " paid referrals but is still at Level 2. Should be at Silver Level 3.";
            } else if (actualPaidReferrals >= 6 && "1".equals(currentLevel)) {
                hasDiscrepancy = true;
                discrepancyMessage = "User has " + actualPaidReferrals + " paid referrals but is still at Level 1. Should be at Silver Level 2.";
            } else if (actualPaidReferrals >= 5 && "4".equals(currentLevel)) {
                hasDiscrepancy = true;
                discrepancyMessage = "User has " + actualPaidReferrals + " paid referrals but is still at Bronze Level 4. Should be at Silver Level 1.";
            } else if (actualPaidReferrals >= 4 && "3".equals(currentLevel)) {
                hasDiscrepancy = true;
                discrepancyMessage = "User has " + actualPaidReferrals + " paid referrals but is still at Bronze Level 3. Should be at Bronze Level 4.";
            } else if (actualPaidReferrals >= 3 && "2".equals(currentLevel)) {
                hasDiscrepancy = true;
                discrepancyMessage = "User has " + actualPaidReferrals + " paid referrals but is still at Bronze Level 2. Should be at Bronze Level 3.";
            } else if (actualPaidReferrals >= 2 && "1".equals(currentLevel)) {
                hasDiscrepancy = true;
                discrepancyMessage = "User has " + actualPaidReferrals + " paid referrals but is still at Bronze Level 1. Should be at Bronze Level 2.";
            }
            
            response.put("has_discrepancy", hasDiscrepancy);
            response.put("discrepancy_message", discrepancyMessage);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("error", e.getMessage());
            response.put("success", false);
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Count actual paid referrals for a user
     */
    private int countActualPaidReferrals(Users user) {
        if (user.getReferredUsers() == null || user.getReferredUsers().isEmpty()) {
            return 0;
        }
        
        return (int) user.getReferredUsers().stream()
            .filter(ref -> Boolean.TRUE.equals(ref.getHasPaidActivation()))
            .count();
    }
    
    /**
     * Determine what level a user should be at based on their paid referrals
     */
    private String determineRecommendedLevel(int paidReferrals) {
        if (paidReferrals >= 8) {
            return "Gold Level 1 (8 referrals required)";
        } else if (paidReferrals >= 7) {
            return "Silver Level 3 (7 referrals required)";
        } else if (paidReferrals >= 6) {
            return "Silver Level 2 (6 referrals required)";
        } else if (paidReferrals >= 5) {
            return "Silver Level 1 (5 referrals required)";
        } else if (paidReferrals >= 4) {
            return "Bronze Level 4 (4 referrals required)";
        } else if (paidReferrals >= 3) {
            return "Bronze Level 3 (3 referrals required)";
        } else if (paidReferrals >= 2) {
            return "Bronze Level 2 (2 referrals required)";
        } else if (paidReferrals >= 1) {
            return "Bronze Level 1 (1 referral required)";
        } else {
            return "Bronze Level 1 (no referrals yet)";
        }
    }
}
