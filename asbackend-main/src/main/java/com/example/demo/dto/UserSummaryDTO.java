package com.example.demo.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class UserSummaryDTO {
    private String name;
    private String levelName;
    private String tierName;
    private int referralCount;
    private String status;

    public UserSummaryDTO(String name, String levelName, String tierName, int referralCount, String status) {
        this.name = name;
        this.levelName = levelName;
        this.tierName = tierName;
        this.referralCount = referralCount;
        this.status = status;
    }

    // Getters and setters or use Lombok @Data
}
