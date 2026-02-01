package com.example.demo.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class LevelDTO {
    private Long id;
    private Integer levelNumber;
    private Integer requiredReferrals;
    private Long tierId;
    private Long rewardId;
}
