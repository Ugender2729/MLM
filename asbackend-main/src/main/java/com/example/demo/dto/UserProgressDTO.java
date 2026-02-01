package com.example.demo.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class UserProgressDTO {
    private String tierName;
    private int levelNumber;
    private BigDecimal walletBalance;
    private int referralCount;
    private boolean isFirstOrder;
}
