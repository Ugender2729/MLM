package com.example.demo.controller;

import com.example.demo.dto.ClaimRewardRequest;
import com.example.demo.dto.UserRewardDTO;
import com.example.demo.entity.UserReward;
import com.example.demo.entity.Users;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserRewardService;
import com.example.demo.util.JwtService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/userrewards")
@RequiredArgsConstructor
public class UserRewardController {

    private final UserRewardService rewardService;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserRewards(
            @PathVariable Long userId,
            @AuthenticationPrincipal Users currentUser,
            HttpServletRequest httpRequest
    ) {
        try {
            // Manual user extraction from JWT token as fallback
            Users authenticatedUser = currentUser;
            if (authenticatedUser == null) {
                System.err.println("❌ Authentication failed: currentUser is null");
                System.err.println("❌ Request headers: " + httpRequest.getHeader("Authorization"));
                System.err.println("❌ Request path: " + httpRequest.getRequestURI());
                
                // Try to extract user manually from JWT token
                String authHeader = httpRequest.getHeader("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    try {
                        Map<String, Object> claims = jwtService.decodeToken(token);
                        String email = (String) claims.get("email");
                        if (email != null) {
                            Optional<Users> userOpt = userRepository.findByEmail(email);
                            if (userOpt.isPresent()) {
                                authenticatedUser = userOpt.get();
                                System.out.println("✅ Manually extracted user from JWT: " + authenticatedUser.getEmail());
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("❌ Failed to extract user from JWT: " + e.getMessage());
                    }
                }
                
                if (authenticatedUser == null) {
                    return ResponseEntity.badRequest()
                            .body(Collections.singletonMap("error", "Authentication failed: Unable to extract user from token"));
                }
            }

            // Check if user is accessing their own data or is admin
            if (!authenticatedUser.getUserId().equals(userId) && authenticatedUser.getRole() != com.example.demo.entity.enums.Role.ADMIN) {
                return ResponseEntity.status(403).body(Collections.singletonMap("error", "Access denied"));
            }

            List<UserRewardDTO> userRewards = rewardService.getUserRewards(userId);
            return ResponseEntity.ok(Collections.singletonMap("rewards", userRewards));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/available/{userId}")
    public ResponseEntity<?> getAvailableRewards(
            @PathVariable Long userId,
            @AuthenticationPrincipal Users currentUser,
            HttpServletRequest httpRequest
    ) {
        try {
            // Manual user extraction from JWT token as fallback
            Users authenticatedUser = currentUser;
            if (authenticatedUser == null) {
                System.err.println("❌ Authentication failed: currentUser is null");
                System.err.println("❌ Request headers: " + httpRequest.getHeader("Authorization"));
                System.err.println("❌ Request path: " + httpRequest.getRequestURI());
                
                // Try to extract user manually from JWT token
                String authHeader = httpRequest.getHeader("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    try {
                        Map<String, Object> claims = jwtService.decodeToken(token);
                        String email = (String) claims.get("email");
                        if (email != null) {
                            Optional<Users> userOpt = userRepository.findByEmail(email);
                            if (userOpt.isPresent()) {
                                authenticatedUser = userOpt.get();
                                System.out.println("✅ Manually extracted user from JWT: " + authenticatedUser.getEmail());
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("❌ Failed to extract user from JWT: " + e.getMessage());
                    }
                }
                
                if (authenticatedUser == null) {
                    return ResponseEntity.badRequest()
                            .body(Collections.singletonMap("error", "Authentication failed: Unable to extract user from token"));
                }
            }

            // Check if user is accessing their own data or is admin
            if (!authenticatedUser.getUserId().equals(userId) && authenticatedUser.getRole() != com.example.demo.entity.enums.Role.ADMIN) {
                return ResponseEntity.status(403).body(Collections.singletonMap("error", "Access denied"));
            }

            List<UserRewardDTO> availableRewards = rewardService.getAvailableRewards(userId);
            return ResponseEntity.ok(Collections.singletonMap("availableRewards", availableRewards));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/claim")
    public ResponseEntity<?> claimReward(
            @RequestBody ClaimRewardRequest req,
            @AuthenticationPrincipal Users currentUser,
            HttpServletRequest httpRequest
    ) {
        try {
            // Manual user extraction from JWT token as fallback
            Users authenticatedUser = currentUser;
            if (authenticatedUser == null) {
                System.err.println("❌ Authentication failed: currentUser is null");
                System.err.println("❌ Request headers: " + httpRequest.getHeader("Authorization"));
                System.err.println("❌ Request path: " + httpRequest.getRequestURI());
                
                // Try to extract user manually from JWT token
                String authHeader = httpRequest.getHeader("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    try {
                        Map<String, Object> claims = jwtService.decodeToken(token);
                        String email = (String) claims.get("email");
                        if (email != null) {
                            Optional<Users> userOpt = userRepository.findByEmail(email);
                            if (userOpt.isPresent()) {
                                authenticatedUser = userOpt.get();
                                System.out.println("✅ Manually extracted user from JWT: " + authenticatedUser.getEmail());
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("❌ Failed to extract user from JWT: " + e.getMessage());
                    }
                }
                
                if (authenticatedUser == null) {
                    return ResponseEntity.badRequest()
                            .body(Collections.singletonMap("error", "Authentication failed: Unable to extract user from token"));
                }
            }

            UserRewardDTO claimed = rewardService.claimReward(req.getUserRewardId(), authenticatedUser);
            return ResponseEntity.ok(Collections.singletonMap("claimedReward", claimed));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<?> getAllUserRewards() {
        try {
            List<UserRewardDTO> allRewards = rewardService.getAllUserRewards();
            return ResponseEntity.ok(Collections.singletonMap("allRewards", allRewards));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/stats")
    public ResponseEntity<?> getRewardStats() {
        try {
            return ResponseEntity.ok(rewardService.getRewardStats());
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/assign-missing-rewards")
    @Operation(summary = "Assign Missing Rewards", description = "Retroactively assign rewards to existing users who reached levels before reward system")
    public ResponseEntity<?> assignMissingRewards() {
        try {
            Map<String, Object> result = rewardService.assignMissingRewardsToExistingUsers();
            return ResponseEntity.ok(result);
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", ex.getMessage()));
        }
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/pending")
    @Operation(summary = "Get Pending Reward Claims", description = "Get all reward claims awaiting admin approval")
    public ResponseEntity<?> getPendingClaims() {
        try {
            List<UserRewardDTO> pendingClaims = rewardService.getPendingRewardClaims();
            return ResponseEntity.ok(Collections.singletonMap("pendingClaims", pendingClaims));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", ex.getMessage()));
        }
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/status/{status}")
    @Operation(summary = "Get Reward Claims by Status", description = "Get reward claims by status (UNCLAIMED, PENDING, APPROVED, REJECTED)")
    public ResponseEntity<?> getClaimsByStatus(@PathVariable String status) {
        try {
            List<UserRewardDTO> claims = rewardService.getRewardClaimsByStatus(status.toUpperCase());
            return ResponseEntity.ok(Collections.singletonMap("claims", claims));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", ex.getMessage()));
        }
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{userRewardId}/approve")
    @Operation(summary = "Approve Reward Claim", description = "Approve a pending reward claim and credit user's wallet if applicable")
    public ResponseEntity<?> approveRewardClaim(
            @PathVariable Long userRewardId,
            @RequestBody(required = false) Map<String, String> body
    ) {
        try {
            String adminNotes = (body != null) ? body.getOrDefault("adminNotes", "Approved") : "Approved";
            UserRewardDTO approved = rewardService.approveRewardClaim(userRewardId, adminNotes);
            return ResponseEntity.ok(Collections.singletonMap("approvedReward", approved));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", ex.getMessage()));
        }
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{userRewardId}/reject")
    @Operation(summary = "Reject Reward Claim", description = "Reject a pending reward claim with admin notes")
    public ResponseEntity<?> rejectRewardClaim(
            @PathVariable Long userRewardId,
            @RequestBody Map<String, String> body
    ) {
        try {
            String adminNotes = body.getOrDefault("adminNotes", "Rejected");
            UserRewardDTO rejected = rewardService.rejectRewardClaim(userRewardId, adminNotes);
            return ResponseEntity.ok(Collections.singletonMap("rejectedReward", rejected));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", ex.getMessage()));
        }
    }
}
