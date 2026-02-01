package com.example.demo.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_rewards")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
public class UserReward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userRewardId;
    
    @Builder.Default
    private Boolean isClaimed = false;
    private LocalDateTime claimedAt;
    
    // Claim status: UNCLAIMED, PENDING, APPROVED, REJECTED
    @Builder.Default
    @Column(length = 20)
    private String claimStatus = "UNCLAIMED";
    
    private LocalDateTime approvedAt;
    private LocalDateTime rejectedAt;
    
    @Column(length = 500)
    private String adminNotes; // Admin can add notes when approving/rejecting

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnoreProperties({"referredByUser","tier","level"})
    private Users user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "level_id")
    private Level level;

    // ✅ Instead of storing reward details here, just reference Reward
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reward_id")
    private Reward reward;
}
