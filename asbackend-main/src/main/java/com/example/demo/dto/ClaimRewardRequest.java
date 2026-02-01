package com.example.demo.dto;

import lombok.Data;

@Data
public class ClaimRewardRequest {
    private Long userRewardId;  // the ID of the UserReward to claim
}
