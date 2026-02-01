package com.example.demo.dto;

import com.example.demo.entity.enums.RewardType;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RewardDTO {
    private Long id;
    private String rewardName;
    private String name;
    private RewardType rewardType;
    private Double rewardValue;
    private String description;
    private Integer requiredReferrals;
}
