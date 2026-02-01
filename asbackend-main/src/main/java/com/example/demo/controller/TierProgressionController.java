package com.example.demo.controller;

import com.example.demo.entity.Users;
// import com.example.demo.service.UserProgressService; // Not used in current implementation
import com.example.demo.service.AdvancedUserProgressService;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/tier-progression")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class TierProgressionController {

    // private final UserProgressService userProgressService; // Not used in current implementation
    private final AdvancedUserProgressService advancedUserProgressService;
    private final UserRepository userRepository;

    @PostMapping("/update-all-users")
    public ResponseEntity<Map<String, Object>> updateAllUsersTierProgression() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Users> allUsers = userRepository.findAll();
            int updatedCount = 0;
            List<Map<String, Object>> userUpdates = new ArrayList<>();
            
            for (Users user : allUsers) {
                try {
                    String beforeTier = user.getTier() != null ? user.getTier().getName() : "None";
                    String beforeLevel = user.getLevel() != null ? String.valueOf(user.getLevel().getLevelNumber()) : "None";
                    
                    advancedUserProgressService.checkAndUpdateUserProgress(user);
                    
                    String afterTier = user.getTier() != null ? user.getTier().getName() : "None";
                    String afterLevel = user.getLevel() != null ? String.valueOf(user.getLevel().getLevelNumber()) : "None";
                    
                    Map<String, Object> userUpdate = new HashMap<>();
                    userUpdate.put("email", user.getEmail());
                    userUpdate.put("referral_count", user.getReferralCount());
                    userUpdate.put("before_tier", beforeTier);
                    userUpdate.put("before_level", beforeLevel);
                    userUpdate.put("after_tier", afterTier);
                    userUpdate.put("after_level", afterLevel);
                    userUpdate.put("progressed", !beforeTier.equals(afterTier) || !beforeLevel.equals(afterLevel));
                    
                    userUpdates.add(userUpdate);
                    updatedCount++;
                    
                    System.out.println("✅ Updated tier progression for user: " + user.getEmail() + 
                                     " (" + beforeTier + " " + beforeLevel + " → " + afterTier + " " + afterLevel + ")");
                } catch (Exception e) {
                    System.err.println("❌ Failed to update user " + user.getEmail() + ": " + e.getMessage());
                }
            }
            
            response.put("message", "Tier progression updated for all users");
            response.put("total_users", allUsers.size());
            response.put("updated_count", updatedCount);
            response.put("user_updates", userUpdates);
            response.put("success", true);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("error", e.getMessage());
            response.put("success", false);
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/update-user/{userId}")
    public ResponseEntity<Map<String, Object>> updateUserTierProgression(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
            
            advancedUserProgressService.checkAndUpdateUserProgress(user);
            
            response.put("message", "Tier progression updated for user: " + user.getEmail());
            response.put("user_id", userId);
            response.put("user_email", user.getEmail());
            response.put("referral_count", user.getReferralCount());
            response.put("current_tier", user.getTier() != null ? user.getTier().getName() : "None");
            response.put("current_level", user.getLevel() != null ? user.getLevel().getLevelNumber() : "None");
            response.put("success", true);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("error", e.getMessage());
            response.put("success", false);
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/user-status/{userId}")
    public ResponseEntity<Map<String, Object>> getUserTierStatus(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
            
            response.put("user_id", userId);
            response.put("user_email", user.getEmail());
            response.put("referral_count", user.getReferralCount());
            response.put("current_tier", user.getTier() != null ? user.getTier().getName() : "None");
            response.put("current_level", user.getLevel() != null ? user.getLevel().getLevelNumber() : "None");
            response.put("required_referrals", user.getLevel() != null ? user.getLevel().getRequiredReferrals() : "None");
            response.put("success", true);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("error", e.getMessage());
            response.put("success", false);
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/check-and-fix-user/{userId}")
    public ResponseEntity<Map<String, Object>> checkAndFixUserLevel(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
            
            // Get current status
            String beforeTier = user.getTier() != null ? user.getTier().getName() : "None";
            String beforeLevel = user.getLevel() != null ? String.valueOf(user.getLevel().getLevelNumber()) : "None";
            int beforeReferralCount = user.getReferralCount();
            
            // Count actual paid referrals
            int actualPaidReferrals = countActualPaidReferrals(user);
            
            // Check and update user progress
            advancedUserProgressService.checkAndUpdateUserProgress(user);
            
            // Refresh user from database
            user = userRepository.findById(userId).orElse(user);
            
            // Get updated status
            String afterTier = user.getTier() != null ? user.getTier().getName() : "None";
            String afterLevel = user.getLevel() != null ? String.valueOf(user.getLevel().getLevelNumber()) : "None";
            // int afterReferralCount = user.getReferralCount(); // Not used
            
            // Determine what level user should be at
            String recommendedLevel = determineRecommendedLevel(actualPaidReferrals);
            
            response.put("user_id", userId);
            response.put("user_email", user.getEmail());
            response.put("before_tier", beforeTier);
            response.put("before_level", beforeLevel);
            response.put("after_tier", afterTier);
            response.put("after_level", afterLevel);
            response.put("db_referral_count", beforeReferralCount);
            response.put("actual_paid_referrals", actualPaidReferrals);
            response.put("recommended_level", recommendedLevel);
            response.put("progressed", !beforeTier.equals(afterTier) || !beforeLevel.equals(afterLevel));
            response.put("success", true);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("error", e.getMessage());
            response.put("success", false);
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/fix-user-with-11-referrals")
    public ResponseEntity<Map<String, Object>> fixUserWith11Referrals() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Find user with 11 referrals
            List<Users> usersWith11Referrals = userRepository.findAll().stream()
                .filter(user -> user.getReferralCount() == 11)
                .toList();
            
            if (usersWith11Referrals.isEmpty()) {
                response.put("message", "No user found with exactly 11 referrals");
                response.put("success", false);
                return ResponseEntity.ok(response);
            }
            
            List<Map<String, Object>> userUpdates = new ArrayList<>();
            
            for (Users user : usersWith11Referrals) {
                String beforeTier = user.getTier() != null ? user.getTier().getName() : "None";
                String beforeLevel = user.getLevel() != null ? String.valueOf(user.getLevel().getLevelNumber()) : "None";
                
                advancedUserProgressService.checkAndUpdateUserProgress(user);
                
                String afterTier = user.getTier() != null ? user.getTier().getName() : "None";
                String afterLevel = user.getLevel() != null ? String.valueOf(user.getLevel().getLevelNumber()) : "None";
                
                Map<String, Object> userUpdate = new HashMap<>();
                userUpdate.put("email", user.getEmail());
                userUpdate.put("referral_count", user.getReferralCount());
                userUpdate.put("before_tier", beforeTier);
                userUpdate.put("before_level", beforeLevel);
                userUpdate.put("after_tier", afterTier);
                userUpdate.put("after_level", afterLevel);
                userUpdate.put("progressed", !beforeTier.equals(afterTier) || !beforeLevel.equals(afterLevel));
                
                userUpdates.add(userUpdate);
            }
            
            response.put("message", "Fixed tier progression for users with 11 referrals");
            response.put("users_found", usersWith11Referrals.size());
            response.put("user_updates", userUpdates);
            response.put("success", true);
            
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
