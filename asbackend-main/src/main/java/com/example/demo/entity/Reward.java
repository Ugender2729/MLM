package com.example.demo.entity;

import com.example.demo.entity.enums.RewardType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "rewards", uniqueConstraints = {
    @UniqueConstraint(columnNames = "reward_name")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Reward {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long rewardId;

    @Column(name = "reward_name", nullable = false, unique = true)
    private String rewardName;

    @Column(name = "name", nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RewardType rewardType; // CASH, DISCOUNT, POINTS, GIFT

    private Double rewardValue;
    private String description;
    
    @Column(name = "required_referrals")
    private Integer requiredReferrals;
}
