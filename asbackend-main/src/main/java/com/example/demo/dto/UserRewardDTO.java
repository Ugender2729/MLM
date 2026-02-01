// UserRewardDTO.java
package com.example.demo.dto;

import lombok.*;
import java.time.LocalDateTime;

import com.example.demo.entity.Users;
import com.example.demo.entity.Level;
import com.example.demo.entity.Reward;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRewardDTO {
    private Long userRewardId;
    private Long userId;
    private String userName;
    private String userEmail;
    
    // Level Information
    private Long levelId;
    private Integer levelNumber;
    private Integer requiredReferrals;
    private String levelDescription;
    
    // Reward Information
    private Long rewardId;
    private String rewardName;
    private String rewardType;
    private Double rewardValue;
    private String rewardDescription;
    
    // UserReward Status
    private Boolean isClaimed;
    private LocalDateTime claimedAt;
    private LocalDateTime createdAt;
    private String claimStatus; // UNCLAIMED, PENDING, APPROVED, REJECTED
    private LocalDateTime approvedAt;
    private LocalDateTime rejectedAt;
    private String adminNotes;
    
    // Additional Info
    private Integer userCurrentReferrals;
    private Boolean isEligible;
    private String eligibilityStatus;
}

